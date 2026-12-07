package com.szkingdom.audit.module.techrisk.pojo;

/**
 * 本次统计批次中的对象快照。所有字段在构造时复制，避免处理器读取会变化的机构主档。
 */
public final class TechRiskSummaryBatchObject {
    private final String runObjectId;
    private final String objectId;
    private final String objectCode;
    private final String objectName;
    private final String categoryCode;
    private final String categoryName;
    private final String regionCode;
    private final String regionName;

    /**
     * 创建对象快照。
     *
     * @param runObjectId 批次运行对象主键
     * @param objectId 对象主档主键
     * @param objectCode 对象编码
     * @param objectName 对象名称
     * @param categoryCode 对象类别编码
     * @param categoryName 对象类别名称
     * @param regionCode 证监局编码
     * @param regionName 证监局名称
     */
    public TechRiskSummaryBatchObject(String runObjectId, String objectId, String objectCode,
        String objectName, String categoryCode, String categoryName, String regionCode,
        String regionName) {
        this.runObjectId = requireText(runObjectId, "批次运行对象主键不能为空");
        this.objectId = requireText(objectId, "对象主键不能为空");
        this.objectCode = requireText(objectCode, "对象编码不能为空");
        this.objectName = requireText(objectName, "对象名称不能为空");
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.regionCode = regionCode;
        this.regionName = regionName;
    }

    /** @return 批次运行对象主键 */
    public String getRunObjectId() { return runObjectId; }
    /** @return 对象主档主键 */
    public String getObjectId() { return objectId; }
    /** @return 对象编码 */
    public String getObjectCode() { return objectCode; }
    /** @return 对象名称 */
    public String getObjectName() { return objectName; }
    /** @return 对象类别编码 */
    public String getCategoryCode() { return categoryCode; }
    /** @return 对象类别名称 */
    public String getCategoryName() { return categoryName; }
    /** @return 证监局编码 */
    public String getRegionCode() { return regionCode; }
    /** @return 证监局名称 */
    public String getRegionName() { return regionName; }

    /**
     * 校验必填文本并统一去除外围空格。
     *
     * @param value 待校验文本
     * @param message 校验失败信息
     * @return 去除外围空格后的文本
     */
    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
