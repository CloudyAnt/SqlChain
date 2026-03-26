package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Id;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 单一 id 查询器
 */
class SingleIdFieldFinder {

    private SingleIdFieldFinder() {
    }

    private static final Map<Class<?>, Field> MAP = new HashMap<>();

    static Field find(Class<?> entityClass) {
        return MAP.computeIfAbsent(entityClass, c -> {
            List<Field> idFields = Util.findFields(c, f -> f.isAnnotationPresent(Id.class));
            if (idFields.size() > 1) {
                throw new SqlChainInitException(c + " 中定义了多个 id 字段");
            }

            if (idFields.size() == 1) {
                return idFields.get(0);
            } else {
                // 默认使用 id 字段
                return Util.findField(c, "id").orElseThrow(() ->
                        new SqlChainInitException(c + " 中不存在 id 字段。将 id 字段标注上 @ID 或将其命名为 \"id\""));
            }
        });
    }

}
