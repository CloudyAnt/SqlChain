package cn.itscloudy.sqlchain;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 实体工厂
 */
@Component
public class EntityFactory {

    @Resource
    private ApplicationContext context;

    @Resource
    private AutowireCapableBeanFactory autowireCapableBeanFactory;

    /**
     * 自动装配 bean
     */
    public <T> T autowire(T bean) {
        autowireCapableBeanFactory.autowireBean(bean);
        return bean;
    }

    /**
     * 构建 bean
     */
    public <T> T build(Class<T> clazz) {
        return context.getBean(clazz);
    }

    protected <T> List<T> build(List<Map<String, Object>> mapList, Class<T> clazz, DataField[] fields) {
        List<T> list = new ArrayList<>();
        mapList.forEach(map -> build(map, clazz, fields).ifPresent(list::add));
        return list;
    }

    protected <T> Optional<T> build(Map<String, Object> map, Class<T> clazz, DataField[] fields) {
        return DataObjectFactory.buildWithStrictMode(map, build(clazz), fields);
    }
}
