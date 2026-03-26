package cn.itscloudy.sqlchain.autoconfigure;

import cn.itscloudy.sqlchain.MybatisInsertionCargo;
import cn.itscloudy.sqlchain.SqlExecutor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/**
 * 基于 JdbcTemplate 的 SQL 执行器
 */
public class JdbcSqlExecutor implements SqlExecutor {

    private final JdbcTemplate jdbcTemplate;

    public JdbcSqlExecutor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Map<String, Object> select(String sql) {
        List<Map<String, Object>> list = selectMany(sql);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List<Map<String, Object>> selectMany(String sql) {
        return jdbcTemplate.queryForList(sql);
    }

    @Override
    public boolean selectBool(String sql) {
        Object value = jdbcTemplate.queryForObject(sql, Object.class);
        if (value == null) {
            return false;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue() != 0;
        }
        return Boolean.parseBoolean(value.toString());
    }

    @Override
    public long selectLong(String sql) {
        Object value = jdbcTemplate.queryForObject(sql, Object.class);
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }

    @Override
    public boolean insertWithIdReturned(MybatisInsertionCargo cargo) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int affected = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(cargo.getSql(), Statement.RETURN_GENERATED_KEYS);
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            cargo.setId(generatedId);
        }
        return affected > 0;
    }

    @Override
    public boolean insert(String sql) {
        return jdbcTemplate.update(sql) > 0;
    }

    @Override
    public boolean update(String sql) {
        return jdbcTemplate.update(sql) > 0;
    }

    @Override
    public boolean delete(String sql) {
        return jdbcTemplate.update(sql) > 0;
    }
}
