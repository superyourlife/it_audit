/*
 * <p>文件名称: TechRiskRunQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import java.sql.Timestamp;
/** 运行批次组合查询条件。 */
@Data public class TechRiskRunQueryVo extends PageParam {
    @ApiModelProperty(value = "当前租户主键，由服务端可信上下文写入", hidden = true)
    private String tenantId;

    private String keyword; private String domainId; private String modelId; private String versionId; private String scheduleId;
    private String status; private Timestamp startTime; private Timestamp endTime;
    /** 校验分页边界。 @return 页码和每页条数符合页面约束时返回true */
    @AssertTrue(message = "分页参数仅支持页码大于等于1且每页10、20或50条")
    public boolean isPageRequestValid() {
        return getPageNum() != null && getPageNum() >= 1
            && getPageSize() != null && java.util.Arrays.asList(10,20,50).contains(getPageSize());
    }
}
