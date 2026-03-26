package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.annotation.RepositoryScan;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import lombok.extern.slf4j.Slf4j;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 需代理资源库 查找器 兼 Bean 注册器
 */
@Slf4j
public class SqlChainRepositoryProxyRequesterFinder implements ImportBeanDefinitionRegistrar {

    private static SqlChainRepositoryProxyRequesterFinder instance;
    private static Set<Class<?>> allRepoToBeProxied;
    private static boolean done;
    private BeanDefinitionRegistry registry;

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        this.registry = registry;
        if (done) {
            return;
        }

        Map<String, Object> attributes = metadata.getAnnotationAttributes(RepositoryScan.class.getCanonicalName());
        if (attributes == null) {
            log.warn("RepositoryScan 属性列表为空");
            return;
        }

        done = true;
        allRepoToBeProxied = findAllRepoInterfaces(attributes);
        instance = this;
    }

    /**
     * 查找所有 Repo
     */
    private Set<Class<?>> findAllRepoInterfaces(Map<String, Object> attributes) {
        String[] basePackages = (String[]) attributes.get("basePackages");
        Set<Class<?>> allRepoClasses = new HashSet<>();
        for (String basePackage : basePackages) {
            Set<Class<?>> classes = findAllRepoInterfacesInPackage(basePackage);
            log.info("{} 中需要代理的资源库数量：{}", basePackage, classes.size());
            allRepoClasses.addAll(classes);
        }
        return allRepoClasses;
    }

    /**
     * 在指定包中查找 Repo
     *
     * @param packageName 包名
     * @return 包中所有 Repo
     */
    private Set<Class<?>> findAllRepoInterfacesInPackage(String packageName) {
        Reflections reflections = new Reflections(packageName, new SubTypesScanner(false));
        return reflections.getSubTypesOf(SqlChainRepository.class)
                .stream()
                .filter(Class::isInterface)
                .collect(Collectors.toSet());
    }

    protected Set<Class<?>> getAllRepoToBeProxied() {
        return allRepoToBeProxied;
    }

    /**
     * 注册聚合 bean
     *
     * @param aggregateClass 聚合类
     */
    protected void registerAggregate(Class<?> aggregateClass) {
        if (aggregateClass.isAnnotationPresent(Component.class)) {
            // 若存在 Component 注解，其之后将被 Spring 注册
            return;
        }

        AbstractBeanDefinition bd = BeanDefinitionBuilder
                .rootBeanDefinition(aggregateClass)
                .setScope("prototype")
                .getBeanDefinition();

        String beanClassName = bd.getBeanClassName();
        assert beanClassName != null;
        try {
            registry.getBeanDefinition(beanClassName);
        } catch (NoSuchBeanDefinitionException e) {
            registry.registerBeanDefinition(Objects.requireNonNull(beanClassName), bd);
        }
    }

    protected static boolean doProxy() {
        return allRepoToBeProxied != null && !allRepoToBeProxied.isEmpty();
    }

    protected static SqlChainRepositoryProxyRequesterFinder getInstance() {
        if (instance == null) {
            throw new SqlChainInitException("RepositoryProxyRequesterFinder 未被注册");
        }
        return instance;
    }
}
