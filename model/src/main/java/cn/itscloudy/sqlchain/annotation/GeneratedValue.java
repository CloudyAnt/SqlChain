package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.domain.ValueGenerator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 被生成的值
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface GeneratedValue {

    Class<? extends ValueGenerator<?>> generator();
}
