package cn.itscloudy.sqlchain;

import java.util.ArrayList;
import java.util.List;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;

/**
 * 删除 Sql 拼接器
 */
public class DeletionSqlPicker extends Picker implements ConditionsBuilder<DeletionSqlPicker>,
        JoinsBuilder<DeletionSqlPicker> {

    private List<Condition> wheres;
    private List<Joiner<DeletionSqlPicker>> joiners;

    protected DeletionSqlPicker(String tableName) {
        super(tableName);
    }

    protected DeletionSqlPicker(String tableName, String abbr) {
        super(tableName, abbr);
    }

    @Override
    public DeletionSqlPicker getThis() {
        return this;
    }

    @Override
    public String getTableRef() {
        return tableRef;
    }

    @Override
    public List<Joiner<DeletionSqlPicker>> getJoiners() {
        if (joiners == null) {
            joiners = new ArrayList<>();
        }
        return joiners;
    }

    public List<Condition> getConditions() {
        if (wheres == null) {
            wheres = new ArrayList<>();
        }
        return wheres;
    }

    /**
     * 左连表
     */
    public Joiner<DeletionSqlPicker> leftJoin(String joiningTable) {
        return new Joiner<>(this, joiningTable);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<DeletionSqlPicker> leftJoin(String joiningTable, String abbr) {
        return new Joiner<>(this, joiningTable, abbr);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<DeletionSqlPicker> leftJoin(Class<?> clazz, String abbr) {
        return leftJoin(Util.tableNameOfClazz(clazz), abbr);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("DELETE FROM ");
        sb.append(table);
        if (abbr != null) {
            sb.append(" ").append(abbr);
        }

        appendJoiners(sb);
        buildConditions(" WHERE ", sb, " ");

        return sb.toString();
    }

    public boolean delete() {
        return crudMapper.delete(toString());
    }
}
