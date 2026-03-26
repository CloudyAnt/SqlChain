package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.StringObjectPair;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import cn.itscloudy.sqlchain.flag.Flag;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;

/**
 * 更新 Sql 拼接器
 */
public class UpdateSqlPicker extends Picker implements ConditionsBuilder<UpdateSqlPicker>,
        JoinsBuilder<UpdateSqlPicker> {

    private final List<String> sets;
    private List<Condition> wheres;
    private List<Joiner<UpdateSqlPicker>> joiners;
    private boolean ignore;

    protected UpdateSqlPicker(String tableName) {
        super(tableName);
        this.sets = new ArrayList<>();
    }

    protected UpdateSqlPicker(String tableName, String abbr) {
        super(tableName, abbr);
        this.sets = new ArrayList<>();
    }

    @Override
    public UpdateSqlPicker getThis() {
        return this;
    }

    @Override
    public String getTableRef() {
        return tableRef;
    }

    @Override
    public List<Joiner<UpdateSqlPicker>> getJoiners() {
        if (joiners == null) {
            joiners = new ArrayList<>();
        }
        return joiners;
    }

    /**
     * Update Ignore
     */
    public UpdateSqlPicker ignore(boolean ignore) {
        this.ignore = ignore;
        return this;
    }

    /**
     * 添加 设置 子句
     *
     * @param value 为空时忽略
     */
    public UpdateSqlPicker set(String col, @Nullable Object value) {
        sets.add(col + " = " + Field2DataMapper.object2sqlValue(value));
        return this;
    }

    /**
     * 添加 设置 子句
     *
     * @param value 为空时忽略
     */
    public UpdateSqlPicker set(String col, @Nullable Enum<?> value, EnumType enumType) {
        if (enumType == null) {
            throw new SqlChainRuntimeException("enumType 不可为 null");
        }

        sets.add(col + " = " + enumType.map(value));
        return this;
    }

    /**
     * 添加 设置 子句
     */
    public UpdateSqlPicker set(StringObjectPair pair) {
        return set(pair.getKey(), pair.getValue());
    }

    /**
     * 添加 设置 子句
     *
     * @param segment 为空时忽略
     */
    public UpdateSqlPicker set(@Nullable String segment) {
        if (segment == null) {
            return this;
        }

        sets.add(segment);
        return this;
    }

    /**
     * 添加 设置 子句
     *
     * @param flag 为空时忽略
     */
    public UpdateSqlPicker addFlag(String col, Flag flag) {
        sets.add(col + " = " + col + " | " + flag.flagValue());
        return this;
    }

    /**
     * 添加 设置 子句
     *
     * @param flag 为空时忽略
     */
    public UpdateSqlPicker removeFlag(String col, Flag flag) {
        sets.add(col + " = " + col + " & ~" + flag.flagValue());
        return this;
    }

    /**
     * 增加列的值
     *
     * @param increment 为空时忽略
     */
    public UpdateSqlPicker incr(String col, @Nullable Number increment) {
        if (increment == null) {
            return this;
        }

        sets.add(col + " = " + col + " + " + increment);
        return this;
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
    public Joiner<UpdateSqlPicker> leftJoin(String joiningTable) {
        return new Joiner<>(this, joiningTable);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<UpdateSqlPicker> leftJoin(String joiningTable, String abbr) {
        return new Joiner<>(this, joiningTable, abbr);
    }

    /**
     * 左连接 <p>
     *
     * @return 连接器。调用 {@link Joiner#done()} 结束
     */
    public Joiner<UpdateSqlPicker> leftJoin(Class<?> clazz, String abbr) {
        return leftJoin(Util.tableNameOfClazz(clazz), abbr);
    }

    @Override
    public String toString() {
        if (sets.isEmpty()) {
            return "SELECT 0";
        }

        StringBuilder sb = ignore ? new StringBuilder("UPDATE IGNORE ") : new StringBuilder("UPDATE ");
        sb.append(table);
        if (abbr != null) {
            sb.append(" ").append(abbr);
        }

        appendJoiners(sb);

        Util.join(sets, sb, " SET ", ", ");
        buildConditions(" WHERE ", sb, " ");

        return sb.toString();
    }

    public boolean update() {
        return crudMapper.update(toString());
    }
}
