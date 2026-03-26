package cn.itscloudy.sqlchain;

/**
 * 对象构建模式
 */
public enum ObjectBuildingMode {
    /**
     * 严格模式。基于对象中包含的字段，从结果集中索取值每个字段的值，每个字段对应的 key 都必须存在
     */
    STRICT,
    /**
     * 填充模式。将结果填充到新建的对象中
     */
    POPULATION

}
