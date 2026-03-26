package cn.itscloudy.sqlchain;

import com.fasterxml.jackson.annotation.JsonValue;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;

import java.util.function.Predicate;

/**
 * 边界类型<p>
 * lb = left bound = 左边界<p>
 * rb = right bound = 右边界<p>
 * Cf = 拉丁文 confer 缩写 = 比较<p>
 */
@Getter
public enum BoundType {
    OPEN(false, '(', ')', ConditionType.GREATER, ConditionType.LESS, i -> i == -1, i -> i == 1),
    CLOSED(true, '[', ']', ConditionType.GREATER_EQUAL, ConditionType.LESS_EQUAL,
            i -> i <= 0, i -> i >= 0);

    private final boolean inclusive;
    private final char lbChar;
    private final char rbChar;
    private final ConditionType lbCondition;
    private final ConditionType rbCondition;
    private final Predicate<Integer> lbCfResultChecker;
    private final Predicate<Integer> rbCfResultChecker;

    /**
     * @param inclusive         是否是包含性的
     * @param lbChar            左边界字符
     * @param rbChar            右边界字符
     * @param lbCondition       左边界条件类型
     * @param rbCondition       右边界条件类型
     * @param lbCfResultChecker 左边界比较结果检查器
     * @param rbCfResultChecker 右边界比较结果检查器
     */
    BoundType(boolean inclusive, char lbChar, char rbChar,
              ConditionType lbCondition, ConditionType rbCondition,
              Predicate<Integer> lbCfResultChecker, Predicate<Integer> rbCfResultChecker) {
        this.inclusive = inclusive;
        this.lbChar = lbChar;
        this.rbChar = rbChar;
        this.lbCondition = lbCondition;
        this.rbCondition = rbCondition;
        this.lbCfResultChecker = lbCfResultChecker;
        this.rbCfResultChecker = rbCfResultChecker;
    }

    public static BoundType forBoolean(boolean inclusive) {
        return inclusive ? CLOSED : OPEN;
    }

    public static BoundType ofLeftChar(char c) {
        for (BoundType value : values()) {
            if (value.lbChar == c) {
                return value;
            }
        }
        throw new SqlChainRuntimeException("非法的区间左边界符号 " + c);
    }

    public static BoundType ofRightChar(char c) {
        for (BoundType value : values()) {
            if (value.rbChar == c) {
                return value;
            }
        }
        throw new SqlChainRuntimeException("非法的区间右边界符号 " + c);
    }

    @JsonValue
    public int getValue() {
        return ordinal();
    }
}
