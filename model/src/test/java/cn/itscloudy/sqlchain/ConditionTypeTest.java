package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConditionTypeTest {

    @ParameterizedTest
    @MethodSource
    void shouldGenerateSegment(ConditionType type, Object val, String segment) {
        String whereClause = type.genConditionSeg("col", val);

        assertEquals(whereClause, segment);
    }

    private static Stream<Arguments> shouldGenerateSegment() {
        return Stream.of(
                Arguments.of(ConditionType.EQUAL, "v", "col = 'v'"),
                Arguments.of(ConditionType.EQUAL, 1, "col = 1"),
                Arguments.of(ConditionType.NOT_EQUAL, "v", "col != 'v'"),
                Arguments.of(ConditionType.NOT_EQUAL, 1, "col != 1"),
                Arguments.of(ConditionType.GREATER, "v", "col > 'v'"),
                Arguments.of(ConditionType.GREATER, 1, "col > 1"),
                Arguments.of(ConditionType.GREATER_EQUAL, "v", "col >= 'v'"),
                Arguments.of(ConditionType.GREATER_EQUAL, 1, "col >= 1"),
                Arguments.of(ConditionType.LESS, "v", "col < 'v'"),
                Arguments.of(ConditionType.LESS, 1, "col < 1"),
                Arguments.of(ConditionType.LESS_EQUAL, "v", "col <= 'v'"),
                Arguments.of(ConditionType.LESS_EQUAL, 1, "col <= 1"),
                Arguments.of(ConditionType.IN, Arrays.asList(1, 2), "col IN (1,2)"),
                Arguments.of(ConditionType.IN, new int[]{1, 2}, "col IN (1,2)"),
                Arguments.of(ConditionType.IN, Arrays.asList("a", "b"), "col IN ('a','b')"),
                Arguments.of(ConditionType.IN, new String[]{"a", "b"}, "col IN ('a','b')"),
                Arguments.of(ConditionType.NOT_IN, Arrays.asList(1, 2), "col NOT IN (1,2)"),
                Arguments.of(ConditionType.NOT_IN, new int[]{1, 2}, "col NOT IN (1,2)"),
                Arguments.of(ConditionType.NOT_IN, Arrays.asList("a", "b"), "col NOT IN ('a','b')"),
                Arguments.of(ConditionType.NOT_IN, new String[]{"a", "b"}, "col NOT IN ('a','b')"),
                Arguments.of(ConditionType.BITWISE_MATCH, 4, "col & 4 = 4"),
                Arguments.of(ConditionType.BITWISE_NOT_MATCH, 4, "~col | 4 = ~col"),
                Arguments.of(ConditionType.BITWISE_PARTIAL_MATCH, 6, "col & 6 > 0"),
                Arguments.of(ConditionType.LIKE, "v", "col LIKE 'v'"),
                Arguments.of(ConditionType.LIKE, 1, "col LIKE 1"),
                Arguments.of(ConditionType.NOT_LIKE, "v", "col NOT LIKE 'v'"),
                Arguments.of(ConditionType.NOT_LIKE, 1, "col NOT LIKE 1"),
                Arguments.of(ConditionType.CONTAIN, "v", "col LIKE '%v%'"),
                Arguments.of(ConditionType.NOT_CONTAIN, "v", "col NOT LIKE '%v%'"),
                Arguments.of(ConditionType.IS_NULL, "v", "col IS NULL"),
                Arguments.of(ConditionType.IS_NOT_NULL, "v", "col IS NOT NULL")
        );
    }

    @Test
    void shouldThrowIfInNonArrayOrList() {
        Object invalidObject = new Object();

        SqlChainRuntimeException inEx = assertThrows(SqlChainRuntimeException.class,
                () -> ConditionType.IN.genConditionSeg("col", invalidObject));
        SqlChainRuntimeException notInEx = assertThrows(SqlChainRuntimeException.class,
                () -> ConditionType.NOT_IN.genConditionSeg("col", invalidObject));

        assertEquals("参数非集合、非一维数组！", inEx.getMessage());
        assertEquals("参数非集合、非一维数组！", notInEx.getMessage());
    }

    @ParameterizedTest
    @MethodSource
    void shouldTransferPrimitiveArrayToObjectArray(Object value, Class<?> transferredObjectClass) {
        Object transferredObject = ConditionType.transferPrimitiveArrayToObjectArray(value);
        assertEquals(transferredObjectClass, transferredObject.getClass());
    }

    private static Stream<Arguments> shouldTransferPrimitiveArrayToObjectArray() {
        return Stream.of(
                Arguments.of(new Object(), Object.class),
                Arguments.of(new int[]{}, Integer[].class),
                Arguments.of(new long[]{}, Long[].class),
                Arguments.of(new float[]{}, Float[].class),
                Arguments.of(new double[]{}, Double[].class),
                Arguments.of(new short[]{}, Short[].class),
                Arguments.of(new byte[]{}, Byte[].class),
                Arguments.of(new boolean[]{}, Boolean[].class),
                Arguments.of(new char[]{}, Character[].class)
        );
    }

}
