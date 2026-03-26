package cn.itscloudy.sqlchain.domain;

import cn.itscloudy.sqlchain.BoundType;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static cn.itscloudy.sqlchain.BoundType.CLOSED;
import static cn.itscloudy.sqlchain.BoundType.OPEN;
import static org.junit.jupiter.api.Assertions.*;

class RangeTest {

    @ParameterizedTest
    @EnumSource(IntIntervalTestCase.class)
    void shouldResolveIntIntervals(IntIntervalTestCase testCase) {
        Range<Integer> range = Range.ofInterval(testCase.interval, Integer::parseInt);

        asserRange(testCase.lb, testCase.lbt, testCase.rb, testCase.rbt, range);
    }

    @AllArgsConstructor
    private enum IntIntervalTestCase {
        INT_OPEN_RANGE("(1,2)", 1, OPEN, 2, OPEN),
        INT_CLOSED_RANGE("[3,4]", 3, CLOSED, 4, CLOSED),
        INT_OPEN_CLOSED_RANGE("(5,6]", 5, OPEN, 6, CLOSED),
        INT_CLOSED_OPEN_RANGE("[7,8)", 7, CLOSED, 8, OPEN),
        ;

        private final String interval;
        private final Object lb;
        private final BoundType lbt;
        private final Object rb;
        private final BoundType rbt;
    }

    @ParameterizedTest
    @MethodSource
    void shouldThrowOnBadIntIntervals(String interval, String message) {
        SqlChainRuntimeException exception = assertThrows(SqlChainRuntimeException.class,
                () -> Range.<Integer>ofInterval(interval, Integer::parseInt));
        assertEquals(exception.getMessage(), message);
    }

    private static Stream<Arguments> shouldThrowOnBadIntIntervals() {
        return Stream.of(
                Arguments.of(null, "无法解析，因为区间表达式为 null"),
                Arguments.of("", "无法解析的区间表达式 "),
                Arguments.of("a", "无法解析的区间表达式 a"),
                Arguments.of("(a,b)", "无法解析的区间表达式 (a,b)"),
                Arguments.of("1", "无法解析的区间表达式 1"),
                Arguments.of("1,2", "无法解析的区间表达式 1,2"),
                Arguments.of("(1,2", "无法解析的区间表达式 (1,2"),
                Arguments.of("[1,2", "无法解析的区间表达式 [1,2"),
                Arguments.of("1,2)", "无法解析的区间表达式 1,2)"),
                Arguments.of("1,2]", "无法解析的区间表达式 1,2]"),
                Arguments.of("(1)", "无法解析的区间表达式 (1)"),
                Arguments.of("[1]", "无法解析的区间表达式 [1]"),
                Arguments.of("(1]", "无法解析的区间表达式 (1]"),
                Arguments.of("[1)", "无法解析的区间表达式 [1)"),
                Arguments.of("()", "无法解析的区间表达式 ()"),
                Arguments.of("[]", "无法解析的区间表达式 []"),
                Arguments.of("{1,2}", "无法解析的区间表达式 {1,2}")
        );
    }

    @Test
    void shouldMutateRange() {
        Range<Integer> integerRange = new Range<>(1, CLOSED, 2, OPEN);

        Range<Float> floatRange = integerRange.mutate(i -> (float) i);
        asserRange(1f, CLOSED, 2f, OPEN, floatRange);
    }

    @Test
    void shouldSwapRangeBoundValue() {
        Range<Integer> range = new Range<>(2, CLOSED, 1, OPEN);

        Range<Integer> swappedRange = range.swapBoundValue();
        assertEquals(1, swappedRange.getLeft());
        assertEquals(CLOSED, swappedRange.getLeftType());
        assertEquals(2, swappedRange.getRight());
        assertEquals(OPEN, swappedRange.getRightType());
    }

    @ParameterizedTest
    @MethodSource
    void shouldToRightString(Range<Integer> range, String s) {
        assertEquals(s, range.toString());
    }

