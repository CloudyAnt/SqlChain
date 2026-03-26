package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.AggregatedEntity;
import cn.itscloudy.sqlchain.annotation.Column;
import cn.itscloudy.sqlchain.annotation.Enumerated;
import cn.itscloudy.sqlchain.annotation.InitMethod;
import cn.itscloudy.sqlchain.domain.CustomValueEnum;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import static cn.itscloudy.sqlchain.SqlChainConfig.entityFactory;

/**
 * 数据 field。处理实体字段和数据库列的相互映射
 * TODO 将 filed-column 映射方法以变量形式储存，初始化时检测是否可映射
 */
@Slf4j
public class DataField extends AccessibleField {
    private static final Map<Field, DataField> SINGLETONS = new HashMap<>();

    private final Accessor accessor;

    /**
     * 从数据库取值时的片段<p>
     * 有些列可能需要使用 CAST 函数后才能正确映射<p>
     * 例如字段为 Integer 类型，而数据库列为 TINYINT，则应该使用 {@link Column} 并指定 castTo 为 {@link DataType#SIGNED}。
     * 最终选择片段将是 {@code CAST(col AS SIGNED) AS col}
     */
    @Getter
    private final String selection;

    /**
     * Column 注解
     */
    private final Column column;

    /**
     * 是否可为 null
     */
    private final boolean nullable;

    /**
     * 称谓。在错误信息和日志中使用，以方便识别
     */
    @Getter
    private final String appellation;

    /**
     * Field 类型的称谓。在错误信息和日志中使用，以方便识别
     */
    @Getter
    private final String typeAppellation;

    /**
     * 代理。负责在数据库 - 模型之间的数据转换
     */
    private final Agent agent;

    protected static DataField of(Field field) {
        assert field != null;
        DataField existing = SINGLETONS.get(field);
        if (existing != null) {
            return existing;
        }

        DataField created = new DataField(field);
        SINGLETONS.put(field, created);
        return created;
    }

    private DataField(Field field) {
        super(field);
        accessor = new Accessor(field);

        this.appellation = accessor.getAppellation();
        this.typeAppellation = accessor.getTypeAppellation();

        column = field.getAnnotation(Column.class);
        nullable = column == null || column.nullable();

        if (field.getType().isEnum()) {
            agent = new EnumAgent();
        } else if (field.isAnnotationPresent(AggregatedEntity.class)) {
            agent = new AggregatedEntityAgent();
        } else {
            agent = new PlainAgent();
        }

        String columnName = agent.getColumnName();
        selection = (column == null || DataType.UNSPECIFIED.equals(column.castTo())) ?
                columnName : column.castTo().cast(columnName);
    }

    public String getColumnName() {
        return agent.getColumnName();
    }

    /**
     * @param nullableCheck 是否检查可空性
     */
    public Object get(Object entity, boolean nullableCheck) {
        Object value = accessor.get(entity);
        if (value != null) {
            value = agent.fromFieldToData(value); // 1. value 在这一步可能被转为 entity id 或 enum 对应值
        }
        // 2. 所以这里重新检查 value 是否为 null
        if (value == null && nullableCheck && !nullable) {
            throw new SqlChainRuntimeException(appellation + "（或其 id）不可为空！");
        }
        return value;
    }

    public Object get(Object obj) {
        return get(obj, true);
    }

    public void set(Object entity, Object value, boolean nullableCheck) {
        if (value != null) { // 如果是 aggregatedEntity，value 此时为 aggregatedEntity id
            value = agent.fromDataToField(value); // 1. value 在这一步可能被转为 entity 或 enum
        }
        // 2. 所以在这里重新检查 value 是否为 null
        if (value == null && nullableCheck && !nullable) {
            throw new SqlChainRuntimeException(appellation + "（或其 id）不可设置为空！");
        }
        accessor.set(entity, value);
    }

    public void set(Object entity, Object value) {
        set(entity, value, true);
    }

    private abstract class Agent {

        private final String columnName;

        private Agent() {
            columnName = getColumnName0();
        }

