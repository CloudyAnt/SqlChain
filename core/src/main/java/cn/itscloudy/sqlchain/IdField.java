package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.IdClass;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import org.apache.commons.lang3.ClassUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Id 字段 <p>
 * 单一 id 将使用 {@link SingleIdField} ，复合 id 时将使用 {@link CompositeIdField}
 *
 * @param <A> 实体类型
 * @param <I> id 类型
 */
abstract class IdField<A, I> {

    public static <A, I> IdField<A, I> of(Class<A> aggregateClass, Class<I> expectedIdClass, Class<?> repoClass) {
        IdClass idClassAnnotation = aggregateClass.getAnnotation(IdClass.class);
        if (idClassAnnotation != null) {
            return new CompositeIdField<>(aggregateClass, expectedIdClass, idClassAnnotation.value(), repoClass);
        } else {
            return new SingleIdField<>(aggregateClass, expectedIdClass, repoClass);
        }
    }

    /**
     * 根据 id 查找时的 where
     *
     * @param i id
     * @return where
     */
    protected abstract String getIdExprById(I i);

    /**
     * 根据 ids 查找时的 where
     *
     * @param is ids
     * @return where
     */
    protected abstract String getIdExprByIds(Collection<I> is);

    /**
     * 获取实体中的 id 表达
     *
     * @param a 实体
     * @return id
     */
    protected abstract String getIdExprByEntity(A a);

    /**
     * 判断 id 是否为 null
     *
     * @param a 实体
     * @return id 是否为 null
     */
    protected abstract boolean isIdNull(A a);

    /**
     * 是否支持插入时返回 id
     */
    protected boolean supportInsertWithIdReturned() {
        return false;
    }

    protected void setReturnedId(A a, I i) {
        throw new SqlChainRuntimeException("不支持给 " + a.getClass() + " 设置返回的 id");
    }

    /**
     * 复合 id
     *
     * @param <A> 实体类型
     * @param <I> id 类型
     */
    private static class CompositeIdField<A, I> extends IdField<A, I> {

        private final DataField[] dataFields;
        private final DataField[] dataFieldsInIdClass;
        private final String columnsCombine;

        private CompositeIdField(Class<A> aggregateClass, Class<I> expectedIdClass, Class<?> annotatedIdClass,
                                 Class<?> repoClass) {
            if (!expectedIdClass.equals(annotatedIdClass)) {
                throw new SqlChainInitException(aggregateClass + " 使用 IdClass 注解标注的 id 类型 " + aggregateClass +
                        " 不适配 " + repoClass + " 声明的 id 类型 " + expectedIdClass);
            }

            Field[] fieldsInIdClass = annotatedIdClass.getDeclaredFields();
            Field[] idFields = CollectionUtil.list(fieldsInIdClass, f -> {
                try {
                    f.setAccessible(true);
                    Field fieldInAggregate = aggregateClass.getDeclaredField(f.getName());
                    fieldInAggregate.setAccessible(true);
                    return fieldInAggregate;
                } catch (NoSuchFieldException e) {
                    throw new SqlChainInitException(aggregateClass + " 中不存在在 " + annotatedIdClass + " 中声明的 id " +
                            f.getName());
                }
            }).toArray(new Field[]{});

            dataFields = new DataField[idFields.length];
            for (int i = 0; i < dataFields.length; i++) {
                dataFields[i] = DataField.of(idFields[i]);
            }
            dataFieldsInIdClass = new DataField[fieldsInIdClass.length];
            for (int i = 0; i < dataFieldsInIdClass.length; i++) {
                dataFieldsInIdClass[i] = DataField.of(fieldsInIdClass[i]);
            }
            StringBuilder columnsCombineBuilder = new StringBuilder();
            Util.join(dataFields, d -> d, columnsCombineBuilder, "(", ",", ")");
            columnsCombine = columnsCombineBuilder.toString();
        }

        @Override
        protected String getIdExprById(I id) {
            return getIdExpr(id, i -> dataFieldsInIdClass[i]);
        }

        @Override
        protected String getIdExprByIds(Collection<I> is) {
            if (is.isEmpty()) {
                return "1 = 0";
            }
            StringBuilder sb = new StringBuilder(columnsCombine);
            sb.append(" IN ");
            List<String> idsCombines = new ArrayList<>();
            for (I i : is) {
                StringBuilder sb1 = new StringBuilder("(");
                for (DataField df : dataFieldsInIdClass) {
                    sb1.append(Field2DataMapper.object2sqlValue(df.get(i)));
                }
                idsCombines.add(sb1.append(")").toString());
            }
            Util.join(idsCombines, sb, "(", ",", ")");
            return sb.toString();
        }

        @Override
        protected String getIdExprByEntity(A a) {
            return getIdExpr(a, i -> dataFields[i]);
        }

        @Override
        protected boolean isIdNull(A a) {
            for (DataField idField : dataFields) {
                Object o = idField.get(a, false);
                if (o != null) {
                    return false;
                }
            }
            return true;
        }

        private String getIdExpr(Object o, IntFunction<DataField> fieldMapper) {
            List<String> conditions = new ArrayList<>();
            for (int i = 0; i < dataFields.length; i++) {
                DataField field = fieldMapper.apply(i);
                String column = field.getColumnName();
                Object id = field.get(o, false);
                if (id == null) {
                    conditions.add(column + " IS NULL");
                } else {
                    conditions.add(column + " = " + Field2DataMapper.object2sqlValue(id));
                }
            }
            StringBuilder sb = new StringBuilder();
            Util.join(conditions, sb, "", " AND ", "");
            return sb.toString();
        }

        // TODO 尝试支持插入后返回 id
    }

    /**
     * 单一 id
     *
     * @param <A> 实体类型
     * @param <I> id 类型
     */
    private static class SingleIdField<A, I> extends IdField<A, I> {

        private final DataField dataField;

        private SingleIdField(Class<A> aggregateClass, Class<I> expectedIdClass, Class<?> repoClass) {
            Field idField = SingleIdFieldFinder.find(aggregateClass);
            if (!ClassUtils.isAssignable(expectedIdClass, idField.getType())) {
                throw new SqlChainInitException(aggregateClass + " 定义的 id 类型 " + idField.getType() +
                        " 不适配 " + repoClass + " 声明的 id 类型 " + expectedIdClass);
            }
            idField.setAccessible(true);
            dataField = DataField.of(idField);
        }

        @Override
        protected String getIdExprById(I i) {
            return dataField.getColumnName() + " = " + Field2DataMapper.object2sqlValue(i);
        }

        @Override
        protected String getIdExprByIds(Collection<I> is) {
            if (is.isEmpty()) {
                return "1 = 0";
            }
            StringBuilder sb = new StringBuilder(dataField.getColumnName());
            sb.append(" IN ");
            Util.join(is, Field2DataMapper::object2sqlValue, sb, "(", ",", ")");
            return sb.toString();
        }

        @Override
        protected String getIdExprByEntity(A a) {
            //noinspection unchecked
            return getIdExprById((I) dataField.get(a));
        }

        @Override
        protected boolean isIdNull(A a) {
            return dataField.get(a, false) == null;
        }

        @Override
        protected boolean supportInsertWithIdReturned() {
            return true;
        }

        @Override
        protected void setReturnedId(A a, I i) {
            dataField.set(a, i);
        }
    }
}
