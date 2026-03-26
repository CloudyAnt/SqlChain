package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.*;
import cn.itscloudy.sqlchain.domain.ListAndCount;
import cn.itscloudy.sqlchain.domain.Page;
import cn.itscloudy.sqlchain.domain.PagingParams;
import cn.itscloudy.sqlchain.domain.ValueGenerator;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import org.apache.commons.lang3.ClassUtils;
import org.springframework.cglib.proxy.MethodInterceptor;
import org.springframework.cglib.proxy.MethodProxy;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;
import static cn.itscloudy.sqlchain.SqlChainConfig.entityFactory;

/**
 * 代理实现
 * TODO 移除 DataField 冗余
 * TODO 初始化时读表结构，并检测 DataField 是否可映射
 */
public class SqlChainRepositoryProxyImpl<A, I> implements MethodInterceptor {
    protected static final Map<Class<?>, SqlChainRepositoryProxyImpl<?, ?>> map = new HashMap<>();

    private final Class<A> aggregateClass;
    private final boolean insertWithIdReturned;

    private final String tableName;
    private final String selections;
    private final String sqlOfSelectAll;
    private final IdField<A, I> idField;
    private final DataField[] insertableFields;
    private final DataField[] updatableFields;
    private final DataField[] selectableFields;
    private final Method[] prePersistMethods;
    private final Method[] preUpdateMethods;
    private final CurTimeRequiredField[] creationTimeRequiredFields;
    private final CurTimeRequiredField[] updateTimeRequiredFields;
    private final GeneratedValueField[] generatedValueFields;

    protected SqlChainRepositoryProxyImpl(Class<A> aggregateClass, Class<I> idClass, Class<?> repoClass) {
        this.aggregateClass = aggregateClass;
        Aggregate aggregateAnnotation = aggregateClass.getAnnotation(Aggregate.class);
        tableName = Util.tableNameOfClazz(aggregateClass);

        // find id field
        this.idField = IdField.of(aggregateClass, idClass, repoClass);
        this.insertWithIdReturned = idField.supportInsertWithIdReturned() &&
                (aggregateAnnotation == null || aggregateAnnotation.insertWithIdReturned());

        // find accessible fields
        this.insertableFields = Util.allInsertableFields(aggregateClass);
        this.updatableFields = Util.allUpdatableFields(aggregateClass);
        this.selectableFields = Util.allSelectableFields(aggregateClass);

        // get select-all sql
        this.selections = SelectionSqlGenerator.selections(selectableFields);
        this.sqlOfSelectAll = "SELECT " + selections + " FROM " + tableName;

        // generate creation time setter and update time setter
        this.creationTimeRequiredFields = getCreationTimeRequiredFields();
        this.updateTimeRequiredFields = getUpdateTimeRequiredFields();
        this.generatedValueFields = getGeneratedValueFields();

        // find prePersist and perUpdate method
        this.prePersistMethods = getPrePersistMethods();
        this.preUpdateMethods = getPreUpdateMethods();
        // TODO resolve custom dao methods in the repoClass
        map.put(aggregateClass, this);
    }

    /**
     * 获取需要创建时间的 fields
     */
    @InitMethod
    private CurTimeRequiredField[] getCreationTimeRequiredFields() {
        DataField[] fieldsSetCreationTime = Stream.of(insertableFields).filter(f -> {
                    if (f.isAnnotationPresent(CreatedAt.class)) {
                        return true;
                    }
                    if (f.isAnnotationPresent(UpdatedAt.class)) {
                        return f.getAnnotation(UpdatedAt.class).setAtCreation();
                    }
                    return false;
                }
        ).toArray(DataField[]::new);

        CurTimeRequiredField[] fields = new CurTimeRequiredField[fieldsSetCreationTime.length];
        for (int i = 0; i < fieldsSetCreationTime.length; i++) {
            Field field = fieldsSetCreationTime[i].getField();
            CreatedAt createdAt = field.getAnnotation(CreatedAt.class);
            UpdatedAt updatedAt = field.getAnnotation(UpdatedAt.class);
            TimeType timeType = createdAt != null ? createdAt.timeType() : updatedAt.timeType();
            boolean overrideNoneNull = createdAt != null ? createdAt.overrideNoneNull() : updatedAt.overrideNoneNull();
            fields[i] = new CurTimeRequiredField(timeType, field, overrideNoneNull);
        }
        return fields;
    }

