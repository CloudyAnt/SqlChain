package cn.itscloudy.sqlchain.domain;

import cn.itscloudy.sqlchain.BoundType;
import cn.itscloudy.sqlchain.ConditionType;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.function.Function;

/**
 * 范围
 * TODO 将作为 API 接收参数的 Range，另使用新的类型，并将本类中各属性改为 final
 *
 * @param <T> 范围类型
 */
@Getter
@NoArgsConstructor
public class Range<T extends Comparable<? super T>> {

    private T from;

    private BoundType leftType = BoundType.CLOSED;

    private T to;

    private BoundType rightType = BoundType.OPEN;

    public Range(T from, T to) {
        this.from = from;
        this.to = to;
    }

    public Range(T from, BoundType leftType, T to, BoundType rightType) {
        this.from = from;
        this.to = to;
        this.leftType = leftType == null ? this.leftType : leftType;
        this.rightType = rightType == null ? this.rightType : rightType;
    }

    public void setLeftType(BoundType leftType) {
        if (leftType != null) {
            this.leftType = leftType;
        }
    }

    public void setRightType(BoundType rightType) {
        if (rightType != null) {
            this.rightType = rightType;
        }
    }

    public void setFrom(T from) {
        this.from = from;
    }

    public void setTo(T to) {
        this.to = to;
    }

    public T getLeft() {
        return from;
    }

    public T getRight() {
        return to;
    }

    /**
     * 是否有边界
     */
    public boolean bounded() {
        return from != null || to != null;
    }

    /**
     * 是否两边都有边界
     */
    public boolean bothBounded() {
        return from != null && to != null;
    }

    /**
     * 是否有左边界
     */
    public boolean leftBounded() {
        return from != null;
    }

    /**
     * 是否有右边界
     */
    public boolean rightBounded() {
        return to != null;
    }

    /**
     * 变形为另一种值类型的 Range
     *
     * @param mutator 变形器
     * @param <U>    另一种类型
     */
    public <U extends Comparable<? super U>> Range<U> mutate(Function<T, U> mutator) {
        Range<U> uRange = new Range<>();
        if (from != null) {
            uRange.from = mutator.apply(from);
        }
        if (to != null) {
            uRange.to = mutator.apply(to);
        }
        return uRange;
    }

    /**
     * 交换边界值
     */
    public Range<T> swapBoundValue() {
        return new Range<>(to, from);
    }

    /**
     * 检查值是否在此范围内
     *
     * @param t 需检测的值
     */
    public boolean test(T t) {
        return (from == null || leftType.getLbCfResultChecker().test(from.compareTo(t))) &&
                (to == null || rightType.getRbCfResultChecker().test(to.compareTo(t)));
    }

    @Override
    public String toString() {
        return leftType.getLbChar() + (from == null ? "" : from.toString()) + "," +
                (to == null ? "" : to.toString()) + rightType.getRbChar();
    }

    // --- static methods ---

    /**
     * 将一个 Range 转变为在 SQL 中使用的语句
     */
    public static String toSqlSegment(Range<?> range, String col) {
        if (!Range.bounded(range)) {
            throw new SqlChainRuntimeException("Range 没有边界！");
        }

        Object from = range.getFrom();
        Object to = range.getTo();

        ConditionType leftCondition = range.leftType.getLbCondition();
        ConditionType rightCondition = range.rightType.getRbCondition();

        if (range.bothBounded()) {
            return leftCondition.genWhereClause(col, from) + " AND " + rightCondition.genWhereClause(col, to);
        } else {
            if (range.getFrom() != null) {
                return leftCondition.genWhereClause(col, from);
            } else {
                return rightCondition.genWhereClause(col, to);
            }
        }
    }

    /**
     * 根据区间表达式和转换器，生成对应的 Range
     *
     * @param string 区间表达式。如 "(1,2]"
     * @param caster 转换器，转换边界值字符串为指定类型
     * @param <T>    边界值的类型
     */
    public static <T extends Comparable<? super T>> Range<T> ofInterval(String string, Function<String, T> caster) {
        if (string == null || caster == null) {
            throw new SqlChainRuntimeException("无法解析，因为" + (string == null ? "区间表达式为 null" : "转换器为 null"));
        }

        try {
            String[] parts = string.split(",");
            if (parts.length != 2 || parts[0].length() == 0 || parts[1].length() == 0) {
                throw new SqlChainRuntimeException("无效的区间表达式 " + string);
            }

            BoundType lb = BoundType.ofLeftChar(parts[0].charAt(0));
            BoundType rb = BoundType.ofRightChar(parts[1].charAt(parts[1].length() - 1));
            String lbValueStr = parts[0].substring(1);
            T left = lbValueStr.length() == 0 ? null : caster.apply(lbValueStr);
            String rbValueStr = parts[1].substring(0, parts[1].length() - 1);
            T right = rbValueStr.length() == 0 ? null : caster.apply(rbValueStr);
            return new Range<>(left, lb, right, rb);
        } catch (Exception e) {
            throw new SqlChainRuntimeException("无法解析的区间表达式 " + string, e);
        }
    }

    /**
     * 判断 Range 是否有边界
     */
    public static boolean bounded(Range<?> range) {
        return range != null && range.bounded();
    }

    /**
     * 上至
     *
     * @param t    边界值
     * @param type 边界类型
     */
    public static <T extends Comparable<? super T>> Range<T> upTo(T t, BoundType type) {
        return new Range<>(null, null, t, type);
    }

    /**
     * 下至
     *
     * @param t    边界值
     * @param type 边界类型
     */
    public static <T extends Comparable<? super T>> Range<T> downTo(T t, BoundType type) {
        return new Range<>(t, type, null, null);
    }

    /**
     * 单一值
     *
     * @param t 值
     */
    public static <T extends Comparable<? super T>> Range<T> singleton(T t) {
        return new Range<>(t, BoundType.CLOSED, t, BoundType.CLOSED);
    }

}
