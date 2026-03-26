package cn.itscloudy.sqlchain.setter;

import cn.itscloudy.sqlchain.CollectionUtil;

import java.util.*;
import java.util.function.Function;

public class ChainSetter {
    private ChainSetter() {
    }

    /**
     * 设置信息 <p>
     * 不使用缓存，全部数据直接从 supplier 获取
     *
     * @param preps    准备
     * @param supplier 数据提供器
     * @param <I>      id 类型
     * @param <A>      目标类型
     */
    public static <I, A extends SupplyIdGettable<I>> void supply(Collection<SetPreparation<I, A>> preps,
                                                                 Function<Set<I>, Collection<A>> supplier) {
        supply(preps, supplier, a -> a, A::getSupplyId);
    }

    /**
     * 设置信息 <p>
     * 不使用缓存，全部数据直接从 supplier 获取
     *
     * @param preps    准备
     * @param supplier 数据提供器
     * @param idMapper id 映射器
     * @param <I>      id 类型
     * @param <A>      目标类型
     */
    public static <I, A> void supply(Collection<SetPreparation<I, A>> preps,
                                     Function<Set<I>, Collection<A>> supplier,
                                     Function<A, I> idMapper) {
        supply(preps, supplier, a -> a, idMapper);
    }

    /**
     * 设置信息 <p>
     * 不使用缓存，全部数据直接从 supplier 获取
     *
     * @param preps    准备
     * @param supplier 数据提供器
     * @param idMapper id 映射器
     * @param aMapper  a 映射器
     * @param <I>      id 类型
     * @param <A>      目标类型
     * @param <H>>     A 容器
     */
    public static <I, A, H> void supply(Collection<SetPreparation<I, A>> preps,
                                        Function<Set<I>, Collection<H>> supplier,
                                        Function<H, A> aMapper,
                                        Function<H, I> idMapper) {
        // 收集所有 preps
        List<SetPreparation<I, A>> allPreps = new ArrayList<>();
        for (SetPreparation<I, A> prep : preps) {
            prep = prep.first();
            do {
                allPreps.add(prep);
                prep = prep.next();
            } while (prep != null);
        }

        // 取值
        Set<I> ids = CollectionUtil.set(allPreps, SetPreparation::getId);
        Collection<H> holders = supplier.apply(ids);

        // 设置值
        Map<I, H> holderMap = CollectionUtil.map(holders, idMapper);
        for (SetPreparation<I, A> prep : allPreps) {
            H holder = holderMap.get(prep.getId());
            if (holder == null) {
                prep.notFound();
            } else {
                prep.accept(aMapper.apply(holder));
            }
        }
    }
}
