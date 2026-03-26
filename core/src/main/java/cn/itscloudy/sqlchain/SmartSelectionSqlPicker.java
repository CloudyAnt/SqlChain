package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.ListAndCount;
import cn.itscloudy.sqlchain.domain.Page;
import cn.itscloudy.sqlchain.domain.PagingParams;
import cn.itscloudy.sqlchain.setter.ChainSetter;
import cn.itscloudy.sqlchain.setter.SetPreparation;
import cn.itscloudy.sqlchain.setter.SupplyIdGettable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 选择器。从连接表中选择或从数据提供器中获取
 */
public class SmartSelectionSqlPicker<R> extends AbstractWildSelectionSqlPicker<SmartSelectionSqlPicker<R>> {

    private final Class<R> returnClass;
    private final List<ResultsConsumer<R>> resultsConsumers;
    private final List<Joiner<SmartSelectionSqlPicker<R>>> joiners;

    protected SmartSelectionSqlPicker(String table, String abbr, Class<R> returnClass) {
        super(table, abbr);
        this.returnClass = returnClass;
        this.joiners = new ArrayList<>();
        resultsConsumers = new ArrayList<>();
    }

    @Override
    public String getTableRef() {
        return tableRef;
    }

    @Override
    public List<Joiner<SmartSelectionSqlPicker<R>>> getJoiners() {
        return joiners;
    }

    @Override
    public SmartSelectionSqlPicker<R> getThis() {
        return this;
    }

    /**
     * 连表并从表中获取值，或使用数据提供器
     *
     * @param join                 是否连接，并从连接表中获取值。false 时使用数据提供器获取数据
     * @param pickerConsumer       （从表中选择时使用）Picker 操作器
     * @param setPreparationMapper （不从表中选择时使用）设置准备 映射器
     * @param supplier             （不从表中选择时使用）使用的数据提供器
     * @param idMapper             （不从表中选择时使用）id 映射器
     * @param <I>（不从表中选择时使用）数据     id 类型
     * @param <T>（不从表中选择时使用）数据类型
     * @return this
     */
    public <I, T> SmartSelectionSqlPicker<R>
    joinOrLaterSet(boolean join, Consumer<SmartSelectionSqlPicker<R>> pickerConsumer,
                   Function<R, SetPreparation<I, T>> setPreparationMapper,
                   Function<Set<I>, Collection<T>> supplier,
                   Function<T, I> idMapper) {
        if (join) {
            pickerConsumer.accept(this);
        } else {
            resultsConsumers.add(new SetPreparationAndExecutor<>(setPreparationMapper, supplier, idMapper));
        }
        return this;
    }

    /**
     * 连表并从表中获取值，或使用数据提供器
     *
     * @param join                 是否连接，并从连接表中获取值。false 时使用数据提供器获取数据
     * @param pickerConsumer       （从表中选择时使用）Picker 操作器
     * @param setPreparationMapper （不从表中选择时使用）设置准备 映射器
     * @param supplier             （不从表中选择时使用）使用的数据提供器
     * @param <I>（不从表中选择时使用）数据     id 类型
     * @param <T>（不从表中选择时使用）数据类型
     * @return this
     */
    public <I, T extends SupplyIdGettable<I>> SmartSelectionSqlPicker<R>
    joinOrLaterSet(boolean join, Consumer<SmartSelectionSqlPicker<R>> pickerConsumer,
                   Function<R, SetPreparation<I, T>> setPreparationMapper,
                   Function<Set<I>, Collection<T>> supplier) {
        if (join) {
            pickerConsumer.accept(this);
        } else {
            resultsConsumers.add(new SetPreparationAndExecutor<>(setPreparationMapper, supplier, T::getSupplyId));
        }
        return this;
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SmartSelectionSqlPicker<R>> leftJoin(String joiningTable) {
        return new Joiner<>(this, joiningTable);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SmartSelectionSqlPicker<R>> leftJoin(String joiningTable, String abbr) {
        return new Joiner<>(this, joiningTable, abbr);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SmartSelectionSqlPicker<R>> leftJoin(Class<?> clazz, String abbr) {
        return leftJoin(Util.tableNameOfClazz(clazz), abbr);
    }

    public List<R> list() {
        SelectionEntityCache.openCache();

        try {
            List<R> list = DataObjectFactory.build(selectMany(), returnClass);
            consumerResults(list);
            return list;
        } finally {
            SelectionEntityCache.closeCache();
        }
    }

    /**
     * 列表（不执行 LaterSet）
     */
    private List<R> list0() {
        SelectionEntityCache.openCache();

        try {
            return DataObjectFactory.build(selectMany(), returnClass);
        } finally {
            SelectionEntityCache.closeCache();
        }
    }

    public ListAndCount<R> listAndCount() {
        List<R> list = list0();
        consumerResults(list);
        long count = count();
        ListAndCount<R> result = new ListAndCount<>();
        result.setList(list);
        result.setTotal(count);
        return result;
    }

    /**
     * 列表并统计（不执行 LaterSet）
     */
    private ListAndCount<R> listAndCount0() {
        List<R> list = list0();
        long count = count();
        ListAndCount<R> result = new ListAndCount<>();
        result.setList(list);
        result.setTotal(count);
        return result;
    }

    public Page<R> page(PagingParams params) {
        limit(params);
        ListAndCount<R> lc = listAndCount0();
        consumerResults(lc.getList());
        return Page.of(params, lc.getList(), lc.getTotal());
    }

    private void consumerResults(List<R> result) {
        resultsConsumers.forEach(c -> c.consume(result));
    }

    @Override
    protected void afterFromTable(StringBuilder sb) {
        appendJoiners(sb);
    }

    public Optional<R> find() {
        return DataObjectFactory.build(select(), returnClass);
    }

    /**
     * 查找一个单一的值。不清空和重新选择，从结果集中选择 column
     */
    public List<R> listValuesByKey(String key) {
        List<Map<String, Object>> mapList = selectMany();

        return CollectionUtil.list(mapList, m -> D2FMapper.data2Type(m.get(key), returnClass));
    }

    private interface ResultsConsumer<R> {
        void consume(List<R> rs);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    private class SetPreparationAndExecutor<I, T> implements ResultsConsumer<R> {
        Function<R, SetPreparation<I, T>> setPreparationMapper;
        Function<Set<I>, Collection<T>> supplier;
        Function<T, I> idMapper;

        public void consume(List<R> rs) {
            List<SetPreparation<I, T>> preps = CollectionUtil.list(rs, r -> setPreparationMapper.apply(r));
            ChainSetter.supply(preps, supplier, idMapper);
        }
    }
}
