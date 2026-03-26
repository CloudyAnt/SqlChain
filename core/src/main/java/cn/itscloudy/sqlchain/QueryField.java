package cn.itscloudy.sqlchain;

import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * 查询 fields
 */
@Slf4j
public class QueryField extends AccessibleField {
    private static final Map<Field, QueryField> SINGLETONS = new HashMap<>();

    protected static QueryField of(Field field) {
        assert field != null;
        return SINGLETONS.computeIfAbsent(field, key -> new QueryField(field));
    }

    private QueryField(Field field) {
        super(field);
    }
}
