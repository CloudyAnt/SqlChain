package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Where;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 通过 SqlSupport 获取的选择拼接器的基础支持
 *
 * @param <P> 当前拼接器
 */
public abstract class AbstractWildSelectionSqlPicker<P extends AbstractWildSelectionSqlPicker<P>>
        extends AbstractSelectionSqlPicker<P> implements JoinsBuilder<P> {


    protected AbstractWildSelectionSqlPicker(String table, String abbr) {
        super(table, abbr);
    }

    protected AbstractWildSelectionSqlPicker(String table) {
        super(table);
    }

    public P select(String... columns) {
        getColumns().addAll(Arrays.asList(columns));
        return getThis();
    }

    /**
     * 通过 dataClazz 中的所有可选择的 {@link DataField} 选择列
     *
     * @param dataClazz 提供 {@link DataField} 的类型
     */
    public P selectAll(Class<?> dataClazz) {
        DataField[] fields = DataObjectFactory.selectableFieldsOfClass(dataClazz);
        StringBuilder sb = new StringBuilder();
        Util.join(fields, DataField::getSelection, sb, "", ",", "");
        return select(sb.toString());
    }

    /**
     * 根据 conditionsSupplier 中包含的有 {@link Where} 注解的字段添加 where 条件
     */
    public P where(Object conditionsSupplier) {
        List<Field> fields = Util.findFields(conditionsSupplier.getClass(), f -> f.isAnnotationPresent(Where.class));
        List<QueryField> queryFields = CollectionUtil.list(fields, QueryField::of);
        for (QueryField queryField : queryFields) {
            Where where = queryField.getAnnotation(Where.class);
            and(where.column(), queryField.get(conditionsSupplier), where.condition());
        }
        return getThis();
    }

    public Casting selectCast(String selection) {
        return new Casting(selection);
    }

    public P groupBy(String... groups) {
        getGroups().addAll(Arrays.asList(groups));
        return getThis();
    }

    /**
     * 填充查找的字段到 A 中
     */
    public <A> void populate(List<A> as, String idFieldName, String idKey) {
        if (CollectionUtil.isEmpty(as)) {
            return;
        }
        Class<?> aClass = as.get(0).getClass();
        Field idField;
        try {
            idField = aClass.getDeclaredField(idFieldName);
        } catch (NoSuchFieldException e) {
            throw new SqlChainRuntimeException("无法根据 id 字段名 " + idFieldName + " 获取 " +
                    aClass.getName() + " id 字段 ", e);
        }

        idField.setAccessible(true);
        List<Map<String, Object>> mapList = selectMany();
        for (A a : as) {
            Object id1;
            try {
                id1 = idField.get(a);
            } catch (IllegalAccessException e) {
                throw new SqlChainRuntimeException("无法获取 " + a + " 主键", e);
            }
            for (Map<String, Object> kvs : mapList) {
                Object id2 = D2FMapper.data2FieldType(kvs.get(idKey), idField);
                if (id1.equals(id2)) {
                    DataObjectFactory.populate(kvs, a);
                    break;
                }
            }
        }
    }

    public class Casting {

        private final String selection;

        private Casting(String selection) {
            this.selection = selection;
        }

        public P asSigned(String as) {
            return as(DataType.SIGNED, as);
        }

        public P asUnsigned(String as) {
            return as(DataType.UNSIGNED, as);
        }

        public P asDecimal(String as) {
            return as(DataType.DECIMAL, as);
        }

        public P asDate(String as) {
            return as(DataType.DATE, as);
        }

        public P asTime(String as) {
            return as(DataType.TIME, as);
        }

        public P asDateTime(String as) {
            return as(DataType.DATETIME, as);
        }

        public P asBinary(String as) {
            return as(DataType.BINARY, as);
        }

        public P asChar(String as) {
            return as(DataType.CHAR, as);
        }

        public P asNchar(String as) {
            return as(DataType.NCHAR, as);
        }

        public P as(DataType dataType, String as) {
            return select(dataType.cast(selection, as));
        }

        public P as(DataType dataType) {
            return select(dataType.cast(selection, selection));
        }
    }

}
