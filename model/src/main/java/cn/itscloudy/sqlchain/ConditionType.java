package cn.itscloudy.sqlchain;


import com.google.common.annotations.VisibleForTesting;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.util.Arrays;
import java.util.Collection;

/**
 * where 条件类型
 */
public enum ConditionType {
    /**
     * 等于
     */
    EQUAL((c, v) -> c + " = " + o2s(v)),
    /**
     * 不等
     */
    NOT_EQUAL((c, v) -> c + " != " + o2s(v)),
    /**
     * 大于
     */
    GREATER((c, v) -> c + " > " + o2s(v)),
    /**
     * 大于等于
     */
    GREATER_EQUAL((c, v) -> c + " >= " + o2s(v)),
    /**
     * 小于
     */
    LESS((c, v) -> c + " < " + o2s(v)),
    /**
     * 小于等于
     */
    LESS_EQUAL((c, v) -> c + " <= " + o2s(v)),
    /**
     * 在集合（数组）中
     */
    IN((c, v) -> in(c, v, " IN ")),
    /**
     * 不在集合（数组）中
     */
    NOT_IN((c, v) -> in(c, v, " NOT IN ")),
    /**
     * 位运算匹配。需保证字段和值为整形
     */
    BITWISE_MATCH((c, v) -> c + " & " + v + " = " + v),
    /**
     * 位运算不匹配。需保证字段和值为整形
     */
    BITWISE_NOT_MATCH((c, v) -> '~' + c + " | " + v + " = ~" + c),
    /**
     * 位运算部分匹配。需保证字段和值为整形
     */
    BITWISE_PARTIAL_MATCH((c, v) -> c + " & " + v + " > 0"),
    /**
     * 包含（LIKE %值%）
     */
    CONTAIN((c, v) -> c + " LIKE '%" + v + "%'"),
    /**
     * 不包含（NOT LIKE %值%）
     */
    NOT_CONTAIN((c, v) -> c + " NOT LIKE '%" + v + "%'"),
    /**
     * 像
     */
    LIKE((c, v) -> c + " LIKE " + o2s(v)),
    /**
     * 不像
     */
    NOT_LIKE((c, v) -> c + " NOT LIKE " + o2s(v)),
    /**
     * 是 NULL
     */
    IS_NULL((c, v) -> c + " IS NULL"),
    /**
     * 不是 NULL
     */
    IS_NOT_NULL((c, v) -> c + " IS NOT NULL");

    final ConditionSegGenerator conditionSegGenerator;

    /**
     * @param conditionSegGenerator where 条件生成器
     */
    ConditionType(ConditionSegGenerator conditionSegGenerator) {
        this.conditionSegGenerator = conditionSegGenerator;
    }

    public String genConditionSeg(String column, Object val) {
        return conditionSegGenerator.gen(column, val);
    }

    public String genWhereClause(String column, Object val) {
        return conditionSegGenerator.gen(column, val);
    }

    private static String in(String key, Object value, String id) {
        if (value.getClass().isArray()) {
            try {
                value = Arrays.asList((Object[]) value);
            } catch (ClassCastException e) {
                value = transferPrimitiveArrayToObjectArray(value);
                value = Arrays.asList((Object[]) value);
            }
        }
        if (value instanceof Collection<?>) {
            Collection<?> collection = (Collection<?>) value;
            if (collection.isEmpty()) {
                return "1 = 0";
            }

            StringBuilder sb = new StringBuilder();
            boolean firstSet = false;
            for (Object o : collection) {
                if (firstSet) {
                    sb.append(",").append(o2s(o));
                } else {
                    sb.append("(").append(o2s(o));
                    firstSet = true;
                }
            }
            sb.append(")");
            return key + id + sb;
        } else {
            throw new SqlChainRuntimeException("参数非集合、非一维数组！");
        }
    }

    /**
     * 如果 value 是 primitive array 则转为 object array。否则不变
     */
    @VisibleForTesting
    protected static Object transferPrimitiveArrayToObjectArray(Object value) {
        if (value instanceof int[]) {
            int[] primitiveArray = (int[]) value;
            Integer[] objectArray = new Integer[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof long[]) {
            long[] primitiveArray = (long[]) value;
            Long[] objectArray = new Long[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof float[]) {
            float[] primitiveArray = (float[]) value;
            Float[] objectArray = new Float[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof double[]) {
            double[] primitiveArray = (double[]) value;
            Double[] objectArray = new Double[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof short[]) {
            short[] primitiveArray = (short[]) value;
            Short[] objectArray = new Short[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof byte[]) {
            byte[] primitiveArray = (byte[]) value;
            Byte[] objectArray = new Byte[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof boolean[]) {
            boolean[] primitiveArray = (boolean[]) value;
            Boolean[] objectArray = new Boolean[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        } else if (value instanceof char[]) {
            char[] primitiveArray = (char[]) value;
            Character[] objectArray = new Character[primitiveArray.length];
            for (int i = 0; i < primitiveArray.length; i++) {
                objectArray[i] = primitiveArray[i];
            }
            value = objectArray;
        }
        return value;
    }

    /**
     * 将 object 转为 sql 使用的值
     */
    private static String o2s(Object o) {
        return Field2DataMapper.object2sqlValue(o);
    }

    /**
     * 条件语句生成器
     */
    @FunctionalInterface
    public interface ConditionSegGenerator {
        String gen(String column, Object val);
    }
}
