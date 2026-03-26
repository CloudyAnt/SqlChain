package cn.itscloudy.sqlchain;

/**
 * Mysql 数据类型
 * <a href="https://www.w3schools.com/sql/func_mysql_cast.asp">CAST 函数</a>
 */
public enum DataType {
    /**
     * 未指定
     */
    UNSPECIFIED,
    SIGNED,
    UNSIGNED,
    DECIMAL,
    DATE,
    TIME,
    DATETIME,
    BINARY,
    CHAR,
    NCHAR;
    private final String typeStr;

    DataType() {
        this.typeStr = name();
    }

    public String cast(String column, String as) {
        return "CAST(" + column + " AS " + typeStr + ") AS " + as;
    }

    public String cast(String column) {
        return "CAST(" + column + " AS " + typeStr + ") AS " + column;
    }
}
