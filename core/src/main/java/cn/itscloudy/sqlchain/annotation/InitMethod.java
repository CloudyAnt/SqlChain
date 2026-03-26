package cn.itscloudy.sqlchain.annotation;

import java.lang.annotation.*;

/**
 * 被标注的方法只期望被构造方法调用。此注解仅在源码中出现
 */
@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.METHOD)
@Inherited
public @interface InitMethod {
}
