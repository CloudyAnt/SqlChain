package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.TimeType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记为更新时间
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface UpdatedAt {

    TimeType timeType() default TimeType.AUTO;

    /**
     * 是否在创建时设置（设置为创建时间）
     */
    boolean setAtCreation() default true;

    /**
     * 覆盖非空
     * <p>默认覆盖
     */
    boolean overrideNoneNull() default true;
}