    /**
     * 获取需要更新时间的 fields
     */
    @InitMethod
    private CurTimeRequiredField[] getUpdateTimeRequiredFields() {
        DataField[] fieldsSetCreationTime = Stream.of(insertableFields).filter(f ->
                f.isAnnotationPresent(UpdatedAt.class)).toArray(DataField[]::new);

        CurTimeRequiredField[] fields = new CurTimeRequiredField[fieldsSetCreationTime.length];
        for (int i = 0; i < fieldsSetCreationTime.length; i++) {
            Field field = fieldsSetCreationTime[i].getField();
            UpdatedAt updatedAt = field.getAnnotation(UpdatedAt.class);
            fields[i] = new CurTimeRequiredField(updatedAt.timeType(), field, updatedAt.overrideNoneNull());
        }
        return fields;
    }

    /**
     * 获取被生成的值的 fields
     */
    @InitMethod
    private GeneratedValueField[] getGeneratedValueFields() {
        DataField[] fieldsSetGeneratedValue = Stream.of(insertableFields).filter(f ->
                f.isAnnotationPresent(GeneratedValue.class)).toArray(DataField[]::new);

        GeneratedValueField[] fields = new GeneratedValueField[fieldsSetGeneratedValue.length];
        for (int i = 0; i < fields.length; i++) {
            DataField field = fieldsSetGeneratedValue[i];
            fields[i] = new GeneratedValueField(field.getAnnotation(GeneratedValue.class).generator(),
                    field.getField());
        }
        return fields;
    }

    /**
     * 获取需要在保存前执行的方法
     */
    @InitMethod
    private Method[] getPrePersistMethods() {
        Method[] methods = Stream.of(aggregateClass.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(PrePersist.class)).toArray(Method[]::new);
        for (Method method : methods) {
            method.setAccessible(true);
        }
        return methods;
    }

    /**
     * 获取需要在更新前执行的方法
     */
    @InitMethod
    private Method[] getPreUpdateMethods() {
        Method[] methods = Stream.of(aggregateClass.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(PreUpdate.class)).toArray(Method[]::new);
        for (Method method : methods) {
            method.setAccessible(true);
        }
        return methods;
    }

    /**
     * 验证资源库，在必要资源加载完后调用
     */
    protected void validateRepo() {
        crudMapper.select(sqlOfSelectAll + " WHERE 1 = 0");
    }

    @Override
    public Object intercept(Object obj, Method method, Object[] args, MethodProxy proxy) throws Throwable {
        String methodName = method.getName();
        switch (methodName) {
            case "findById":
                //noinspection unchecked
                return findById((I) args[0]);
            case "findByIds":
                //noinspection unchecked
                return findByIds((Collection<I>) args[0]);
            case "findAll":
                return findAll();
            case "pick":
                if (args.length == 1) {
                    return new SelectionsPicker((String) args[0]);
                }
                return new SelectionsPicker();
            case "save":
                //noinspection unchecked
                return save((A) args[0], false);
            case "saveIgnore":
                //noinspection unchecked
                return save((A) args[0], true);
            case "persist":
                //noinspection unchecked
                return persist((A) args[0], false, true);
            case "persistNotSetCurTime":
                //noinspection unchecked
                return persist((A) args[0], false, false);
            case "persistIgnore":
                //noinspection unchecked
                return persist((A) args[0], true, true);
            case "update":
                //noinspection unchecked
                return update((A) args[0], false);
            case "updateIgnore":
                //noinspection unchecked
                return update((A) args[0], true);
            case "countAll":
                return countAll();
            case "delete":
                //noinspection unchecked
                return delete((A) args[0]);
            default:
                return proxy.invokeSuper(obj, args);
        }
    }

    private Optional<A> findById(I id) {
        String sql = sqlOfSelectAll + " WHERE " + idField.getIdExprById(id);
        Map<String, Object> resultMap = crudMapper.select(sql);
        return entityFactory.build(resultMap, aggregateClass, selectableFields);
    }

    private List<A> findAll() {
        SelectionEntityCache.openCache();

        try {
            List<Map<String, Object>> resultMapList = crudMapper.selectMany(sqlOfSelectAll);
            return entityFactory.build(resultMapList, aggregateClass, selectableFields);
        } finally {
            SelectionEntityCache.closeCache();
        }
    }

