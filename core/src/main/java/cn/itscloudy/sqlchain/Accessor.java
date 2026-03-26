package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.Access;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import lombok.Getter;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 数据访问器
 */
class Accessor {

    private final Field field;

    @Getter
    private final String appellation;

    @Getter
    private final String typeAppellation;

    /**
     * 从实体中取出值的方式
     */
    private final Function<Object, Object> getter;

    /**
     * 给实体设置值的方式
     */
    private final BiConsumer<Object, Object> setter;

    /**
     * Getter 方法。当前字段上的注解 {@link Access#value()} 使用了 {@link AccessType#PROPERTY} 时不为空
     */
    private final Method getterMethod;

    /**
     * Setter 方法。当前字段上的注解 {@link Access#value()} 使用了 {@link AccessType#PROPERTY} 时不为空
     */
    private final Method setterMethod;

    public Accessor(Field field) {
        this.field = field;
        this.appellation = field.getDeclaringClass().getName() + "." + field.getName();
        this.typeAppellation = field.getType().getName();
        Access access = Util.getAnnotationOnFieldOrType(field, Access.class);
        if (access == null || access.value() == AccessType.PROPERTY) {
            getterMethod = Util.findGetter(field).orElseThrow(() ->
                    new SqlChainInitException(field + " 的 Getter 方法不存在"));
            setterMethod = Util.findSetter(field).orElseThrow(() ->
                    new SqlChainInitException(field + " 的 Setter 方法不存在"));

            getter = o -> getByGetterMethod(o, getterMethod);
            setter = (o, v) -> setBySetterMethod(o, v, setterMethod);
        } else {
            field.setAccessible(true);
            getter = this::getByField;
            setter = this::setToField;
            getterMethod = null;
            setterMethod = null;
        }
    }

    private void setToField(Object entity, Object v) {
        try {
            field.set(entity, v);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            throw new SqlChainRuntimeException("无法直接设置值 " + v + " 到 " + appellation, e);
        }
    }

    private void setBySetterMethod(Object o, Object v, Method setterMethod) {
        try {
            setterMethod.invoke(o, v);
        } catch (IllegalAccessException | InvocationTargetException | IllegalArgumentException e) {
            throw new SqlChainRuntimeException("无法通过 Setter 设置值 " + v + " 到 " + appellation, e);
        }
    }

    private Object getByField(Object entity) {
        try {
            return field.get(entity);
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法直接获取值 " + appellation);
        }
    }

    private Object getByGetterMethod(Object o, Method getterMethod) {
        try {
            return getterMethod.invoke(o);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new SqlChainRuntimeException("无法通过 Getter 获取值 " + appellation, e);
        }
    }

    public Object get(Object entity) {
        return getter.apply(entity);
    }

    public void set(Object entity, Object value) {
        setter.accept(entity, value);
    }
}
