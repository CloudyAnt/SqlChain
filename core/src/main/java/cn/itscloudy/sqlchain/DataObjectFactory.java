package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.*;

/**
 * 数据对象工厂，一般用于构建非聚合、实体对象（例如 VO）
 */
public class DataObjectFactory {
    private DataObjectFactory() {
    }

    private static final Map<Class<?>, DataField[]> SELECTABLE_FIELDS_MAP = new HashMap<>();
    private static final Map<Class<?>, Map<String, DataField>> SELECTABLE_FIELDS_COLUMN_FIELD_MAP = new HashMap<>();

    /**
     * 根据 Map 列表构建 bean 列表。使用 {@link ObjectBuildingMode#POPULATION} 模式
     */
    public static <T> List<T> build(List<Map<String, Object>> mapList, Class<T> clazz) {
        return build(mapList, clazz, ObjectBuildingMode.POPULATION);
    }

    /**
     * 根据 Map 列表构建 bean 列表
     */
    public static <T> List<T> build(List<Map<String, Object>> mapList, Class<T> clazz, ObjectBuildingMode mode) {
        List<T> list = new ArrayList<>();
        switch (mode) {
            case STRICT:
                mapList.forEach(map -> buildWithStrictMode(map, clazz).ifPresent(list::add));
                break;
            case POPULATION:
                mapList.forEach(map -> buildWithPopulationMode(map, clazz).ifPresent(list::add));
                break;
            default:
                throw new SqlChainRuntimeException("不支持的对象构建模式 " + mode);
        }
        return list;
    }

    /**
     * 构建单个对象。使用 {@link ObjectBuildingMode#POPULATION} 模式
     */
    public static <T> Optional<T> build(Map<String, Object> map, Class<T> clazz) {
        return buildWithPopulationMode(map, clazz);
    }

    /**
     * 构建单个对象
     */
    public static <T> Optional<T> build(Map<String, Object> map, Class<T> clazz, ObjectBuildingMode mode) {
        switch (mode) {
            case STRICT:
                return buildWithStrictMode(map, clazz);
            case POPULATION:
                return buildWithPopulationMode(map, clazz);
            default:
                throw new SqlChainRuntimeException("不支持的对象构建模式 " + mode);
        }
    }

    /**
     * 使用严格模式构建对象
     */
    private static <T> Optional<T> buildWithStrictMode(Map<String, Object> map, Class<T> clazz) {
        return buildWithStrictMode(map, newInstanceOf(clazz), selectableFieldsOfClass(clazz));
    }

    protected static <T> Optional<T> buildWithStrictMode(Map<String, Object> map, T t, DataField[] fields) {
        if (map == null) {
            return Optional.empty();
        }
        for (DataField field : fields) {
            String columnName = field.getColumnName();
            if (map.containsKey(columnName)) {
                field.set(t, map.get(field.getColumnName()));
            }
            // TODO 根据配置判断是否执行以下代码
//            else {
//                throw new DataUtilRuntimeException("无法给 " + field.getAppellation() + " 赋值，结果集中缺少对应的 key '" +
//                        columnName + "'。（严格模式）");
//            }
        }
        return Optional.of(t);
    }

    /**
     * 使用填充模式构建对象
     */
    private static <T> Optional<T> buildWithPopulationMode(Map<String, Object> map, Class<T> clazz) {
        if (map == null) {
            return Optional.empty();
        }
        T t = newInstanceOf(clazz);
        populate(map, clazz, t);
        return Optional.of(t);
    }

    /**
     * 填充对象
     */
    public static <T> void populate(Map<String, Object> map, T target) {
        //noinspection unchecked
        populate(map, (Class<T>) target.getClass(), target);
    }

    private static <T> void populate(Map<String, Object> map, Class<T> aClass, T target) {
        if (map == null) {
            return;
        }
        Map<String, DataField> dataFieldsMap = selectableFieldColumFieldMapOfClass(aClass);
        map.forEach((k, v) -> {
            DataField dataField = dataFieldsMap.get(k);
            if (dataField != null) {
                dataField.set(target, v);
            }
        });
    }

    private static <T> T newInstanceOf(Class<T> clazz) {
        try {
            if (clazz.isLocalClass() || clazz.isAnonymousClass()) {
                throw new SqlChainRuntimeException("不支持实例化局部/匿名类");
            }
            if (clazz.isMemberClass()) {
                if ((clazz.getModifiers() & Modifier.STATIC) == Modifier.STATIC) {
                    Constructor<T> declaredConstructor = clazz.getDeclaredConstructor();
                    declaredConstructor.setAccessible(true);
                    return declaredConstructor.newInstance();
                } else {
                    throw new SqlChainRuntimeException("不支持实例化非静态内部类");
                }
            }
            return clazz.newInstance();
        } catch (Exception e) {
            throw new SqlChainRuntimeException("无法实例化 " + clazz.getName(), e);
        }
    }

    protected static DataField[] selectableFieldsOfClass(Class<?> clazz) {
        DataField[] dataFields = SELECTABLE_FIELDS_MAP.get(clazz);
        if (dataFields == null) {
            initSelectableFields(clazz);
        }
        return SELECTABLE_FIELDS_MAP.get(clazz);
    }

    private static Map<String, DataField> selectableFieldColumFieldMapOfClass(Class<?> clazz) {
        Map<String, DataField> map = SELECTABLE_FIELDS_COLUMN_FIELD_MAP.get(clazz);
        if (map == null) {
            initSelectableFields(clazz);
        }
        return SELECTABLE_FIELDS_COLUMN_FIELD_MAP.get(clazz);
    }

    private static void initSelectableFields(Class<?> clazz) {
        DataField[] dataFields = Util.allSelectableFields(clazz);
        SELECTABLE_FIELDS_MAP.put(clazz, dataFields);
        SELECTABLE_FIELDS_COLUMN_FIELD_MAP.put(clazz, CollectionUtil.map(dataFields, DataField::getColumnName));
    }

}
