package cn.itscloudy.sqlchain;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询时实体缓存
 */
public class SelectionEntityCache {
    private SelectionEntityCache() {
    }

    private static final Object NULL = new Object();

    private static final ThreadLocal<Map<String, Object>> entitiesCache = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> cacheOpening = new ThreadLocal<>();

    public static void openCache() {
        entitiesCache.set(new HashMap<>());
        cacheOpening.set(true);
    }

    public static void closeCache() {
        cacheOpening.remove();
        entitiesCache.remove();
    }

    // TODO batch get
    public static <A> A get(Class<A> clazz, Object id, boolean nullable) {
        Boolean cacheOpened = cacheOpening.get();
        if (Boolean.TRUE.equals(cacheOpened)) {
            Map<String, Object> cacheMap = entitiesCache.get();
            String key = clazz.getName() + id;
            Object o = cacheMap.get(key);
            if (o == null) {
                A fetched = SqlChainRepositoryProxyImpl.fetch(clazz, id, nullable);
                o = fetched == null ? NULL : fetched;
                cacheMap.put(key, o);
            }
            //noinspection unchecked
            return NULL.equals(o) ? null : (A) o;
        } else {
            return SqlChainRepositoryProxyImpl.fetch(clazz, id, nullable);
        }
    }
}
