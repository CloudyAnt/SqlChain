package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.CustomValueEnum;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import cn.itscloudy.sqlchain.flag.Flag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConditionsBuilderTest {

    @ParameterizedTest
    @MethodSource
    void shouldAdd(Consumer<TestConditionsBuilder> testConditionsBuilderConsumer, String conditionString) {
        TestConditionsBuilder builder = new TestConditionsBuilder();
        testConditionsBuilderConsumer.accept(builder);

        if (conditionString == null) {
            assertEquals(0, builder.getConditions().size());
        } else {
            assertEquals(conditionString, builder.getConditions().get(0).toString());
        }
    }

    // range 相关测试在 RangeTest 中
    private static Stream<Arguments> shouldAdd() {
        return Stream.of(
                Arguments.of(inline(b -> b.and("name = 'JACK'")), "[AND name = 'JACK']"),
                Arguments.of(inline(b -> b.or("name = 'JACK'")), "[OR name = 'JACK']"),
                Arguments.of(inline(b -> b.and(true, () -> "age = 18")), "[AND age = 18]"),
                Arguments.of(inline(b -> b.and(false, () -> "age = 18")), null),
                Arguments.of(inline(b -> b.or(true, () -> "age = 18")), "[OR age = 18]"),
                Arguments.of(inline(b -> b.or(false, () -> "age = 18")), null),
                Arguments.of(inline(b -> b.and().and("weight = 120").and("height = 170")
                        .done()), "[AND (weight = 120 AND height = 170)]"),
                Arguments.of(inline(b -> b.or().and("weight = 120").and("height = 170")
                        .done()), "[OR (weight = 120 AND height = 170)]"),
                Arguments.of(inline(b -> b.and().or("weight = 120").or("height = 170")
                        .done()), "[AND (weight = 120 OR height = 170)]"),
                Arguments.of(inline(b -> b.or().or("weight = 120").or("height = 170")
                        .done()), "[OR (weight = 120 OR height = 170)]"),
                Arguments.of(inline(b -> b.eq("col", "v")), "[AND col = 'v']"),
                Arguments.of(inline(b -> b.eq("col", PlainEnum.B)), "[AND col = 1]"),
                Arguments.of(inline(b -> b.eq("col", ValueCustomizedEnum.B)), "[AND col = 'B1']"),
                Arguments.of(inline(b -> b.eq("col", ValueCustomizedEnum.B, EnumType.STRING)),
                        "[AND col = 'B']"),
                Arguments.of(inline(b -> b.eq("col", ValueCustomizedEnum.B, EnumType.ORDINAL)),
                        "[AND col = 1]"),
                Arguments.of(inline(b -> b.eq("col", ValueCustomizedEnum.B, EnumType.CUSTOM)),
                        "[AND col = 'B1']"),
                Arguments.of(inline(b -> b.orEq("col", "v")), "[OR col = 'v']"),
                Arguments.of(inline(b -> b.orEq("col", PlainEnum.B)), "[OR col = 1]"),
                Arguments.of(inline(b -> b.orEq("col", ValueCustomizedEnum.B)), "[OR col = 'B1']"),
                Arguments.of(inline(b -> b.orEq("col", ValueCustomizedEnum.B, EnumType.STRING)),
                        "[OR col = 'B']"),
                Arguments.of(inline(b -> b.orEq("col", ValueCustomizedEnum.B, EnumType.ORDINAL)),
                        "[OR col = 1]"),
                Arguments.of(inline(b -> b.orEq("col", ValueCustomizedEnum.B, EnumType.CUSTOM)),
                        "[OR col = 'B1']"),
                Arguments.of(inline(b -> b.ne("col", "v")), "[AND col != 'v']"),
                Arguments.of(inline(b -> b.ne("col", PlainEnum.B)), "[AND col != 1]"),
                Arguments.of(inline(b -> b.ne("col", ValueCustomizedEnum.B)), "[AND col != 'B1']"),
                Arguments.of(inline(b -> b.ne("col", ValueCustomizedEnum.B, EnumType.STRING)),
                        "[AND col != 'B']"),
                Arguments.of(inline(b -> b.ne("col", ValueCustomizedEnum.B, EnumType.ORDINAL)),
                        "[AND col != 1]"),
                Arguments.of(inline(b -> b.ne("col", ValueCustomizedEnum.B, EnumType.CUSTOM)),
                        "[AND col != 'B1']"),
                Arguments.of(inline(b -> b.orNe("col", "v")), "[OR col != 'v']"),
                Arguments.of(inline(b -> b.orNe("col", PlainEnum.B)), "[OR col != 1]"),
                Arguments.of(inline(b -> b.orNe("col", ValueCustomizedEnum.B)), "[OR col != 'B1']"),
                Arguments.of(inline(b -> b.orNe("col", ValueCustomizedEnum.B, EnumType.STRING)),
                        "[OR col != 'B']"),
                Arguments.of(inline(b -> b.orNe("col", ValueCustomizedEnum.B, EnumType.ORDINAL)),
                        "[OR col != 1]"),
                Arguments.of(inline(b -> b.orNe("col", ValueCustomizedEnum.B, EnumType.CUSTOM)),
                        "[OR col != 'B1']"),
                Arguments.of(inline(b -> b.ge("col", 'v')), "[AND col >= 'v']"),
                Arguments.of(inline(b -> b.ge("col", 1)), "[AND col >= 1]"),
                Arguments.of(inline(b -> b.orGe("col", 'v')), "[OR col >= 'v']"),
                Arguments.of(inline(b -> b.orGe("col", 1)), "[OR col >= 1]"),
                Arguments.of(inline(b -> b.gt("col", 'v')), "[AND col > 'v']"),
                Arguments.of(inline(b -> b.gt("col", 1)), "[AND col > 1]"),
                Arguments.of(inline(b -> b.orGt("col", 'v')), "[OR col > 'v']"),
                Arguments.of(inline(b -> b.orGt("col", 1)), "[OR col > 1]"),
                Arguments.of(inline(b -> b.le("col", 'v')), "[AND col <= 'v']"),
                Arguments.of(inline(b -> b.le("col", 1)), "[AND col <= 1]"),
                Arguments.of(inline(b -> b.orLe("col", 'v')), "[OR col <= 'v']"),
                Arguments.of(inline(b -> b.orLe("col", 1)), "[OR col <= 1]"),
                Arguments.of(inline(b -> b.lt("col", 'v')), "[AND col < 'v']"),
                Arguments.of(inline(b -> b.lt("col", 1)), "[AND col < 1]"),
                Arguments.of(inline(b -> b.orLt("col", 'v')), "[OR col < 'v']"),
                Arguments.of(inline(b -> b.orLt("col", 1)), "[OR col < 1]"),
                Arguments.of(inline(b -> b.in("col", Arrays.asList("a", "b"))),
                        "[AND col IN ('a','b')]"),
                Arguments.of(inline(b -> b.in("col", Arrays.asList(1, 2))), "[AND col IN (1,2)]"),
                Arguments.of(inline(b -> b.in("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.STRING)),
                        "[AND col IN ('A','B')]"),
                Arguments.of(inline(b -> b.in("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.ORDINAL)),
                        "[AND col IN (0,1)]"),
                Arguments.of(inline(b -> b.in("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.CUSTOM)),
                        "[AND col IN ('A0','B1')]"),
                Arguments.of(inline(b -> b.orIn("col", Arrays.asList("a", "b"))),
                        "[OR col IN ('a','b')]"),
                Arguments.of(inline(b -> b.orIn("col", Arrays.asList(1, 2))), "[OR col IN (1,2)]"),
                Arguments.of(inline(b -> b.orIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.STRING)),
                        "[OR col IN ('A','B')]"),
                Arguments.of(inline(b -> b.orIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.ORDINAL)),
                        "[OR col IN (0,1)]"),
                Arguments.of(inline(b -> b.orIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.CUSTOM)),
                        "[OR col IN ('A0','B1')]"),
                Arguments.of(inline(b -> b.notIn("col", Arrays.asList("a", "b"))),
                        "[AND col NOT IN ('a','b')]"),
                Arguments.of(inline(b -> b.notIn("col", Arrays.asList(1, 2))),
                        "[AND col NOT IN (1,2)]"),
                Arguments.of(inline(b -> b.notIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.STRING)),
                        "[AND col NOT IN ('A','B')]"),
                Arguments.of(inline(b -> b.notIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.ORDINAL)),
                        "[AND col NOT IN (0,1)]"),
                Arguments.of(inline(b -> b.notIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.CUSTOM)),
                        "[AND col NOT IN ('A0','B1')]"),
                Arguments.of(inline(b -> b.orNotIn("col", Arrays.asList("a", "b"))),
                        "[OR col NOT IN ('a','b')]"),
                Arguments.of(inline(b -> b.orNotIn("col", Arrays.asList(1, 2))),
                        "[OR col NOT IN (1,2)]"),
                Arguments.of(inline(b -> b.orNotIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.STRING)),
                        "[OR col NOT IN ('A','B')]"),
                Arguments.of(inline(b -> b.orNotIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.ORDINAL)),
                        "[OR col NOT IN (0,1)]"),
                Arguments.of(inline(b -> b.orNotIn("col",
                                Arrays.asList(ValueCustomizedEnum.A, ValueCustomizedEnum.B), EnumType.CUSTOM)),
                        "[OR col NOT IN ('A0','B1')]"),
                Arguments.of(inline(b -> b.bitMatch("col", 1)), "[AND col & 1 = 1]"),
                Arguments.of(inline(b -> b.orBitMatch("col", 1)), "[OR col & 1 = 1]"),
                Arguments.of(inline(b -> b.bitNotMatch("col", 1)), "[AND ~col | 1 = ~col]"),
                Arguments.of(inline(b -> b.orBitNotMatch("col", 1)), "[OR ~col | 1 = ~col]"),
                Arguments.of(inline(b -> b.bitPartialMatch("col", 1)), "[AND col & 1 > 0]"),
                Arguments.of(inline(b -> b.orBitPartialMatch("col", 1)), "[OR col & 1 > 0]"),
                Arguments.of(inline(b -> b.bitMatch("col", TestFlag.A, TestFlag.B)),
                        "[AND col & 3 = 3]"),
                Arguments.of(inline(b -> b.orBitMatch("col", TestFlag.A, TestFlag.B)),
                        "[OR col & 3 = 3]"),
                Arguments.of(inline(b -> b.bitNotMatch("col", TestFlag.A, TestFlag.B)),
                        "[AND ~col | 3 = ~col]"),
                Arguments.of(inline(b -> b.orBitNotMatch("col", TestFlag.A, TestFlag.B)),
                        "[OR ~col | 3 = ~col]"),
                Arguments.of(inline(b -> b.bitPartialMatch("col", TestFlag.A, TestFlag.B)),
                        "[AND col & 3 > 0]"),
                Arguments.of(inline(b -> b.orBitPartialMatch("col", TestFlag.A, TestFlag.B)),
                        "[OR col & 3 > 0]"),
                Arguments.of(inline(b -> b.when(true,
                                b1 -> b1.and("TRUE"), b1 -> b1.and("FALSE"), b1 -> b1.and("NULL"))),
                        "[AND TRUE]"),
                Arguments.of(inline(b -> b.when(false,
                                b1 -> b1.and("TRUE"), b1 -> b1.and("FALSE"), b1 -> b1.and("NULL"))),
                        "[AND FALSE]"),
                Arguments.of(inline(b -> b.when(null,
                        b1 -> b1.and("TRUE"), b1 -> b1.and("FALSE"))), null),
                Arguments.of(inline(b -> b.when(true,
                        b1 -> b1.and("TRUE"), b1 -> b1.and("FALSE"))), "[AND TRUE]"),
                Arguments.of(inline(b -> b.when(false,
                        b1 -> b1.and("TRUE"), b1 -> b1.and("FALSE"))), "[AND FALSE]"),
                Arguments.of(inline(b -> b.when(true, b1 -> b1.and("TRUE"))), "[AND TRUE]"),
                Arguments.of(inline(b -> b.when(false, b1 -> b1.and("TRUE"))), null),
                Arguments.of(inline(b -> b.choose().when(true, b1 -> b1.and("TRUE")).done()),
                        "[AND TRUE]"),
                Arguments.of(inline(b -> b.choose().when(false, b1 -> b1.and("FALSE"))
                        .done()), null),
                Arguments.of(inline(b -> b.choose().when(false, b1 -> b1.and("FALSE"))
                        .onNoneMatch(b1 -> b1.and("NONE")).done()), "[AND NONE]")
        );
    }

    @ParameterizedTest
    @MethodSource
    void shouldBuildConditions(Consumer<TestConditionsBuilder> testConditionsBuilderConsumer, String str) {
        TestConditionsBuilder builder = new TestConditionsBuilder();
        testConditionsBuilderConsumer.accept(builder);

        StringBuilder stringBuilder = new StringBuilder();
        builder.buildConditions("[", stringBuilder, "]");
        assertEquals(str, stringBuilder.toString());
    }

    private static Stream<Arguments> shouldBuildConditions() {
        return Stream.of(
                Arguments.of(inline(b -> b.and("age = 18")), "[age = 18]"),
                Arguments.of(inline(b -> b.gt("height", 170).ge("age", 18)
                        .lt("height", 180).le("age", 30).eq("name", "JACK")
                ), "[height > 170 AND age >= 18 AND height < 180 AND age <= 30 AND name = 'JACK']"),
                Arguments.of(inline(b -> b
                        .when(true,
                                b1 -> b1.in("id", Arrays.asList(1, 3, 5)),
                                b1 -> b1.in("id", Arrays.asList(2, 4, 6)))
                        .choose().when(true, b1 -> b1.eq("gender", 1)).done()
                ), "[id IN (1,3,5) AND gender = 1]")
        );
    }

    @Test
    void shouldThrowWhenUseEnumTypeCustomButItNotImplementedCustomValueEnum() {
        TestConditionsBuilder builder = new TestConditionsBuilder();
        SqlChainRuntimeException ex = assertThrows(SqlChainRuntimeException.class, () ->
                builder.andEnum("col", PlainEnum.A, EnumType.CUSTOM, ConditionType.EQUAL));
        assertEquals("枚举类型 class cn.itscloudy.sqlchain.ConditionsBuilderTest$PlainEnum 未实现 " +
                "CustomValueEnum，不可使用自定义类型映射", ex.getMessage());

        ex = assertThrows(SqlChainRuntimeException.class, () ->
                builder.orEnum("col", PlainEnum.A, EnumType.CUSTOM, ConditionType.EQUAL));
        assertEquals("枚举类型 class cn.itscloudy.sqlchain.ConditionsBuilderTest$PlainEnum 未实现 " +
                "CustomValueEnum，不可使用自定义类型映射", ex.getMessage());
    }

    private static Consumer<TestConditionsBuilder> inline(Consumer<TestConditionsBuilder> consumer) {
        return consumer;
    }

    // TODO test full-contained case
    private static class TestConditionsBuilder implements ConditionsBuilder<TestConditionsBuilder> {

        private final List<Condition> conditions = new ArrayList<>();

        @Override
        public List<Condition> getConditions() {
            return conditions;
        }

        @Override
        public TestConditionsBuilder getThis() {
            return this;
        }
    }

    private enum PlainEnum {
        A,
        B
    }

    private enum ValueCustomizedEnum implements CustomValueEnum {
        A,
        B;

        @Override
        public Object customValue() {
            return name() + ordinal();
        }
    }

    private enum TestFlag implements Flag {
        A,
        B
    }

}
