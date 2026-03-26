package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.StringObjectPair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 插入 sql 生成器
 */
public class InsertionSqlGenerator {
    private InsertionSqlGenerator() {
    }

    private static final Map<Class<?>, DataField[]> INSERTABLE_FIELDS_MAP = new HashMap<>();

    protected static InsertionSqlPicker of(Object o, String tableName, DataField[] allInsertableFields) {
        List<StringObjectPair> pairs = Util.pairsOf(o, allInsertableFields, true);
        return new InsertionSqlPicker(tableName, pairs);
    }

    protected static InsertionSqlPicker of(Object o, String tableName) {
        return of(o, tableName, insertableFieldsOfClass(o));
    }

    private static DataField[] insertableFieldsOfClass(Object o) {
        return INSERTABLE_FIELDS_MAP.computeIfAbsent(o.getClass(), Util::allInsertableFields);
    }

}
