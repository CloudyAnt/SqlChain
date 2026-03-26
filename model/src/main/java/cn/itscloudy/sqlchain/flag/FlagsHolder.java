package cn.itscloudy.sqlchain.flag;

/**
 * FlagsHolder 一般是有 bitmap 属性的实体，例如有 signs 字段的用户实体
 */
public interface FlagsHolder<F extends Flag> {

    /**
     * 当前的 flags
     */
    int currentFlags();

    /**
     * 赋予新的 flags
     */
    void assignFlags(int newFlags);

    /**
     * 添加 flag
     */
    default FlagsHolder<F> addFlag(F f) {
        int newFlags = f.addTo(currentFlags());
        assignFlags(newFlags);
        return this;
    }

    /**
     * 移除 flag
     */
    default FlagsHolder<F> removeFlag(F f) {
        int newFlags = f.removeFrom(currentFlags());
        assignFlags(newFlags);
        return this;
    }

    default boolean hasFlag(F f) {
        return f.match(currentFlags());
    }
}
