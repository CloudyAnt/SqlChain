package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.ListAndCount;
import cn.itscloudy.sqlchain.domain.Page;
import cn.itscloudy.sqlchain.domain.PagingParams;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 默认查询 SQL 拼接器
 *
 * @author chaijaiqi
 */
public class SelectionSqlPicker extends AbstractWildSelectionSqlPicker<SelectionSqlPicker> {

    private List<Joiner<SelectionSqlPicker>> joiners;

    protected SelectionSqlPicker(String table, String abbr) {
        super(table, abbr);
    }

    protected SelectionSqlPicker(String table) {
        super(table);
    }

    @Override
    public SelectionSqlPicker getThis() {
        return this;
    }

    @Override
    public String getTableRef() {
        return tableRef;
    }

    @Override
    public List<Joiner<SelectionSqlPicker>> getJoiners() {
        if (joiners == null) {
            joiners = new ArrayList<>();
        }
        return joiners;
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SelectionSqlPicker> leftJoin(String joiningTable) {
        return new Joiner<>(this, joiningTable);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SelectionSqlPicker> leftJoin(String joiningTable, String abbr) {
        return new Joiner<>(this, joiningTable, abbr);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<SelectionSqlPicker> leftJoin(Class<?> clazz, String abbr) {
        return leftJoin(Util.tableNameOfClazz(clazz), abbr);
    }

    /**
     * 查找并将结果转为一个对象
     */
    public <O> Optional<O> find(Class<O> objectClass) {
        return DataObjectFactory.build(select(), objectClass);
    }

    /**
     * 查找并将结果转为一个对象
     *
     * @throws SqlChainRuntimeException 如果其不存在
     */
    public <O> O get(Class<O> objectClass) {
        return find(objectClass).orElseThrow(() ->
                new SqlChainRuntimeException("无法获取 " + objectClass.getSimpleName() + "，因为其对应的资源不存在"));
    }

    /**
     * 查找一个单一的值。不清空和重新选择，从结果集中选择 column
     */
    public <O> Optional<O> findValueByKey(String key, Class<O> objectClass) {
        Map<String, Object> selected = select();
        if (selected == null) {
            return Optional.empty();
        }
        Object o = selected.get(key);
        return Optional.ofNullable(D2FMapper.data2Type(o, objectClass));
    }

    /**
     * 查找一个单一的值。不清空和重新选择，从结果集中选择 column
     *
     * @throws SqlChainRuntimeException 如果其不存在
     */
    public <V> V getValueByKey(String key, Class<V> vClass) {
        return findValueByKey(key, vClass).orElseThrow(() ->
                new SqlChainRuntimeException("无法取值 " + vClass.getSimpleName() + "，因为其对应的资源不存在"));
    }

    /**
     * 查找一个单一的值。不清空和重新选择，从结果集中选择 column
     */
    public <V> List<V> listValuesByKey(String key, Class<V> valueClass) {
        List<Map<String, Object>> mapList = selectMany();

        return CollectionUtil.list(mapList, m -> D2FMapper.data2Type(m.get(key), valueClass));
    }

    /**
     * 填充查找的字段到 A 中
     */
    public <A> void populate(A a) {
        DataObjectFactory.populate(select(), a);
    }

    public <O> List<O> list(Class<O> objectClass) {
        SelectionEntityCache.openCache();

        try {
            return DataObjectFactory.build(selectMany(), objectClass);
        } finally {
            SelectionEntityCache.closeCache();
        }
    }

    public <O> ListAndCount<O> listAndCount(Class<O> objectClass) {
        List<O> list = list(objectClass);
        long count = count();
        ListAndCount<O> result = new ListAndCount<>();
        result.setList(list);
        result.setTotal(count);
        return result;
    }

    public <O> Page<O> page(Class<O> objectClass, PagingParams params) {
        limit(params);
        ListAndCount<O> lc = listAndCount(objectClass);
        return Page.of(params, lc.getList(), lc.getTotal());
    }

    public HavingBuilder<SelectionSqlPicker> having() {
        return new HavingBuilder<>(this);
    }

    @Override
    protected void afterFromTable(StringBuilder sb) {
        appendJoiners(sb);
    }

}
