package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.PagingParams;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;

/**
 * 查询 SQL 拼接器 <p>
 * 包含所有选择拼接器所需基础支持
 *
 * @param <P> 当前拼接器
 * @author chaijaiqi
 */
public abstract class AbstractSelectionSqlPicker<P extends AbstractSelectionSqlPicker<? super P>>
        extends Picker
        implements ConditionsBuilder<P> {

    /**
     * 选择的列
     */
    private List<String> columns;

    /**
     * wheres
     */
    private List<Condition> wheres;

    /**
     * 组
     */
    private List<String> groups;

    /**
     * Having s
     */
    private List<String> having;

    /**
     * 强制使用的索引
     */
    private List<String> forceIndices;

    /**
     * 排序
     */
    private List<String> sortOrders;

    /**
     * 限制：从
     */
    private String from;

    /**
     * 限制：数量
     */
    private String size;

    // 指定列的表（u.id 中的 u）
    protected AbstractSelectionSqlPicker(String table, String abbr) {
        super(table, abbr);
    }

    protected AbstractSelectionSqlPicker(String table) {
        super(table);
    }

    public abstract P getThis();

    // TODO 以下 public 的 Get 方法理应改为不对外界开放
    @Override
    public List<Condition> getConditions() {
        if (wheres == null) {
            wheres = new ArrayList<>();
        }
        return wheres;
    }

    public List<String> getSortOrders() {
        if (sortOrders == null) {
            sortOrders = new ArrayList<>();
        }
        return sortOrders;
    }

    public List<String> getColumns() {
        if (columns == null) {
            columns = new ArrayList<>();
        }
        return columns;
    }

    public List<String> getGroups() {
        if (groups == null) {
            groups = new ArrayList<>();
        }
        return groups;
    }

    public List<String> getHaving() {
        if (having == null) {
            having = new ArrayList<>();
        }
        return having;
    }

    public List<String> getForceIndices() {
        if (forceIndices == null) {
            forceIndices = new ArrayList<>();
        }
        return forceIndices;
    }

    protected P select(String... columns) {
        getColumns().addAll(Arrays.asList(columns));
        return getThis();
    }

    public P forceIndex(String forceIndex) {
        if (forceIndex == null) {
            return getThis();
        }

        getForceIndices().add(forceIndex);
        return getThis();
    }

    public HavingBuilder<P> having() {
        return new HavingBuilder<>(getThis());
    }

    /**
     * 添加 having <p>
     *
     * @param segment 为空时忽略
     */
    public P having(@Nullable String segment) {
        if (segment == null) {
            return getThis();
        }

        getHaving().add(segment);
        return getThis();
    }

    /**
     * 添加排序 <p>
     * 自行保证子句正确性。可为空
     */
    public P sort(@Nullable String sort) {
        if (sort == null) {
            return getThis();
        }
        getSortOrders().add(sort);
        return getThis();
    }

    /**
     * 升序排序
     */
    public P ascend(String col) {
        getSortOrders().add(col + " ASC");
        return getThis();
    }

    /**
     * 降序排序
     */
    public P descend(String col) {
        getSortOrders().add(col + " DESC");
        return getThis();
    }

    /**
     * 限制
     */
    public P limit(PagingParams params) {
        return limit(params.getFrom(), params.getSize());
    }

    /**
     * 限制
     */
    public P limit(String from, String size) {
        this.from = from;
        this.size = size;
        return getThis();
    }

    /**
     * 限制
     */
    public P limit(Integer from, Integer size) {
        this.from = from.toString();
        this.size = size.toString();
        return getThis();
    }

    /**
     * 限制
     */
    public P limit(Integer size) {
        this.size = size.toString();
        return getThis();
    }

    /**
     * 在 SELECT ... FROM table 之后执行
     */
    protected void afterFromTable(StringBuilder stringBuilder) {
    }

    @Override
    public String toString() {
        if (columns == null || columns.isEmpty()) {
            throw new SqlChainRuntimeException("未选择列！");
        }

        StringBuilder sb = new StringBuilder();
        Util.join(columns, sb, "SELECT ", ", ");
        sb.append(" FROM ").append(table);
        if (abbr != null) {
            sb.append(" ").append(abbr);
        }

        Util.join(forceIndices, sb, " FORCE INDEX(", ", ", ")");
        afterFromTable(sb);

        buildConditions(" WHERE ", sb, "");
        Util.join(groups, sb, " GROUP BY ", " , ");
        Util.join(having, sb, " HAVING ", " AND ");
        Util.join(sortOrders, sb, " ORDER BY ", ", ");

        if (from != null) {
            sb.append(" LIMIT ").append(from).append(",").append(size);
        } else if (size != null) {
            sb.append(" LIMIT ").append(size);
        }

        return sb.toString();
    }

    public String toSubQuery() {
        return "(" + this + ")";
    }

    public boolean exists() {
        return crudMapper.selectBool(toExistenceSql());
    }

    public long count() {
        return crudMapper.selectLong(toCountAllSql());
    }

    public String toExistenceSql() {
        clearColumns();
        clearLimits();
        select("1");
        return "SELECT EXISTS(" + this + ")";
    }

    public String toCountAllSql() {
        clearColumns();
        clearLimits();
        select("count(*)");
        return toString();
    }

    /**
     * 注意如果不存在记录，则返回 null
     */
    protected Map<String, Object> select() {
        return crudMapper.select(toString());
    }

    protected List<Map<String, Object>> selectMany() {
        return crudMapper.selectMany(toString());
    }

    protected void clearColumns() {
        getColumns().clear();
    }

    protected void clearLimits() {
        this.from = null;
        this.size = null;
    }


    public static class HavingBuilder<H extends AbstractSelectionSqlPicker<? super H>>
            extends AbstractConditionsBuilder<H> {

        protected HavingBuilder(H holder) {
            super(holder);
        }

        @Override
        public AbstractConditionsBuilder<H> getThis() {
            return this;
        }

        @Override
        public H done() {
            List<Condition> conditions = getConditions();
            if (conditions.isEmpty()) {
                return holder;
            }
            StringBuilder sb = new StringBuilder();
            buildConditions("", sb, "");
            holder.getHaving().add(sb.toString());
            return holder;
        }
    }
}
