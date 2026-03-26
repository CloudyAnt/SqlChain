package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import org.apache.commons.lang3.ClassUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 数据映射器
 * <a href="https://dev.mysql.com/doc/connector-j/8.0/en/connector-j-reference-type-conversions.html">官方文档</a>
 * TODO 梳理可转换的类型对
 */
class D2FMapper {
    private D2FMapper() {
    }

    /**
     * 数据库取出值 -> field 数据映射器
     */
    private static final Map<Class<?>, Mapper> mappers = new HashMap<>();

    static {
        mappers.put(Integer.class, (data, et) -> {
            if (boolean.class == et || Boolean.class == et) {
                return 0 < (Integer) data;
            }
            throw new SqlChainRuntimeException("不支持将 Integer 转为 " + et);
        });
        mappers.put(Boolean.class, (data, et) -> {
            if (int.class == et || Integer.class == et) {
                return Boolean.TRUE.equals(data) ? 1 : 0;
            }
            throw new SqlChainRuntimeException("不支持将 Boolean 转为 " + et);
        });
        mappers.put(Long.class, (data, et) -> {
            if (int.class == et || Integer.class == et) {
                return ((Long) data).intValue();
            }
            throw new SqlChainRuntimeException("不支持将 Long 转为 " + et);
        });
        mappers.put(Double.class, (data, et) -> {
            if (float.class == et || Float.class == et) {
                return ((Double) data).floatValue();
            }
            throw new SqlChainRuntimeException("不支持将 Double 转为 " + et);
        });
        mappers.put(BigInteger.class, (data, et) -> {
            if (int.class == et || Integer.class == et) {
                return ((BigInteger) data).intValue();
            }
            if (long.class == et || Long.class == et) {
                return ((BigInteger) data).longValue();
            }
            throw new SqlChainRuntimeException("不支持将 BigInteger 转为 " + et);
        });
        mappers.put(BigDecimal.class, (data, et) -> {
            if (double.class == et || Double.class == et) {
                return ((BigDecimal) data).doubleValue();
            }
            if (float.class == et || Float.class == et) {
                return ((BigDecimal) data).floatValue();
            }
            throw new SqlChainRuntimeException("不支持将 BigDecimal 转为 " + et);
        });
        mappers.put(Timestamp.class, (data, et) -> {
            if (LocalDateTime.class == et) {
                return ((Timestamp) data).toLocalDateTime();
            }
            if (Date.class == et) {
                return Date.from(((Timestamp) data).toInstant());
            }
            throw new SqlChainRuntimeException("不支持将 Timestamp 转为 " + et);
        });
        mappers.put(java.sql.Date.class, (data, et) -> {
            if (Date.class == et) {
                return new Date(((java.sql.Date) data).getTime());
            }
            if (LocalDate.class == et) {
                return ((java.sql.Date) data).toLocalDate();
            }
            throw new SqlChainRuntimeException("不支持将 java.sql.Date 转为 " + et);
        });
        mappers.put(byte[].class, (data, et) -> {
            if (String.class == et) {
                return new String((byte[]) data);
            }
            throw new SqlChainRuntimeException("不支持将 byte 数组转为 " + et);
        });

    }

    /**
     * 将数据转为 field 需要的值
     *
     * @param data  数据
     * @param field field
     * @return 转换后的值
     */
    public static Object data2FieldType(Object data, Field field) {
        return data2Type(data, field.getType(), (x, dataClass) ->
                new SqlChainRuntimeException("不支持将 " + dataClass + " 赋值给 " + field, x));
    }

    /**
     * 将数据转为需要的值
     *
     * @param data         数据
     * @param expectedType 转换类型
     * @return 转换后的值
     */
    public static <O> O data2Type(Object data, Class<O> expectedType) {
        return data2Type(data, expectedType, (x, dataClass) ->
                new SqlChainRuntimeException("不支持将 " + dataClass + " 转为 " + expectedType, x));
    }

    /**
     * 将数据转为需要的值
     *
     * @param data         数据
     * @param expectedType 转换类型
     * @return 转换后的值
     */
    @SuppressWarnings("unchecked")
    public static <O> O data2Type(Object data, Class<O> expectedType,
                                  BiFunction<Throwable, Class<?>, SqlChainRuntimeException> exceptionExchanger) {
        if (data == null) {
            return null;
        }

        Class<?> dataClass = data.getClass();
        if (ClassUtils.isAssignable(dataClass, expectedType)) {
            return (O) data;
        }

        Mapper mapper = mappers.get(dataClass);
        if (mapper == null) {
            throw new SqlChainRuntimeException("不支持将 " + dataClass + " 转为 " + expectedType);
        }
        return (O) getOrThrow(() -> mapper.map(data, expectedType), x -> exceptionExchanger.apply(x, dataClass));
    }

    /**
     * 数据库列 -> field 数据映射器
     */
    @FunctionalInterface
    private interface Mapper {

        Object map(Object data, Class<?> expectedType);

    }

    private static <T> T getOrThrow(Supplier<T> supplier, Function<Exception, RuntimeException> exceptionExchanger) {
        try {
            return supplier.get();
        } catch (Exception e) {
            throw exceptionExchanger.apply(e);
        }
    }
}
