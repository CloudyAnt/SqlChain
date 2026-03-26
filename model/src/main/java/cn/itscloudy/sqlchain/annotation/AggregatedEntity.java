package cn.itscloudy.sqlchain.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记为被聚合的实体
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AggregatedEntity {

    String id() default "";

    /**
     * 是否在获取聚合时，立刻获取此实体
     */
    boolean fetchEagerly() default false;

}