    private static Stream<Arguments> shouldToRightString() {
        return Stream.of(
                Arguments.of(new Range<>(1, CLOSED, 2, OPEN), "[1,2)"),
                Arguments.of(new Range<>(1, OPEN, 2, CLOSED), "(1,2]"),
                Arguments.of(new Range<>(1, OPEN, 2, OPEN), "(1,2)"),
                Arguments.of(new Range<>(1, CLOSED, 2, CLOSED), "[1,2]")
        );
    }

    @ParameterizedTest
    @MethodSource
    void shouldGenerateSqlSegment(Range<?> range, String sql) {
        assertEquals(sql, Range.toSqlSegment(range, "col"));
    }

    private static Stream<Arguments> shouldGenerateSqlSegment() {
        return Stream.of(
                Arguments.of(new Range<>(1, CLOSED, 2, OPEN), "col >= 1 AND col < 2"),
                Arguments.of(new Range<>(1, OPEN, 2, CLOSED), "col > 1 AND col <= 2"),
                Arguments.of(new Range<>(1, OPEN, 2, OPEN), "col > 1 AND col < 2"),
                Arguments.of(new Range<>(1, CLOSED, 2, CLOSED), "col >= 1 AND col <= 2"),
                Arguments.of(new Range<>(1, OPEN, null, null), "col > 1"),
                Arguments.of(new Range<>(1, CLOSED, null, null), "col >= 1"),
                Arguments.of(new Range<>(null, null, 2, OPEN), "col < 2"),
                Arguments.of(new Range<>(null, null, 2, CLOSED), "col <= 2")
        );
    }

    @Test
    void shouldGetRangeUpTo() {
        Range<Integer> closedRange = Range.upTo(100, CLOSED);
        Range<Integer> openRange = Range.upTo(100, OPEN);

        assertEquals("col <= 100", Range.toSqlSegment(closedRange, "col"));
        assertEquals("col < 100", Range.toSqlSegment(openRange, "col"));
        assertTrue(closedRange.test(100));
        assertFalse(openRange.test(100));
        assertTrue(openRange.test(Integer.MIN_VALUE));
        assertTrue(closedRange.test(Integer.MIN_VALUE));
        assertFalse(closedRange.test(Integer.MAX_VALUE));
        assertFalse(openRange.test(Integer.MAX_VALUE));
    }

    @Test
    void shouldGetRangeDownTo() {
        Range<Integer> closedRange = Range.downTo(100, CLOSED);
        Range<Integer> openRange = Range.downTo(100, OPEN);

        assertEquals("col >= 100", Range.toSqlSegment(closedRange, "col"));
        assertEquals("col > 100", Range.toSqlSegment(openRange, "col"));
        assertTrue(closedRange.test(100));
        assertFalse(openRange.test(100));
        assertTrue(openRange.test(Integer.MAX_VALUE));
        assertTrue(closedRange.test(Integer.MAX_VALUE));
        assertFalse(closedRange.test(Integer.MIN_VALUE));
        assertFalse(openRange.test(Integer.MIN_VALUE));
    }

    @Test
    void shouldGetSingleton() {
        Range<Integer> singleton = Range.singleton(1);
        asserRange(1, CLOSED, 1, CLOSED, singleton);
        assertTrue(singleton.test(1));
        assertFalse(singleton.test(-1));
        assertFalse(singleton.test(2));
        assertTrue(singleton.bounded());
        assertTrue(singleton.leftBounded());
        assertTrue(singleton.rightBounded());
    }


    private void asserRange(Object expLb, BoundType expLbt, Object expRb, BoundType expRbt, Range<?> actual) {
        assertEquals(expLb, actual.getLeft());
        assertEquals(expLbt, actual.getLeftType());
        assertEquals(expRb, actual.getRight());
        assertEquals(expRbt, actual.getRightType());
    }
}
