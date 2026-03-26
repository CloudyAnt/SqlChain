package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.TimeType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记为创建时间
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CreatedAt {

    TimeType timeType() default TimeType.AUTO;

    /**
     * 覆盖非空
     * <p>默认覆盖
     */
    boolean overrideNoneNull() default true;
}
