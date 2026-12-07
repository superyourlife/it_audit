package com.szkingdom.audit.module.techrisk.pojo.vo;
import lombok.Data;
/** 汇总分组对象选择项；每个对象仅返回一条记录。 */
@Data
public class TechRiskStatisticsGroupObjectOptionVo {
    private String objectId;
    private String runObjectId;
    private String objectCode;
    private String objectName;
    private String categoryCode;
    private String categoryName;
    private String regionCode;
    private String regionName;
}
