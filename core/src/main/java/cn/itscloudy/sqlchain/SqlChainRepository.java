package cn.itscloudy.sqlchain;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 通用资源库
 *
 * @param <A> 聚合类型
 * @param <I> ID 类型
 */
public interface SqlChainRepository<A, I> {

    /**
     * 根据 id 查找实体
     *
     * @param id 实体 id
     * @return Optional 实体
     */
    Optional<A> findById(I id);

    /**
     * 根据多个 id 查找实体
     *
     * @param ids 实例集合
     * @return 实体列表
     */
    List<A> findByIds(Collection<I> ids);

    /**
     * 获取所有实体
     *
     * @return 所有实体
     */
    List<A> findAll();

    /**
     * 使用拼接的方式，构建查询
     *
     * @return 拼接器
     */
    SqlChainRepositoryProxyImpl<A, I>.SelectionsPicker pick();

    /**
     * 使用拼接的方式，构建查询
     *
     * @param abbr 缩写，在连表操作中使用
     * @return 拼接器
     */
    SqlChainRepositoryProxyImpl<A, I>.SelectionsPicker pick(String abbr);

    /**
     * 保存或更新 <p>
     * 如果 id 字段不为空则更新，否则保存
     *
     * @param a 需要保存或更新的实体
     * @return 保存后更新后的实体
     * @apiNote 只适用于 id 自动生成的实体
     */
    A save(A a);

    /**
     * 保存或更新，忽略主、唯一键的重复 <p>
     * 如果 id 字段不为空则更新，否则保存
     *
     * @param a 需要保存或更新的实体
     * @return 保存后更新后的实体，若主、唯一键重复则返回 null
     * @apiNote 只适用于 id 自动生成的实体
     */
    A saveIgnore(A a);

    /**
     * 保存 <p>
     * TODO 优化 save 方法逻辑，并最终移除此方法
     *
     * @param a 保存的实体
     * @return 保存后的实体
     */
    A persist(A a);

    /**
     * 保存，不设置当前时间
     *
     * @param a 保存的实体
     * @return 保存后的实体
     */
    A persistNotSetCurTime(A a);

    /**
     * 保存 <p>
     * TODO 优化 saveIgnore 方法逻辑，并最终移除此方法
     *
     * @param a 保存的实体
     * @return 保存后的实体
     */
    A persistIgnore(A a);

    /**
     * 保存 <p>
     * TODO 优化 save 方法逻辑，并最终移除此方法
     *
     * @param a 更新的实体
     * @return 更新后的实体
     */
    A update(A a);

    /**
     * 更新 <p>
     * TODO 优化 saveIgnore 方法逻辑，并最终移除此方法
     *
     * @param a 更新的实体
     * @return 更新后的实体
     */
    A updateIgnore(A a);

    /**
     * 统计所有
     *
     * @return 统计数量
     */
    long countAll();

    /**
     * 删除实体
     *
     * @param a 需要删除的实体
     * @return 删除结果
     */
    boolean delete(A a);
}
