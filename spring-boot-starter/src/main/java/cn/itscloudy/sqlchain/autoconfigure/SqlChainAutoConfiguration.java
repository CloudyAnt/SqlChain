package cn.itscloudy.sqlchain.autoconfigure;

import cn.itscloudy.sqlchain.EntityFactory;
import cn.itscloudy.sqlchain.SqlChainConfig;
import cn.itscloudy.sqlchain.SqlChainConfigListener;
import cn.itscloudy.sqlchain.SqlExecutor;
import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.mapper.MybatisCrudMapper;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Locale;

import java.util.List;
import java.util.Optional;

@Slf4j
@Configuration
@MapperScan("cn.itscloudy.sqlchain.mapper")
@ComponentScan("cn.itscloudy.sqlchain")
public class SqlChainAutoConfiguration {

    protected static SqlExecutor crudMapper;
    protected static EntityFactory entityFactory;

    public SqlChainAutoConfiguration(@Autowired SqlExecutor crudMapper,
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

    @Bean
    @Primary
    public SqlExecutor sqlExecutor(@Value("${sqlchain.executor:mybatis}") String executor,
                                   @Autowired ObjectProvider<MybatisCrudMapper> mybatisCrudMapperProvider,
                                   @Autowired ObjectProvider<JdbcTemplate> jdbcTemplateProvider) {
        String selected = executor == null ? "mybatis" : executor.toLowerCase(Locale.ROOT).trim();
        switch (selected) {
            case "mybatis":
                MybatisCrudMapper mapper = mybatisCrudMapperProvider.getIfAvailable();
                if (mapper == null) {
                    throw new SqlChainInitException("sqlchain.executor=mybatis，但未找到 MybatisCrudMapper Bean");
                }
                return mapper;
            case "jdbc":
                JdbcTemplate jdbcTemplate = jdbcTemplateProvider.getIfAvailable();
                if (jdbcTemplate == null) {
                    throw new SqlChainInitException("sqlchain.executor=jdbc，但未找到 JdbcTemplate Bean");
                }
                return new JdbcSqlExecutor(jdbcTemplate);
            default:
                throw new SqlChainInitException("不支持的 sqlchain.executor 值：" + executor + "，可选：mybatis/jdbc");
        }
    }
}
