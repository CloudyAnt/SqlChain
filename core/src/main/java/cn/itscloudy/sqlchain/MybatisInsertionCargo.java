package cn.itscloudy.sqlchain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.function.Consumer;

/**
 * Mybatis 插入时参数载体
 */
@Getter
@Setter
@ToString
public class MybatisInsertionCargo {

    /**
     * 由 Mybatis 在插入后设置
     */
    Object id;

    /**
     * 交由 Mybatis 执行的 sql
     */
    String sql;

    /**
     * id 消费器
     */
    Consumer<Object> idConsumer;

    public void setId(Object id) {
        this.id = id;
        if (idConsumer != null) {
            idConsumer.accept(id);
        }
    }

    public MybatisInsertionCargo(String sql, Consumer<Object> idConsumer) {
        this.sql = sql;
        this.idConsumer = idConsumer;
    }
}
