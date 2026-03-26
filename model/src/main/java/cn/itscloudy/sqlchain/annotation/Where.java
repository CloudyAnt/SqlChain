package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.ConditionType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Where {

    String column() default "";

    ConditionType condition();
}
