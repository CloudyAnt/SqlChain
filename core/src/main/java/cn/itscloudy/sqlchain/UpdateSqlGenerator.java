package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.StringObjectPair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 更新 sql 生成器 <p>
 */
public class UpdateSqlGenerator {
    private UpdateSqlGenerator() {
    }

    private static final Map<Class<?>, DataField[]> UPDATABLE_FIELDS_MAP = new HashMap<>();

    protected static UpdateSqlPicker of(Object o, String tableName, DataField[] allUpdatableFields) {
        List<StringObjectPair> pairs = Util.pairsOf(o, allUpdatableFields, false);
        UpdateSqlPicker picker = new UpdateSqlPicker(tableName);
        pairs.forEach(picker::set);
        return picker;
    }

}