        protected Object fromDataToField(Object o) {
            try {
                return fromDataToFieldImpl(o);
            } catch (Throwable t) {
                throw new SqlChainRuntimeException("无法将 " + o + " 赋值给 " + appellation, t);
            }
        }

        protected Object fromFieldToData(Object o) {
            try {
                return fromFieldToDataImpl(o);
            } catch (Throwable t) {
                throw new SqlChainRuntimeException("无法将 " + appellation + " 转为存储值 ", t);
            }
        }


        protected abstract Object fromDataToFieldImpl(Object o);

        protected abstract Object fromFieldToDataImpl(Object o);

        @InitMethod
        protected String getColumnName0() {
            String specifiedColumnName = getSpecifiedColumnName();
            return specifiedColumnName == null ?
                    Util.lowerCamelToLowerUnderscore(field.getName()) : specifiedColumnName;
        }

        private String getColumnName() {
            return columnName;
        }

        protected String getSpecifiedColumnName() {
            return (column == null || "".equals(column.value())) ? null : column.value();
        }
    }

    private class PlainAgent extends Agent {

        @Override
        protected Object fromDataToFieldImpl(Object o) {
            return D2FMapper.data2FieldType(o, field);
        }

        @Override
        protected Object fromFieldToDataImpl(Object o) {
            return o;
        }

    }

    private class AggregatedEntityAgent extends Agent {

        /**
         * AggregatedEntity 注解。当前字段非枚举时有效
         */
        private final AggregatedEntity aggregatedEntity;

        private final DataField idDataField;

        private final Field idField;

        public AggregatedEntityAgent() {
            aggregatedEntity = field.getAnnotation(AggregatedEntity.class);
            String idFieldName = aggregatedEntity.id();
            idField = "".equals(idFieldName) ?
                    SingleIdFieldFinder.find(DataField.this.field.getType()) :
                    Util.findField(field.getType(), idFieldName).orElseThrow(() ->
                            new SqlChainInitException("不存在指定给 " + appellation + " 的 id 字段 " + idFieldName));
            this.idDataField = of(idField);
        }

        @Override
        protected Object fromDataToFieldImpl(Object o) {
            try {
                // TODO 尝试使用 IdField 并支持组合 id
                Object mappedId = D2FMapper.data2FieldType(o, idField);
                if (aggregatedEntity.fetchEagerly()) {
                    // 立刻获取此实体
                    return SelectionEntityCache.get(DataField.this.getType(), mappedId, nullable);
                } else {
                    // 创建实体并给 id 赋值
                    Object entity = entityFactory.build(DataField.this.getType());
                    idField.setAccessible(true);
                    idField.set(entity, mappedId);
                    return entity;
                }
            } catch (Exception e) {
                throw new SqlChainRuntimeException("无法赋值给实体 " + appellation, e);
            }
        }

        @Override
        protected Object fromFieldToDataImpl(Object o) {
            return idDataField.get(o);
        }

        @Override
        protected String getColumnName0() {
            String specifiedColumnName = getSpecifiedColumnName();
            return specifiedColumnName == null ?
                    Util.lowerCamelToLowerUnderscore(field.getName()) + "_id" : specifiedColumnName;
        }
    }

    private class EnumAgent extends Agent {

        /**
         * 枚举值数组。当前字段为枚举，且 {@link Enumerated#value()} 不为 {@link EnumType#CUSTOM} 时有效
         */
        private final Enum<?>[] enumsConstants;

        /**
         * 自定义枚举值数组。当前字段为自定义枚举，且 {@link Enumerated#value()} 为 {@link EnumType#CUSTOM} 时有效
         */
        private CustomValueEnum[] customValueEnums;

        /**
         * Enumerated 注解。当前字段是枚举时有效
         */
        private final Enumerated enumerated;

        private final EnumType enumType;

        /**
         * 无匹配时的默认值
         */
        private final Enum<?> defaultOnNoneMatch;

        /**
         * 数据库取出值 -> field 数据映射器
         */
        private final Function<Object, Object> d2fValueMapper;

