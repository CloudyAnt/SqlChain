package cn.itscloudy.sqlchain.domain;

/**
 * 值生成器
 *
 * @param <V> 目标类型
 */
public interface ValueGenerator<V> {

    V generate();

}
