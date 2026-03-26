package cn.itscloudy.sqlchain;


import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.util.ArrayList;
import java.util.List;

/**
 * 左连接器
 */
public class Joiner<T extends JoinsBuilder<T>> {

    /**
     * 拼接器
     */
    private final T picker;

    /**
     * 表
     */
    private final String table;

    /**
     * 表映射（tableRef = abbr == null ? table : abbr）
     */
    private final String tableRef;

    /**
     * 缩写
     */
    private String abbr;

    /**
     * 查询条件
     */
    private List<String> conditions;

    private boolean joined;

    protected Joiner(T picker, String table) {
        this.picker = picker;
        this.table = table;
        this.tableRef = table;
    }

    protected Joiner(T picker, String table, String abbr) {
        this.picker = picker;
        this.table = table;
        this.abbr = abbr;
        this.tableRef = abbr;
    }

    public List<String> getConditions() {
        if (conditions == null) {
            conditions = new ArrayList<>();
        }
        return conditions;
    }

    /**
     * 根据 列相等 连表
     *
     * @param fromTableCol 发起表的列
     * @param col          此表的列
     */
    public Joiner<T> onEq(String fromTableCol, String col) {
        getConditions().add(picker.getTableRef() + "." + fromTableCol + " = " + tableRef + "." + col);
        return this;
    }

    /**
     * 根据 列相等 连表
     *
     * @param col 两张表均有的列
     */
    public Joiner<T> onEq(String col) {
        getConditions().add(picker.getTableRef() + "." + col + " = " + tableRef + "." + col);
        return this;
    }

    /**
     * 根据 自定义表的列 相等 连接
     *
     * @param lColOrValue 左列或值
     * @param rColOrValue 右列或值
     */
    public Joiner<T> onCustomEq(String lColOrValue, String rColOrValue) {
        getConditions().add(lColOrValue + " = " + rColOrValue);
        return this;
    }

    /**
     * 将连表子句添加至 StringBuilder
     */
    protected void appendTo(StringBuilder sb) {
        sb.append(" LEFT OUTER JOIN ").append(table);
        if (abbr != null) {
            sb.append(" ").append(abbr);
        }
        sb.append(" ON ");
        sb.append(conditions.get(0));
        for (int i = 1; i < conditions.size(); i++) {
            sb.append(" AND ").append(conditions.get(i));
        }
    }

    /**
     * 完成连表
     */
    public T done() {
        if (joined) {
            return picker;
        }
        if (conditions == null || conditions.isEmpty()) {
            throw new SqlChainRuntimeException("连接表 " + table + " 时未填写连表条件！");
        }
        picker.addJoiner(this);
        joined = true;
        return picker;
    }
}
