package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.domain.CustomValueEnum;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;

import java.util.function.Function;

public enum EnumType {
    /**
     * 使用 ordinal() 返回值
     */
    ORDINAL(Enum::ordinal),
    /**
     * 使用 name() 返回值
     */
    STRING(Enum::name),
    /**
     * 自定义值，注意被标注类型需要实现 {@link CustomValueEnum} 接口
     */
    CUSTOM(e -> {
        Class<?> type = e.getClass();
        if (CustomValueEnum.class.isAssignableFrom(type)) {
            return ((CustomValueEnum) e).customValue();
        }
        throw new SqlChainRuntimeException(type.getSimpleName() + "未实现 CustomValueEnum");
    });

    private final Function<Enum<?>, Object> e2vMapper;

    /**
     * @param e2vMapper Enum 转值映射器
     */
    EnumType(Function<Enum<?>, Object> e2vMapper) {
        this.e2vMapper = e2vMapper;
    }

    public Object map(Enum<?> e) {
        return e2vMapper.apply(e);
    }
}
