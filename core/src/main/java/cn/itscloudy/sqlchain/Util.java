package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.*;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.CaseFormat;
import cn.itscloudy.sqlchain.domain.StringObjectPair;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import jakarta.annotation.Nullable;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * 数据 Util
 */
class Util {
    private Util() {
    }

    private static final Map<Class<?>, String> TABLE_NAME_CACHE = new HashMap<>();


    /**
     * 获取所有可插入的 fields
     */
    protected static DataField[] allInsertableFields(Class<?> clazz) {
        Field[] fields = allAccessibleFields(clazz, f -> isNotStaticField(f) &&
                !f.isAnnotationPresent(IgnoreWhenInsert.class) &&
                !f.isAnnotationPresent(Transient.class));
        return fieldsToDataFields(fields);
    }

    /**
     * 获取所有可更新的 fields
     */
    protected static DataField[] allUpdatableFields(Class<?> clazz) {
        Field[] fields = allAccessibleFields(clazz, f -> isNotStaticField(f) &&
                !f.isAnnotationPresent(IgnoreWhenUpdate.class) &&
                !f.isAnnotationPresent(Transient.class));
        return fieldsToDataFields(fields);
    }

    /**
     * 获取所有可选择的 fields
     */
    protected static DataField[] allSelectableFields(Class<?> clazz) {
        Field[] fields = allAccessibleFields(clazz, f -> isNotStaticField(f) &&
                !f.isAnnotationPresent(IgnoreWhenSelect.class) &&
                !f.isAnnotationPresent(Transient.class));
        return fieldsToDataFields(fields);
    }

    /**
     * 将 fields 转为 data fields
     */
    private static DataField[] fieldsToDataFields(Field[] fields) {
        return CollectionUtil.list(fields, DataField::of).toArray(new DataField[]{});
    }

    /**
     * 获取当前类以及其所有父类的可访问的属性
     *
     * @param clazz       类
     * @param fieldFilter 属性过滤器
     */
    @VisibleForTesting
    protected static Field[] allAccessibleFields(Class<?> clazz, Predicate<Field> fieldFilter) {
        Stream<Field> fieldStream = accessibleFieldsOf(clazz, fieldFilter);

        Class<?> superclass = clazz.getSuperclass();
        while (superclass.isAnnotationPresent(DataObjectSuper.class)) {
            Stream<Field> superFieldStream = accessibleFieldsOf(superclass, fieldFilter);
            fieldStream = Stream.concat(fieldStream, superFieldStream);
            superclass = superclass.getSuperclass();
        }
        Field[] fieldArray = fieldStream.toArray(Field[]::new);
        for (Field field : fieldArray) {
            field.setAccessible(true);
        }
        return fieldArray;
    }

    /**
     * 获取当前类中所有可访问的属性
     *
     * @param clazz       类
     * @param fieldFilter 属性过滤器
     */
    private static Stream<Field> accessibleFieldsOf(Class<?> clazz, Predicate<Field> fieldFilter) {
        Field[] fields = clazz.getDeclaredFields();
        return Stream.of(fields).filter(fieldFilter);
    }

    /**
     * 将属性列表转为键值对列表 <p>
     * 一般在初始化时调用
     *
     * @param o      对象
     * @param fields 属性列表
     * @return 键值对列表
     */
    protected static List<StringObjectPair> pairsOf(Object o, DataField[] fields, boolean excludeNull) {
        List<StringObjectPair> pairs = new ArrayList<>();
        for (DataField field : fields) {
            Object value;
            value = field.get(o);
            if (value == null && excludeNull) {
                continue;
            }
            pairs.add(new StringObjectPair(field.getColumnName(), value));
        }
        return pairs;
    }

