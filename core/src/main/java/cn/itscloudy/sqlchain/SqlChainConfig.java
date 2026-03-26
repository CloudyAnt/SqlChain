package cn.itscloudy.sqlchain;

public class SqlChainConfig {

    public static SqlExecutor crudMapper;
    public static EntityFactory entityFactory;

//    @EventListener(ApplicationReadyEvent.class)
//    public void check() {
//        log.info("SqlChain 开始验证资源库");
//        for (RepositoryProxyImpl<?, ?> impl : RepositoryProxyImpl.map.values()) {
//            impl.validateRepo();
//        }
//        log.info("SqlChain 验证资源库结束");
//    }
}
