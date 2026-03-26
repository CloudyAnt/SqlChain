package cn.itscloudy.sqlchain;

import cn.itscloudy.sqlchain.exception.SqlChainInitException;
import cn.itscloudy.sqlchain.exception.SqlChainRuntimeException;
import org.apache.commons.lang3.ClassUtils;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public enum TimeType {
    /**
     * 自动选择。注意 long 和 int 会被选择为 {@link #EPOCH_SECOND}
     */
    AUTO(null, null),
    /**
     * 纪元秒
     */
    EPOCH_SECOND((f, o) -> {
        long epochSecond = Instant.now().getEpochSecond();
        try {
            if (ClassUtils.isAssignable(long.class, f.getType())) {
                f.set(o, epochSecond);
            } else {
                f.set(o, (int) epochSecond);
            }
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 epoch second", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), long.class, int.class)),
    /**
     * 纪元毫秒
     */
    EPOCH_MILLIS((f, o) -> {
        long epochMillis = Instant.now().toEpochMilli();
        try {
            f.set(o, epochMillis);
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 epoch millis", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), long.class)),
    DATE((f, o) -> {
        try {
            f.set(o, new Date());
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 date", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), Date.class)),
    LOCAL_DATE((f, o) -> {
        try {
            f.set(o, LocalDate.now());
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 local date", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), LocalDate.class)),
    LOCAL_TIME((f, o) -> {
        try {
            f.set(o, LocalTime.now());
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 local time", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), LocalTime.class)),
    LOCAL_DATE_TIME((f, o) -> {
        try {
            f.set(o, LocalDateTime.now());
        } catch (IllegalAccessException e) {
            throw new SqlChainRuntimeException("无法设置 local date time", e);
        }
    }, f -> TimeType.checkIsAssignable(f.getType(), LocalDateTime.class));

    public final BiConsumer<Field, Object> instantConsumer;
    private final Consumer<Field> fieldChecker;

    /**
     * @param instantConsumer 当前时间设置器
     * @param fieldChecker    field 检查器
     */
    TimeType(BiConsumer<Field, Object> instantConsumer, Consumer<Field> fieldChecker) {
        this.instantConsumer = instantConsumer;
        this.fieldChecker = fieldChecker;
    }

    /**
     * 判断是否可以 给某类型赋予某些类型的值
     *
     * @param toClass     目标类型
     * @param fromClasses 数据源类型
     */
    private static void checkIsAssignable(Class<?> toClass, Class<?>... fromClasses) {
        boolean assignable = false;
        for (Class<?> fromClass : fromClasses) {
            if (ClassUtils.isAssignable(fromClass, toClass)) {
                assignable = true;
                break;
            }
        }
        if (!assignable) {
            List<String> names = CollectionUtil.list(fromClasses, Class::getName);
            throw new SqlChainInitException("不支持给 " + toClass + " 设置 " + CollectionUtil.join(names, ","));
        }
    }

    void check(Field field) {
        fieldChecker.accept(field);
    }
}
