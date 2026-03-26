package cn.itscloudy.sqlchain;

import com.google.common.base.CaseFormat;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.cglib.proxy.Enhancer;
import org.springframework.stereotype.Component;

/**
 * 资源库代理生成器
 */
@Slf4j
@Component
public class SqlChainRepositoryProxyGenerator implements BeanFactoryPostProcessor {

    private ConfigurableListableBeanFactory beanFactory;

    private SqlChainRepositoryProxyRequesterFinder proxyRequesterFinder;

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (!SqlChainRepositoryProxyRequesterFinder.doProxy()) {
            log.info("没有需要代理的资源库");
            return;
        }
        this.proxyRequesterFinder = SqlChainRepositoryProxyRequesterFinder.getInstance();
        this.beanFactory = beanFactory;

        long startTime = System.currentTimeMillis();
        proxyRequesterFinder.getAllRepoToBeProxied().forEach(this::generateProxy);
        log.info("代理资源库耗时：{}", System.currentTimeMillis() - startTime);
    }

    private void generateProxy(Class<?> repositoryClass) {
        Class<?>[] typeArguments = Util.actualTypeArgumentsOfGenericInterface(repositoryClass, SqlChainRepository.class);

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(repositoryClass);

        // 设置实现
        // 获取资源类型
        Class<?> aggregateClass = typeArguments[0];
        proxyRequesterFinder.registerAggregate(aggregateClass);
        Class<?> idClass = typeArguments[1];
        enhancer.setCallback(new SqlChainRepositoryProxyImpl<>(aggregateClass, idClass, repositoryClass));
        String beanName = CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_CAMEL, repositoryClass.getSimpleName());

        // 注册代理
        Object proxy = enhancer.create();
        beanFactory.autowireBean(proxy);
        beanFactory.initializeBean(proxy, beanName);
        beanFactory.registerSingleton(beanName, proxy);
    }
}
