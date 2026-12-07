/*
 * <p>文件名称: TechRiskBaseEntity.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.audit.util.ExcelDateFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.sql.Timestamp;

/** 科技风险领域公共审计字段。 */
@Data
public class TechRiskBaseEntity {

    @ApiModelProperty("主键")
    @NotBlank(message = "主键不能为空")
    private String id;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

    @ApiModelProperty("创建人")
    private String createdUserNo;

    @ApiModelProperty("创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelDateFormat
    private Timestamp gmtCreated;

    @ApiModelProperty("修改人")
    private String modifiedUserNo;

    @ApiModelProperty("修改时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelDateFormat
    private Timestamp gmtModified;

    @ApiModelProperty("乐观锁版本")
    @NotNull(message = "乐观锁版本不能为空")
    private Integer revision;

    public boolean isActive() {
        return "1".equals(state);
    }

    public void markDeleted(String userNo) {
        state = "0";
        modifiedUserNo = userNo;
        gmtModified = new Timestamp(System.currentTimeMillis());
    }

}
