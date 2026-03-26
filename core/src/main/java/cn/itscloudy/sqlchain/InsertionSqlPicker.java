package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.StringObjectPair;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;

/**
 * 插入 Sql 拼接器
 */
public class InsertionSqlPicker {

    private final String tableName;
    private final List<StringObjectPair> pairs;
    private List<String> sets;
    private boolean ignore;

    protected InsertionSqlPicker(String tableName) {
        this.tableName = tableName;
        this.pairs = new ArrayList<>();
    }

    protected InsertionSqlPicker(String tableName, List<StringObjectPair> pairs) {
        this.tableName = tableName;
        this.pairs = pairs;
    }

    public List<String> getSets() {
        if (sets == null) {
            sets = new ArrayList<>();
        }
        return sets;
    }

    /**
     * Insert Ignore
     */
    public InsertionSqlPicker ignore(boolean ignore) {
        this.ignore = ignore;
        return this;
    }

    public InsertionSqlPicker ignore() {
        this.ignore = true;
        return this;
    }

    /**
     * 添加键值对
     *
     * @param value 为空时忽略
     */
    public InsertionSqlPicker kv(String col, Object value) {
        pairs.add(new StringObjectPair(col, value));
        return this;
    }

    public InsertionSqlPicker incr(String col, int i) {
        getSets().add(col + " = " + col + " + " + i);
        return this;
    }

    public InsertionSqlPicker incr(boolean bool, String col, int i) {
        if (bool) {
            getSets().add(col + " = " + col + " + " + i);
        }
        return this;
    }

    public InsertionSqlPicker update(String segment) {
        getSets().add(segment);
        return this;
    }

    public InsertionSqlPicker update(String col, Object value) {
        getSets().add(col + " = " + value);
        return this;
    }

    public InsertionSqlPicker update(boolean bool, String col, Object value) {
        if (bool) {
            return update(col, value);
        }
        return this;
    }

    public InsertionSqlPicker update(boolean bool, String segment) {
        if (bool) {
            return update(segment);
        }
        return this;
    }

    @Override
    public String toString() {
        if (pairs == null || pairs.isEmpty()) {
            throw new SqlChainRuntimeException("插入表 " + tableName + " 数据时， pairs 为空");
        }

        StringBuilder sb = ignore ? new StringBuilder("INSERT IGNORE INTO ") : new StringBuilder("INSERT INTO ");
        sb.append(tableName);

        Util.join(CollectionUtil.list(pairs, StringObjectPair::getKey), sb, "(", ", ", ")");
        Util.join(CollectionUtil.list(pairs, p -> Field2DataMapper.object2sqlValue(p.getValue())), sb,
                " VALUES(", ", ", ")");
        Util.join(sets, sb, " ON DUPLICATE KEY UPDATE ", ", ");
        return sb.toString();
    }

    public boolean insert(Consumer<Object> idConsumer) {
        MybatisInsertionCargo cargo = new MybatisInsertionCargo(toString(), idConsumer);
        return crudMapper.insertWithIdReturned(cargo);
    }

    public boolean insert() {
        return crudMapper.insert(toString());
    }
}
