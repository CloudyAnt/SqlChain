package cn.itscloudy.sqlchain;

/**
 * 字段访问方式
 */
public enum AccessType {
    /**
     * 绕过 Getter 和 Setter 直接 读/写 字段
     */
    FIELD,
    /**
     * 使用 Getter 和 Setter 访问字段（默认、推荐）
     */
    PROPERTY
}
