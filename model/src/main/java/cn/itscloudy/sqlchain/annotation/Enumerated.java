package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.EnumType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注为 使用枚举类型的属性
 * <p> {@link #value()} 指定了实体值和数据库列的映射方式
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface Enumerated {

    EnumType value() default EnumType.ORDINAL;

    /**
     * 无匹配时的默认值的 {@link Enum#name()}
     */
    String defaultOnNoneMatch() default "";
}
