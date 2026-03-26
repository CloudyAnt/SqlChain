package cn.itscloudy.sqlchain.annotation;

import cn.itscloudy.sqlchain.SqlChainRepositoryProxyRequesterFinder;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 资源库扫描器 <p>
 * 被扫描到的 {@link SqlChainRepository} 将被注册代理，代理的具体实现为 {@link SqlChainRepositoryProxyImpl}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(SqlChainRepositoryProxyRequesterFinder.class)
public @interface RepositoryScan {

    String[] basePackages();
}
