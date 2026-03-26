package cn.itscloudy.sqlchain;

import com.google.common.annotations.Beta;
import cn.itscloudy.sqlchain.domain.CustomValueEnum;
import cn.itscloudy.sqlchain.domain.Range;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import cn.itscloudy.sqlchain.flag.Flag;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * <h1>条件构造器</h1>
 * <pre>
 * | 缩写    | 含义    |
 * |--------|--------|
 * | eq     | =      |
 * | ne     | !=     |
 * | ge     | >=     |
 * | gt     | >      |
 * | le     | <=     |
 * | lt     | <      |
 * </pre>
 *
 * @param <C> 当前条件构造器
 */
public interface ConditionsBuilder<C extends ConditionsBuilder<? super C>> {

    List<Condition> getConditions();

    C getThis();

    /**
     * 添加 and 查询条件 <p>
     * 自行保证子句正确性。可为空
     */
    default C and(@Nullable String where) {
        if (where == null) {
            return getThis();
        }
        getConditions().add(Condition.and(where));
        return getThis();
    }

    /**
     * 添加 and 查询条件 <p>
     * 自行保证子句正确性。可为空
     */
    default C and(boolean add, Supplier<String> whereSupplier) {
        if (!add) {
            return getThis();
        }
        return and(whereSupplier.get());
    }

    default C and(String col, @Nullable Object value, ConditionType type) {
        return and(type.genWhereClause(col, value));
    }

    /**
     * 添加 or 查询条件 <p>
     * 自行保证子句正确性。可为空
     */
    default C or(@Nullable String where) {
        if (where == null) {
            return getThis();
        }
        getConditions().add(Condition.or(where));
        return getThis();
    }

    /**
     * 添加 or 查询条件 <p>
     * 自行保证子句正确性。可为空
     */
    default C or(boolean add, Supplier<String> whereSupplier) {
        if (!add) {
            return getThis();
        }
        return or(whereSupplier.get());
    }


    default C or(String col, @Nullable Object value, ConditionType type) {
        return or(type.genWhereClause(col, value));
    }

    /**
     * 开启一个 AndBuilder。调用 done() 之后添加一个带括号的 AND 类型的条件。例：<p>
     * <code>...eq("age", 18)<b>.and().eq("name", "JACK").orEq("name", "ROSE").done()</b></code><p>
     * 生成语句为：<p>
     * ...age = 18 <b>AND (name = 'JACK' OR name = 'ROSE')</b>
     * <p>
     * 需要更清晰的代码结构请使用 {@link #and(Consumer)}
     */
    default AndBuilder<C> and() {
        return new AndBuilder<>(getThis());
    }

    /**
     * 开启一个 OrBuilder。调用 done() 之后添加一个带括号的 OR 类型的条件。例：<p>
     * <code>...eq("name", "ROSE")<b>.or().eq("name", "JACK").eq("age", "18").done()</b></code><p>
     * 生成语句为：<p>
     * ...name = 'ROSE' <b>OR (name = 'JACK' AND age = 18)</b>
     * <p>
     * 需要更清晰的代码结构请使用 {@link #or(Consumer)}
     */
    default OrBuilder<C> or() {
        return new OrBuilder<>(getThis());
    }

    /**
     * 使用消费器构建被括号包围的 AND 条件
     */
    default C and(Consumer<TempBuilder<C>> builderConsumer) {
        TempBuilder<C> builder = new TempBuilder<>();
        builderConsumer.accept(builder);
        if (builder.conditionsNotEmpty()) {
            StringBuilder sb = new StringBuilder();
            builder.buildConditions("(", sb, ")");
            getConditions().add(Condition.and(sb.toString()));
        }
        return getThis();
    }

    /**
     * 使用消费器构建被括号包围的 OR 条件
     */
    default C or(Consumer<TempBuilder<C>> builderConsumer) {
        TempBuilder<C> builder = new TempBuilder<>();
        builderConsumer.accept(builder);
        if (builder.conditionsNotEmpty()) {
            StringBuilder sb = new StringBuilder();
            builder.buildConditions("(", sb, ")");
            getConditions().add(Condition.or(sb.toString()));
        }
        return getThis();
    }

