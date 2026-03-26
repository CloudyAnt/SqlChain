package cn.itscloudy.sqlchain.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记为临时存在的数据 <p>
 * 等于 {@link IgnoreWhenInsert} + {@link IgnoreWhenUpdate} + {@link IgnoreWhenSelect}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface Transient {
}
