package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.DataType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 列
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Column {

    String value() default "";

    DataType castTo() default DataType.UNSPECIFIED;

    boolean nullable() default true;
}