    default C andEnum(String col, @Nullable Enum<?> value, EnumType enumType, ConditionType conditionType) {
        if (value == null) {
            return getThis();
        }
        switch (enumType) {
            case STRING:
                return and(col, value.name(), conditionType);
            case ORDINAL:
                return and(col, value.ordinal(), conditionType);
            case CUSTOM:
                if (CustomValueEnum.class.isAssignableFrom(value.getClass())) {
                    return and(col, ((CustomValueEnum) value).customValue(), conditionType);
                } else {
                    throw new SqlChainRuntimeException("枚举类型 " + value.getClass() +
                            " 未实现 CustomValueEnum，不可使用自定义类型映射");
                }
        }
        return getThis();
    }

    default C andEnum(String col, @Nullable Enum<?> value, ConditionType conditionType) {
        if (value == null) {
            return getThis();
        }
        return CustomValueEnum.class.isAssignableFrom(value.getClass()) ?
                and(col, ((CustomValueEnum) value).customValue(), conditionType) :
                and(col, value.ordinal(), conditionType);
    }

    default C orEnum(String col, @Nullable Enum<?> value, EnumType enumType, ConditionType conditionType) {
        if (value == null) {
            return getThis();
        }
        switch (enumType) {
            case STRING:
                return or(col, value.name(), conditionType);
            case ORDINAL:
                return or(col, value.ordinal(), conditionType);
            case CUSTOM:
                if (CustomValueEnum.class.isAssignableFrom(value.getClass())) {
                    return or(col, ((CustomValueEnum) value).customValue(), conditionType);
                } else {
                    throw new SqlChainRuntimeException("枚举类型 " + value.getClass() +
                            " 未实现 CustomValueEnum，不可使用自定义类型映射");
                }
        }
        return getThis();
    }

    default C orEnum(String col, @Nullable Enum<?> value, ConditionType conditionType) {
        if (value == null) {
            return getThis();
        }
        return CustomValueEnum.class.isAssignableFrom(value.getClass()) ?
                or(col, ((CustomValueEnum) value).customValue(), conditionType) :
                or(col, value.ordinal(), conditionType);
    }

    default C isNull(String col) {
        return and(col, null, ConditionType.IS_NULL);
    }

    default C orIsNull(String col) {
        return or(col, null, ConditionType.IS_NULL);
    }

    default C isNotNull(String col) {
        return and(col, null, ConditionType.IS_NOT_NULL);
    }

    default C orIsNotNull(String col) {
        return or(col, null, ConditionType.IS_NOT_NULL);
    }

