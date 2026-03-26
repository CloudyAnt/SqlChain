package cn.itscloudy.sqlchain.autoconfigure;

import cn.itscloudy.sqlchain.EntityFactory;
import cn.itscloudy.sqlchain.SqlChainConfig;
import cn.itscloudy.sqlchain.SqlChainConfigListener;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.mapper.MybatisCrudMapper;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Optional;

@Slf4j
@Configuration
@MapperScan("cn.itscloudy.sqlchain.mapper")
@ComponentScan("cn.itscloudy.sqlchain")
public class SqlChainAutoConfiguration {

    protected static MybatisCrudMapper crudMapper;
    protected static EntityFactory entityFactory;

    public SqlChainAutoConfiguration(@Autowired MybatisCrudMapper crudMapper,
                                   @Autowired EntityFactory entityFactory,
                                   @Autowired Optional<List<SqlChainConfigListener>> optionalListeners) {
        log.info("SqlChain 自动配置装配开始");
        if (crudMapper == null || entityFactory == null) {
            throw new SqlChainInitException("无法装配代理：crudMapper 或 entityFactory 为 null");
        }
        SqlChainAutoConfiguration.crudMapper = crudMapper;
        SqlChainAutoConfiguration.entityFactory = entityFactory;
        SqlChainConfig.crudMapper = crudMapper;
        SqlChainConfig.entityFactory = entityFactory;
        log.info("SqlChain 自动配置装配完毕");
        optionalListeners.ifPresent(ls -> ls.forEach(SqlChainConfigListener::onSqlChainConfigReady));
    }
}