        protected EnumAgent() {
            enumerated = field.getAnnotation(Enumerated.class);
            enumsConstants = (Enum<?>[]) field.getType().getEnumConstants();
            defaultOnNoneMatch = initDefaultEnumOnNoneMatch();
            enumType = getEnumType(enumerated);
            if (enumType == EnumType.ORDINAL) {
                d2fValueMapper = this::getEnumByOrdinal;
            } else if (enumType == EnumType.CUSTOM) {
                if (!CustomValueEnum.class.isAssignableFrom(field.getType())) {
                    throw new SqlChainInitException(typeAppellation + " 未实现 " + CustomValueEnum.class +
                            " 接口，所以不能使用自定义枚举值作为 " + appellation + " 的数据库映射");
                }
                customValueEnums = (CustomValueEnum[]) enumsConstants;
                d2fValueMapper = this::getEnumByCustomValue;
            } else {
                d2fValueMapper = this::getEnumByString;
            }
        }

        @Override
        protected Object fromDataToFieldImpl(Object o) {
            return d2fValueMapper.apply(o);
        }

        @Override
        protected Object fromFieldToDataImpl(Object o) {
            return enumType.map((Enum<?>) o);
        }

        private Enum<?> getEnumByString(Object value) {
            for (Enum<?> e : enumsConstants) {
                if (e.name().equals(value.toString())) {
                    return e;
                }
            }
            return getDefaultEnumOnNoneMatch(value, () ->
                    new SqlChainRuntimeException("不存在 " + typeAppellation + " 的枚举值：" + value));
        }

        private Enum<?> getEnumByCustomValue(Object value) {
            for (int i = 0; i < customValueEnums.length; i++) {
                Object customValue = customValueEnums[i].customValue();
                Object mappedValue = D2FMapper.data2Type(value, customValue.getClass());
                if (Objects.equals(customValue, mappedValue)) {
                    return enumsConstants[i];
                }
            }
            return getDefaultEnumOnNoneMatch(value, () ->
                    new SqlChainRuntimeException("不存在 " + typeAppellation + " 的自定义枚举值：" + value));
        }

        private Enum<?> getEnumByOrdinal(Object value) {
            Integer mappedValue = D2FMapper.data2Type(value, Integer.class, (x, dataClass) ->
                    new SqlChainRuntimeException(value + " 不可转为整数，所以不能转为枚举 field" + appellation, x));
            try {
                return enumsConstants[mappedValue];
            } catch (ArrayIndexOutOfBoundsException e) {
                return getDefaultEnumOnNoneMatch(value,
                        () -> new SqlChainRuntimeException("序数 " + mappedValue + " 超过枚举数组 " +
                                Arrays.toString(enumsConstants) + " 下标边界，所以不能转为枚举 field " + appellation));
            }
        }

        @InitMethod
        private Enum<?> initDefaultEnumOnNoneMatch() {
            String def;
            if (enumerated != null && !"".equals(def = enumerated.defaultOnNoneMatch())) {
                for (Enum<?> e : enumsConstants) {
                    if (e.name().equals(def)) {
                        return e;
                    }
                }
                throw new SqlChainInitException("不存在 " + typeAppellation + " 中的枚举 " + def);
            }
            return null;
        }

        private Enum<?> getDefaultEnumOnNoneMatch(Object value, Supplier<SqlChainRuntimeException> eSupplier) {
            if (defaultOnNoneMatch != null) {
                log.info("无对应 " + value + " 的 " + typeAppellation + " 枚举，使用无匹配时的默认值 " + defaultOnNoneMatch);
                return defaultOnNoneMatch;
            }
            throw eSupplier.get();
        }

        /**
         * 获取枚举类型
         */
        private EnumType getEnumType(Enumerated enumerated) {
            if (enumerated == null) {
                // 若实现了 CustomValueEnum，则使用 CUSTOM
                if (CustomValueEnum.class.isAssignableFrom(field.getType())) {
                    return EnumType.CUSTOM;
                }
                // 默认 ORDINAL
                return EnumType.ORDINAL;
            }
            return enumerated.value();
        }
    }

}
