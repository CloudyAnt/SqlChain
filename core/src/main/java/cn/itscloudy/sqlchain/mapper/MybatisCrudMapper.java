package cn.itscloudy.sqlchain.mapper;

import cn.itscloudy.sqlchain.MybatisInsertionCargo;
import cn.itscloudy.sqlchain.SqlExecutor;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface MybatisCrudMapper extends SqlExecutor {

    @Select("${sql}")
    Map<String, Object> select(@Param("sql") String sql);

    @Select("${sql}")
    List<Map<String, Object>> selectMany(@Param("sql") String sql);

    // 判断是否存在等
    @Select("${sql}")
    boolean selectBool(@Param("sql") String sql);

    // 获取总数、统计等
    @Select("${sql}")
    long selectLong(@Param("sql") String sql);

    @Insert("${sql}")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
        // TODO dynamic keyColumn
    boolean insertWithIdReturned(MybatisInsertionCargo cargo);

    @Insert("${sql}")
    boolean insert(@Param("sql") String sql);

    @Update("${sql}")
    boolean update(@Param("sql") String sql);

    @Delete("${sql}")
    boolean delete(@Param("sql") String sql);

}