    /**
     * 包含。等效于 LIKE %value%
     */
    default C contain(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.CONTAIN);
    }

    /**
     * 包含。等效于 LIKE %value%
     */
    default C orContain(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.CONTAIN);
    }

    /**
     * 不包含。等效于 NOT LIKE %value%
     */
    default C notContain(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.NOT_CONTAIN);
    }

    /**
     * 不包含。等效于 NOT LIKE %value%
     */
    default C orNotContain(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.NOT_CONTAIN);
    }

    default C like(String col, @Nullable Object pattern) {
        return pattern == null ? getThis() : and(col, pattern, ConditionType.LIKE);
    }

    default C orLike(String col, @Nullable Object pattern) {
        return pattern == null ? getThis() : or(col, pattern, ConditionType.LIKE);
    }

    default C notLike(String col, @Nullable Object pattern) {
        return pattern == null ? getThis() : and(col, pattern, ConditionType.NOT_LIKE);
    }

    default C orNotLike(String col, @Nullable Object pattern) {
        return pattern == null ? getThis() : or(col, pattern, ConditionType.NOT_LIKE);
    }

    default C eq(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.EQUAL);
    }

    default C orEq(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.EQUAL);
    }

    default C eq(String col, @Nullable Enum<?> value) {
        if (value == null) {
            return getThis();
        }
        return CustomValueEnum.class.isAssignableFrom(value.getClass()) ?
                and(col, ((CustomValueEnum) value).customValue(), ConditionType.EQUAL) :
                and(col, value.ordinal(), ConditionType.EQUAL);
    }

    default C orEq(String col, @Nullable Enum<?> value) {
        if (value == null) {
            return getThis();
        }
        return CustomValueEnum.class.isAssignableFrom(value.getClass()) ?
                or(col, ((CustomValueEnum) value).customValue(), ConditionType.EQUAL) :
                or(col, value.ordinal(), ConditionType.EQUAL);
    }

    default C eq(String col, @Nullable Enum<?> value, EnumType type) {
        return andEnum(col, value, type, ConditionType.EQUAL);
    }

    default C orEq(String col, @Nullable Enum<?> value, EnumType type) {
        return orEnum(col, value, type, ConditionType.EQUAL);
    }

    default C ne(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.NOT_EQUAL);
    }

    default C orNe(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.NOT_EQUAL);
    }

    default C ne(String col, @Nullable Enum<?> value) {
        return andEnum(col, value, ConditionType.NOT_EQUAL);
    }

    default C orNe(String col, @Nullable Enum<?> value) {
        return orEnum(col, value, ConditionType.NOT_EQUAL);
    }

    default C ne(String col, @Nullable Enum<?> value, EnumType type) {
        return andEnum(col, value, type, ConditionType.NOT_EQUAL);
    }

    default C orNe(String col, @Nullable Enum<?> value, EnumType type) {
        return orEnum(col, value, type, ConditionType.NOT_EQUAL);
    }

    default C ge(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.GREATER_EQUAL);
    }

    default C orGe(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.GREATER_EQUAL);
    }

    default C gt(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.GREATER);
    }

    default C orGt(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.GREATER);
    }

    default C le(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.LESS_EQUAL);
    }

    default C orLe(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.LESS_EQUAL);
    }

    default C lt(String col, @Nullable Object value) {
        return value == null ? getThis() : and(col, value, ConditionType.LESS);
    }

    default C orLt(String col, @Nullable Object value) {
        return value == null ? getThis() : or(col, value, ConditionType.LESS);
    }

    default C in(String col, @Nullable Collection<?> objects) {
        return objects == null ? getThis() : and(col, objects, ConditionType.IN);
    }

    @Beta
    default <O> C biIn(String col1, String col2, @Nullable Collection<O> objects, Function<O, ?> value1Fun,
                       Function<O, ?> value2Fun) {
        if (objects == null) {
            return getThis();
        }
        if (objects.isEmpty()) {
            return and("1 = 0");
        }

        String colsCombine = "(" + col1 + "," + col2 + ")";
        List<String> valuesCombines = new ArrayList<>();
        for (O o : objects) {
            String valuesCombine = "(" + Field2DataMapper.object2sqlValue(value1Fun.apply(o)) + "," +
                    Field2DataMapper.object2sqlValue(value2Fun.apply(o)) + ")";
            valuesCombines.add(valuesCombine);
        }

        StringBuilder sb = new StringBuilder(colsCombine);
        sb.append(" IN ");
        Util.join(valuesCombines, sb, "(", ",", ")");
        return and(sb.toString());
    }

    default C orIn(String col, @Nullable Collection<?> objects) {
        return objects == null ? getThis() : or(col, objects, ConditionType.IN);
    }

    default <E extends Enum<E>> C in(String col, @Nullable Collection<E> objects, EnumType type) {
        if (objects == null) {
            return getThis();
        }
        switch (type) {
            case STRING:
                return and(col, CollectionUtil.list(objects, Enum::name), ConditionType.IN);
            case ORDINAL:
                return and(col, CollectionUtil.list(objects, Enum::ordinal), ConditionType.IN);
            case CUSTOM:
                return and(col, CollectionUtil.list(objects,
                        o -> ((CustomValueEnum) o).customValue()), ConditionType.IN);
        }
        return getThis();
    }

    default <E extends Enum<E>> C orIn(String col, @Nullable Collection<E> objects, EnumType type) {
        if (objects == null) {
            return getThis();
        }
        switch (type) {
            case STRING:
                return or(col, CollectionUtil.list(objects, Enum::name), ConditionType.IN);
            case ORDINAL:
                return or(col, CollectionUtil.list(objects, Enum::ordinal), ConditionType.IN);
            case CUSTOM:
                return or(col, CollectionUtil.list(objects,
                        o -> ((CustomValueEnum) o).customValue()), ConditionType.IN);
        }
        return getThis();
    }

    default C notIn(String col, @Nullable Collection<?> objects) {
        return objects == null ? getThis() : and(col, objects, ConditionType.NOT_IN);
    }

    default C orNotIn(String col, @Nullable Collection<?> objects) {
        return objects == null ? getThis() : or(col, objects, ConditionType.NOT_IN);
    }

    default <E extends Enum<E>> C notIn(String col, @Nullable Collection<Enum<E>> objects, EnumType type) {
        if (objects == null) {
            return getThis();
        }
        switch (type) {
            case STRING:
                return and(col, CollectionUtil.list(objects, Enum::name), ConditionType.NOT_IN);
            case ORDINAL:
                return and(col, CollectionUtil.list(objects, Enum::ordinal), ConditionType.NOT_IN);
            case CUSTOM:
                return and(col, CollectionUtil.list(objects, o -> ((CustomValueEnum) o).customValue()),
                        ConditionType.NOT_IN);
        }
        return getThis();
    }

    default <E extends Enum<E>> C orNotIn(String col, @Nullable Collection<Enum<E>> objects, EnumType type) {
        if (objects == null) {
            return getThis();
        }
        switch (type) {
            case STRING:
                return or(col, CollectionUtil.list(objects, Enum::name), ConditionType.NOT_IN);
            case ORDINAL:
                return or(col, CollectionUtil.list(objects, Enum::ordinal), ConditionType.NOT_IN);
            case CUSTOM:
                return or(col, CollectionUtil.list(objects, o -> ((CustomValueEnum) o).customValue()),
                        ConditionType.NOT_IN);
        }
        return getThis();
    }

    /**
     * 按位完全匹配。 等效于 col & value = value
     */
    default C bitMatch(String col, int sign) {
        return and(col, sign, ConditionType.BITWISE_MATCH);
    }

    /**
     * 按位完全匹配。 等效于 col & value = value
     */
    default C orBitMatch(String col, int sign) {
        return or(col, sign, ConditionType.BITWISE_MATCH);
    }

    /**
     * 按位部分匹配。 等效于 col & value > 0
     */
    default C bitPartialMatch(String col, int sign) {
        return and(col, sign, ConditionType.BITWISE_PARTIAL_MATCH);
    }

    /**
     * 按位部分匹配。 等效于 col & value > 0
     */
    default C orBitPartialMatch(String col, int sign) {
        return or(col, sign, ConditionType.BITWISE_PARTIAL_MATCH);
    }

    /**
     * 按位完全不匹配。等效于 ~col | value = ~col
     */
    default C bitNotMatch(String col, int sign) {
        return and(col, sign, ConditionType.BITWISE_NOT_MATCH);
    }

    /**
     * 按位完全不匹配。等效于 ~col | value = ~col
     */
    default C orBitNotMatch(String col, int sign) {
        return or(col, sign, ConditionType.BITWISE_NOT_MATCH);
    }

    /**
     * 按位完全匹配。 等效于 col & value = value
     */
    default C bitMatch(String col, Flag... flags) {
        return bitMatch(col, Flag.collect(flags));
    }

    /**
     * 按位完全匹配。 等效于 col & value = value
     */
    default C orBitMatch(String col, Flag... flags) {
        return orBitMatch(col, Flag.collect(flags));
    }

    /**
     * 按位部分匹配。 等效于 col & value > 0
     */
    default C bitPartialMatch(String col, Flag... flags) {
        return bitPartialMatch(col, Flag.collect(flags));
    }

    /**
     * 按位部分匹配。 等效于 col & value > 0
     */
    default C orBitPartialMatch(String col, Flag... flags) {
        return orBitPartialMatch(col, Flag.collect(flags));
    }

    /**
     * 按位完全不匹配。等效于 ~col | value = ~col
     */
    default C bitNotMatch(String col, Flag... flags) {
        return bitNotMatch(col, Flag.collect(flags));
    }

    /**
     * 按位完全不匹配。等效于 ~col | value = ~col
     */
    default C orBitNotMatch(String col, Flag... flags) {
        return orBitNotMatch(col, Flag.collect(flags));
    }

    /**
     * 在范围内。使用左闭右开的区间
     */
    default C range(String col, @Nullable Range<?> range) {
        if (Range.bounded(range)) {
            String where = Range.toSqlSegment(range, col);
            getConditions().add(Condition.and(where));
        }
        return getThis();
    }

    /**
     * 在范围内。使用左闭右开的区间
     */
    default C orRange(String col, @Nullable Range<?> range) {
        if (Range.bounded(range)) {
            String where = Range.toSqlSegment(range, col);
            getConditions().add(Condition.or(where));
        }
        return getThis();
    }

    default C when(Boolean condition, Consumer<C> onTrue, Consumer<C> onFalse, Consumer<C> onNull) {
        if (condition == null) {
            onNull.accept(getThis());
        } else if (condition) {
            onTrue.accept(getThis());
        } else {
            onFalse.accept(getThis());
        }
        return getThis();
    }

    default C when(boolean condition, Consumer<C> onTrue, Consumer<C> onFalse) {
        if (condition) {
            onTrue.accept(getThis());
        } else {
            onFalse.accept(getThis());
        }
        return getThis();
    }

    default C when(Boolean condition, Consumer<C> onTrue, Consumer<C> onFalse) {
        if (condition == null) {
            return getThis();
        }
        return when(Boolean.TRUE.equals(condition), onTrue, onFalse);
    }

    default C when(boolean condition, Consumer<C> onTrue) {
        if (condition) {
            onTrue.accept(getThis());
        }
        return getThis();
    }

    default Chooser<C> choose() {
        return new Chooser<>(getThis());
    }

    default void buildConditions(String initiator, StringBuilder sb, String end) {
        List<Condition> wheres = getConditions();
        if (wheres == null || wheres.isEmpty()) {
            return;
        }
        sb.append(initiator);
        boolean firstSet = false;
        for (Condition where : wheres) {
            if (firstSet) {
                if (where.isAnd()) {
                    sb.append(" AND ");
                } else {
                    sb.append(" OR ");
                }
                sb.append(where.getSegment());
            } else {
                sb.append(where.getSegment());
                firstSet = true;
            }
        }
        sb.append(end);
    }

    class TempBuilder<H extends ConditionsBuilder<? super H>> implements ConditionsBuilder<TempBuilder<H>> {

        protected final List<Condition> wheres;

        public TempBuilder() {
            this.wheres = new ArrayList<>();
        }

        @Override
        public TempBuilder<H> getThis() {
            return this;
        }

        @Override
        public List<Condition> getConditions() {
            return wheres;
        }

        public boolean conditionsNotEmpty() {
            return !wheres.isEmpty();
        }
    }

    abstract class AbstractConditionsBuilder<H extends ConditionsBuilder<? super H>>
            implements ConditionsBuilder<AbstractConditionsBuilder<H>> {

        protected final H holder;
        protected final List<Condition> wheres;

        protected AbstractConditionsBuilder(H holder) {
            this.holder = holder;
            this.wheres = new ArrayList<>();
        }

        @Override
        public List<Condition> getConditions() {
            return wheres;
        }

        public abstract H done();
    }

    class OrBuilder<H extends ConditionsBuilder<? super H>> extends AbstractConditionsBuilder<H> {

        protected OrBuilder(H holder) {
            super(holder);
        }

        @Override
        public AbstractConditionsBuilder<H> getThis() {
            return this;
        }

        @Override
        public H done() {
            if (wheres.isEmpty()) {
                return holder;
            }
            StringBuilder sb = new StringBuilder();
            buildConditions("(", sb, ")");
            holder.getConditions().add(Condition.or(sb.toString()));
            return holder;
        }
    }

    class AndBuilder<H extends ConditionsBuilder<? super H>> extends AbstractConditionsBuilder<H> {

        protected AndBuilder(H holder) {
            super(holder);
        }

        @Override
        public AbstractConditionsBuilder<H> getThis() {
            return this;
        }

        @Override
        public H done() {
            if (wheres.isEmpty()) {
                return holder;
            }
            StringBuilder sb = new StringBuilder();
            buildConditions("(", sb, ")");
            holder.getConditions().add(Condition.and(sb.toString()));
            return holder;
        }
    }

    class Chooser<H extends ConditionsBuilder<? super H>> {

        private final H holder;
        private boolean found;
        private Consumer<H> onNoneMatch;

        protected Chooser(H holder) {
            this.holder = holder;
        }

        public Chooser<H> when(boolean condition, Consumer<H> holderConsumer) {
            if (!found && condition) {
                holderConsumer.accept(holder);
                found = true;
            }
            return this;
        }

        public Chooser<H> onNoneMatch(Consumer<H> onNoneMatch) {
            this.onNoneMatch = onNoneMatch;
            return this;
        }

        public H done() {
            if (!found && onNoneMatch != null) {
                onNoneMatch.accept(holder);
            }
            return holder;
        }
    }

    /**
     * 逻辑条件 <p>
     * 在 Where、Having、Case 等函数中使用的
     */
    class Condition {

        private final boolean and;
        private final String segment;

        private Condition(boolean and, String segment) {
            this.and = and;
            this.segment = segment;
        }

        /**
         * &&
         */
        private static Condition and(String segment) {
            return new Condition(true, segment);
        }

        /**
         * ||
         */
        private static Condition or(String segment) {
            return new Condition(false, segment);
        }

        private boolean isAnd() {
            return and;
        }

        private boolean isOr() {
            return !and;
        }

        private String getSegment() {
            return segment;
        }

        @Override
        public String toString() {
            return "[" + (and ? "AND " : "OR ") + segment + "]";
        }
    }
}
