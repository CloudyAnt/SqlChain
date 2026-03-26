package cn.itscloudy.sqlchain;

/**
 * 拼接器
 */
public abstract class Picker {

    /**
     * 表
     */
    protected final String table;

    /**
     * 表映射（tableRef = abbr == null ? table : abbr）
     */
    protected final String tableRef;

    /**
     * 缩写
     */
    protected String abbr;

    public void setAbbr(String abbr) {
        this.abbr = abbr;
    }

    protected Picker(String table, String abbr) {
        this.table = table;
        this.abbr = abbr;
        this.tableRef = abbr;
    }

    protected Picker(String table) {
        this.table = table;
        this.tableRef = table;
    }
}