    private List<A> findByIds(Collection<I> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        SelectionEntityCache.openCache();

        try {
            String sql = sqlOfSelectAll + " WHERE " + idField.getIdExprByIds(ids);
            List<Map<String, Object>> resultMapList = crudMapper.selectMany(sql);
            return entityFactory.build(resultMapList, aggregateClass, selectableFields);
        } finally {
            SelectionEntityCache.closeCache();
        }
    }

    /**
     * 保存或更新 <p>
     * 若 id 为空，则保存新的实体，否则更新此实体
     *
     * @param entity 实体
     * @param ignore 忽略重复主、唯一键
     * @return 保存或更新后的实体
     */
    private A save(A entity, boolean ignore) {
        if (idField.isIdNull(entity)) {
            return persist(entity, ignore, true);
        }

        // TODO 选择出对象时保存，更新时根据是否有缓存判断是否是插入
        return update(entity, ignore);
    }

    /**
     * 更新实体
     *
     * @param entity 实体
     * @param ignore 忽略主、唯一键重复
     * @return 更新后的实体
     */
    private A update(A entity, boolean ignore) {
        preUpdate(entity);

        String idExprByEntity = idField.getIdExprByEntity(entity);
        UpdateSqlGenerator.of(entity, tableName, updatableFields)
                .and(idExprByEntity)
                .ignore(ignore)
                .update();
        return entity;
    }

