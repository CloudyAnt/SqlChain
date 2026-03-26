package cn.itscloudy.sqlchain;

import static cn.itscloudy.sqlchain.SqlChainConfig.crudMapper;

/**
 * Sql 生成器
 * // TODO 将对象相关的操作移至 RepoAgent
 */
public final class SqlSupport {
    private SqlSupport() {
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param o         插入的对象
     * @param tableName 表名
     */
    public static InsertionSqlPicker insert(Object o, String tableName) {
        return InsertionSqlGenerator.of(o, tableName);
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param o 插入的对象
     */
    public static InsertionSqlPicker insert(Object o) {
        String tableName = Util.tableNameOfClazz(o.getClass());
        return InsertionSqlGenerator.of(o, tableName);
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param tableName 表名
     */
    public static InsertionSqlPicker insert(String tableName) {
        return new InsertionSqlPicker(tableName);
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param clazz 类
     */
    public static InsertionSqlPicker insert(Class<?> clazz) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new InsertionSqlPicker(tableName);
    }

    /**
     * 生成更新 sql 拼接器
     *
     * @param tableName 表名
     */
    public static UpdateSqlPicker update(String tableName) {
        return new UpdateSqlPicker(tableName);
    }

    /**
     * 生成更新 sql，填入对象中的键值对
     *
     * @param tableName 表名
     * @param abbr      缩写
     */
    public static UpdateSqlPicker update(String tableName, String abbr) {
        return new UpdateSqlPicker(tableName, abbr);
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param clazz 类
     */
    public static UpdateSqlPicker update(Class<?> clazz) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new UpdateSqlPicker(tableName);
    }

    /**
     * 生成插入 sql 拼接器
     *
     * @param clazz 要更新的类
     * @param abbr  缩写
     */
    public static UpdateSqlPicker update(Class<?> clazz, String abbr) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new UpdateSqlPicker(tableName, abbr);
    }

    /**
     * 生成查询 sql 拼接器
     *
     * @param tableName 表名
     */
    public static SelectionSqlPicker selectFrom(String tableName) {
        return new SelectionSqlPicker(tableName);
    }

    /**
     * 生成查询 sql 拼接器
     *
     * @param tableName 表名
     */
    public static SelectionSqlPicker selectFrom(String tableName, String abbr) {
        return new SelectionSqlPicker(tableName, abbr);
    }

    /**
     * 生成查询 sql 拼接器
     *
     * @param clazz 类
     */
    public static SelectionSqlPicker selectFrom(Class<?> clazz) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new SelectionSqlPicker(tableName);
    }

    /**
     * 生成查询 sql 拼接器
     *
     * @param clazz 类
     * @param abbr  缩写
     */
    public static SelectionSqlPicker selectFrom(Class<?> clazz, String abbr) {
        String tableName = Util.tableNameOfClazz(clazz);
        SelectionSqlPicker picker = selectFrom(tableName, abbr);
        picker.setAbbr(abbr);
        return picker;
    }

    public static <R> SmartSelectionSqlPicker<R> smartSelectFrom(String tableName, String abbr, Class<R> returnClass) {
        return new SmartSelectionSqlPicker<>(tableName, abbr, returnClass);
    }

    public static <R> SmartSelectionSqlPicker<R> smartSelectFrom(Class<?> clazz, String abbr, Class<R> returnClass) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new SmartSelectionSqlPicker<>(tableName, abbr, returnClass);
    }

    public static void assertTableExists(String table) {
        selectFrom(table).select("*").and("1 = 0").select();
    }

    /**
     * 执行删除操作 <p>
     *
     * @param sql 删除 Sql
     */
    public static void executeDeletion(String sql) {
        crudMapper.delete(sql);
    }

    /**
     * 生成删除 sql 拼接器
     *
     * @param tableName 表名
     */
    public static DeletionSqlPicker deleteFrom(String tableName) {
        return new DeletionSqlPicker(tableName);
    }

    /**
     * 生成删除 sql 拼接器
     *
     * @param tableName 表名
     * @param abbr      缩写
     */
    public static DeletionSqlPicker deleteFrom(String tableName, String abbr) {
        return new DeletionSqlPicker(tableName, abbr);
    }

    /**
     * 生成删除 sql 拼接器
     *
     * @param clazz 要删除的对象的类
     */
    public static DeletionSqlPicker deleteFrom(Class<?> clazz) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new DeletionSqlPicker(tableName);
    }

    /**
     * 生成删除 sql 拼接器
     *
     * @param clazz 要删除的对象的类
     * @param abbr  缩写
     */
    public static DeletionSqlPicker deleteFrom(Class<?> clazz, String abbr) {
        String tableName = Util.tableNameOfClazz(clazz);
        return new DeletionSqlPicker(tableName, abbr);
    }

}
