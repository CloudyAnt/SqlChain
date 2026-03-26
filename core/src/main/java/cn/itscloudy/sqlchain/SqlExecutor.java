package cn.itscloudy.sqlchain;

import java.util.List;
import java.util.Map;

/**
 * SQL 执行器抽象
 */
public interface SqlExecutor {

    Map<String, Object> select(String sql);

    List<Map<String, Object>> selectMany(String sql);

    boolean selectBool(String sql);

    long selectLong(String sql);

    boolean insertWithIdReturned(MybatisInsertionCargo cargo);

    boolean insert(String sql);

    boolean update(String sql);

    boolean delete(String sql);
}