    /**
     * 更新前执行
     */
    private void preUpdate(A entity) {
        for (CurTimeRequiredField field : updateTimeRequiredFields) {
            field.set(entity);
        }

        for (Method method : preUpdateMethods) {
            try {
                method.invoke(entity);
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 插入实体
     *
     * @param entity     实体
     * @param ignore     忽略主、唯一键
     * @param setCurTime 是否给需要的字段赋予当前时间
     */
    private A persist(A entity, boolean ignore, boolean setCurTime) {
        prePersist(entity, setCurTime);

        InsertionSqlPicker insertionSqlPicker = InsertionSqlGenerator
                .of(entity, tableName, insertableFields)
                .ignore(ignore);

        if (insertWithIdReturned) {
            //noinspection unchecked
            insertionSqlPicker.insert(id -> idField.setReturnedId(entity, (I) id));
        } else {
            insertionSqlPicker.insert();
        }
        return entity;
    }

    /**
     * 保存前执行
     */
    private void prePersist(Object entity, boolean setCurTime) {
        if (setCurTime) {
            for (CurTimeRequiredField field : creationTimeRequiredFields) {
                field.set(entity);
            }
        }
        for (GeneratedValueField field : generatedValueFields) {
            field.set(entity);
        }

        for (Method method : prePersistMethods) {
            try {
                method.invoke(entity);
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 统计数量
     */
    private long countAll() {
        return crudMapper.selectLong("SELECT count(*) FROM " + tableName);
    }

    /**
     * 删除
     */
    private boolean delete(A entity) {
        if (idField.isIdNull(entity)) {
            throw new SqlChainRuntimeException(entity.getClass() + " 实体中 id 为 null，无法删除");
        }
        return crudMapper.delete("DELETE FROM " + tableName + " WHERE " + idField.getIdExprByEntity(entity));
    }

    /**
     * 使用找到的代理根据 id 查找聚合实体
     *
     * @param e    聚合类型
     * @param i    id
     * @param <E>  聚合
     * @param <EI> 聚合 id 类型
     * @return 聚合
     */
    @SuppressWarnings("unchecked")
    protected static <E, EI> E fetch(Class<E> e, EI i, boolean nullable) {
        SqlChainRepositoryProxyImpl<?, ?> proxy = map.get(e);
        if (proxy == null) {
            throw new SqlChainRuntimeException("未找到 " + e + " 的资源库代理");
        }

        SqlChainRepositoryProxyImpl<E, EI> eProxy = (SqlChainRepositoryProxyImpl<E, EI>) proxy;

        Optional<?> optional = eProxy.findById(i);
        if (optional.isPresent()) {
            return (E) optional.get();
        }

        if (nullable) {
            return null;
        }
        throw new SqlChainRuntimeException("不存在实体 " + e + " 的对象 " + i + "，且此对象不可为空");
    }

    public class SelectionsPicker extends AbstractSelectionSqlPicker<SelectionsPicker> {


        private SelectionsPicker() {
            super(tableName);
        }

        private SelectionsPicker(String abbr) {
            super(tableName, abbr);
        }

        @Override
        public SelectionsPicker getThis() {
            return this;
        }

        public Optional<A> find() {
            Map<String, Object> resultMap = select(selections).select();
            return entityFactory.build(resultMap, aggregateClass, selectableFields);
        }

        public A get() {
            return find().orElseThrow(() ->
                    new SqlChainRuntimeException("无法获取 " + aggregateClass.getSimpleName() + "，因为其不存在"));
        }

        public List<A> list() {
            SelectionEntityCache.openCache();

            try {
                List<Map<String, Object>> resultMapList = select(selections).selectMany();
                return entityFactory.build(resultMapList, aggregateClass, selectableFields);
            } finally {
                SelectionEntityCache.closeCache();
            }
        }

        public ListAndCount<A> listAndCount() {
            List<A> list = list();
            long count = count();
            ListAndCount<A> result = new ListAndCount<>();
            result.setList(list);
            result.setTotal(count);
            return result;
        }

        public Page<A> page(PagingParams params) {
            limit(params);
            ListAndCount<A> lc = listAndCount();
            return Page.of(params, lc.getList(), lc.getTotal());
        }

        public long sum(String col) {
            clearColumns();
            clearLimits();
            select("IFNULL(sum(" + col + "), 0)");
            return crudMapper.selectLong(toString());
        }

    }

    /**
     * 需要当前时间的 field
     */
    private static class CurTimeRequiredField {
        private final TimeType type;
        private final Field field;
        private final boolean overrideNoneNull;

        private CurTimeRequiredField(TimeType type, Field field, boolean overrideNoneNull) {
            this.overrideNoneNull = overrideNoneNull;
            this.type = type == TimeType.AUTO ? autoSelect(field) : type;
            this.type.check(field);
            this.field = field;
        }

        /**
         * 给实体的对应 field 设置当前时间
         *
         * @param entity 需要设置时间的实体
         */
        private void set(Object entity) {
            if (!overrideNoneNull) {
                try {
                    if (field.get(entity) != null) {
                        return;
                    }
                } catch (IllegalAccessException e) {
                    throw new SqlChainRuntimeException("设置时间时无法获取当前值", e);
                }
            }
            type.instantConsumer.accept(field, entity);
        }

        /**
         * 自动选择时间类型
         *
         * @param field 需要自动选择时间类型的 field
         * @return 自动选择的时间类型
         */
        private TimeType autoSelect(Field field) {
            Class<?> fieldType = field.getType();
            if (fieldType == long.class || fieldType == Long.class || fieldType == int.class
                    || fieldType == Integer.class) {
                return TimeType.EPOCH_SECOND;
            }
            if (fieldType == Date.class) {
                return TimeType.DATE;
            }
            if (fieldType == LocalDate.class) {
                return TimeType.LOCAL_DATE;
            }
            if (fieldType == LocalTime.class) {
                return TimeType.LOCAL_TIME;
            }
            if (fieldType == LocalDateTime.class) {
                return TimeType.LOCAL_DATE_TIME;
            }
            throw new SqlChainRuntimeException("不支持给 " + fieldType + " 赋予时间");
        }
    }

    /**
     * 自动生成的 field
     */
    private static class GeneratedValueField {
        private final ValueGenerator<?> generator;
        private final Field field;

        private GeneratedValueField(Class<? extends ValueGenerator<?>> generatorClass, Field field) {
            try {
                this.generator = generatorClass.newInstance();
            } catch (Exception e) {
                throw new SqlChainInitException("无法获取生成器失败", e);
            }
            this.field = field;

            Class<?> valueType = Util
                    .actualTypeArgumentsOfGenericInterface(generator.getClass(), ValueGenerator.class)[0];
            if (!ClassUtils.isAssignable(valueType, field.getType())) {
                throw new SqlChainInitException("生成器 " + generator.getClass() + " 不适用于 " + field);
            }
        }

        /**
         * 给实体的对应 field 设置当前时间
         *
         * @param entity 需要设置时间的实体
         */
        private void set(Object entity) {
            Object generatedValue = generator.generate();
            try {
                field.set(entity, generatedValue);
            } catch (IllegalAccessException e) {
                throw new SqlChainRuntimeException("无法给 " + field + " 设置生成的值", e);
            }
        }
    }
}
