package cn.itscloudy.sqlchain;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

abstract class AccessibleField {

    final Field field;

    final Accessor accessor;

    AccessibleField(Field field) {
        this.field = field;
        this.accessor = new Accessor(field);
    }

    public Field getField() {
        return field;
    }

    public Class<?> getType() {
        return field.getType();
    }

    public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
        return field.getAnnotation(annotationClass);
    }

    public boolean isAnnotationPresent(Class<? extends Annotation> annotationClass) {
        return field.isAnnotationPresent(annotationClass);
    }

    public Object get(Object obj) {
        return accessor.get(obj);
    }

    public void set(Object obj, Object value) {
        accessor.set(obj, value);
    }
}