    /**
     * 获取类对应的的表名
     */
    public static String tableNameOfClazz(Class<?> clazz) {
        String tableName = TABLE_NAME_CACHE.get(clazz);
        if (tableName != null) {
            return tableName;
        }

        if (clazz.isAnnotationPresent(Aggregate.class)) {
            Aggregate aggregate = clazz.getAnnotation(Aggregate.class);
            if ("" .equals(aggregate.table())) {
                tableName = CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, clazz.getSimpleName());
            } else {
                tableName = aggregate.table();
            }
        } else {
            tableName = CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, clazz.getSimpleName());
        }
        TABLE_NAME_CACHE.put(clazz, tableName);
        return tableName;
    }

    /**
     * join sql 中使用的子句
     *
     * @param initiator 起始
     * @param separator 分隔
     * @return 是否 join（null 或空时不 join）
     */
    protected static <A> boolean join(Collection<A> os, Function<A, ?> fieldGetter, StringBuilder sb,
                                      String initiator, String separator) {
        if (os == null || os.isEmpty()) {
            return false;
        }

        sb.append(initiator);
        boolean firstSet = false;
        for (A s : os) {
            if (firstSet) {
                sb.append(separator);
            } else {
                firstSet = true;
            }
            sb.append(fieldGetter.apply(s));
        }
        return true;
    }

    /**
     * join 子句
     *
     * @param initiator 起始
     * @param separator 分隔
     * @param end       结束
     * @return 是否 join（null 或空时不 join）
     */
    protected static <A> boolean join(A[] os, Function<A, ?> fieldGetter, StringBuilder sb, String initiator,
                                      String separator, String end) {
        if (os == null || os.length == 0) {
            return false;
        }

        sb.append(initiator);
        boolean firstSet = false;
        for (A s : os) {
            if (firstSet) {
                sb.append(separator);
            } else {
                firstSet = true;
            }
            sb.append(fieldGetter.apply(s));
        }
        sb.append(end);
        return true;
    }

    /**
     * join 子句
     *
     * @param initiator 起始
     * @param separator 分隔
     * @return 是否 join（null 或空时不 join）
     */
    protected static <A> boolean join(Collection<A> os, Function<A, ?> fieldGetter, StringBuilder sb, String initiator,
                                      String separator, String end) {
        if (join(os, fieldGetter, sb, initiator, separator)) {
            sb.append(end);
            return true;
        }
        return false;
    }

    /**
     * join 子句
     *
     * @param initiator 起始
     * @param separator 分隔
     * @return 是否 join（null 或空时不 join）
     */
    protected static boolean join(Collection<?> os, StringBuilder sb, String initiator, String separator) {
        return join(os, o -> o, sb, initiator, separator);
    }

    /**
     * join 子句
     *
     * @param initiator 起始
     * @param separator 分隔
     * @return 是否 join（null 或空时不 join）
     */
    protected static boolean join(Collection<?> os, StringBuilder sb, String initiator, String separator, String end) {
        if (join(os, o -> o, sb, initiator, separator)) {
            sb.append(end);
            return true;
        }
        return false;
    }

    /**
     * 判断不是静态 field
     *
     * @param f field
     * @return true = 不是；false = 是
     */
    protected static boolean isNotStaticField(Field f) {
        return (f.getModifiers() & Modifier.STATIC) == 0;
    }

    /**
     * 获取类实现的接口的泛型实际类型
     *
     * @param clazz          类
     * @param interfaceClass 被实现的接口类
     * @return 泛型实际类型
     */
    protected static Class<?>[] actualTypeArgumentsOfGenericInterface(Class<?> clazz, Class<?> interfaceClass) {
        String interfaceName = interfaceClass.getName();
        Type[] genericInterfaces = clazz.getGenericInterfaces();
        for (Type genericInterface : genericInterfaces) {
            ParameterizedType interfaceType = (ParameterizedType) genericInterface;
            if (interfaceType.getRawType().getTypeName().equals(interfaceName)) {
                Type[] actualTypeArguments = interfaceType.getActualTypeArguments();
                Class<?>[] actualClassTypeArguments = new Class[actualTypeArguments.length];
                for (int i = 0; i < actualTypeArguments.length; i++) {
                    actualClassTypeArguments[i] = (Class<?>) actualTypeArguments[i];
                }
                return actualClassTypeArguments;
            }
        }
        throw new SqlChainRuntimeException(clazz + " 未继承实现 " + interfaceClass);
    }

    protected static Optional<Method> findGetter(Field field) {
        String name = field.getName();
        if (field.getType().equals(boolean.class)) {
            name = "is" + capitalize1stChar(name);
        } else {
            name = "get" + capitalize1stChar(name);
        }
        return Optional.ofNullable(getGetter(field.getDeclaringClass(), name));
    }

    @Nullable
    private static Method getGetter(Class<?> clazz, String name) {
        try {
            return clazz.getDeclaredMethod(name);
        } catch (NoSuchMethodException e) {
            if (clazz.getSuperclass().isAnnotationPresent(DataObjectSuper.class)) {
                return getGetter(clazz.getSuperclass(), name);
            }
            return null;
        }
    }

    protected static Optional<Method> findSetter(Field field) {
        String name = "set" + capitalize1stChar(field.getName());
        return Optional.ofNullable(getSetter(field.getDeclaringClass(), name, field.getType()));
    }

    @Nullable
    private static Method getSetter(Class<?> clazz, String name, Class<?> paramType) {
        try {
            return clazz.getDeclaredMethod(name, paramType);
        } catch (NoSuchMethodException e) {
            if (clazz.getSuperclass().isAnnotationPresent(DataObjectSuper.class)) {
                return getSetter(clazz.getSuperclass(), name, paramType);
            }
            return null;
        }
    }

    private static String capitalize1stChar(String name) {
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    protected static List<Field> findFields(Class<?> clazz, Predicate<Field> fieldPredicate) {
        ArrayList<Field> foundFields = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            if (fieldPredicate.test(field)) {
                foundFields.add(field);
            }
        }
        if (clazz.getSuperclass().isAnnotationPresent(DataObjectSuper.class)) {
            foundFields.addAll(findFields(clazz.getSuperclass(), fieldPredicate));
        }
        return foundFields;
    }

    protected static Optional<Field> findField(Class<?> clazz, String name) {
        try {
            return Optional.of(clazz.getDeclaredField(name));
        } catch (NoSuchFieldException e) {
            if (clazz.getSuperclass().isAnnotationPresent(DataObjectSuper.class)) {
                return findField(clazz.getSuperclass(), name);
            }
            return Optional.empty();
        }
    }

    protected static <A extends Annotation> A getAnnotationOnFieldOrType(Field field, Class<A> annotationClass) {
        A annotation = field.getAnnotation(annotationClass);
        if (annotation == null) {
            annotation = field.getDeclaringClass().getAnnotation(annotationClass);
        }
        return annotation;
    }

    protected static String lowerCamelToLowerUnderscore(String lowerCamel) {
        return CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, lowerCamel);
    }
}
