package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.Arrays;

/** 分页查询批次汇总分组对象明细入参。 */
@Data
public class TechRiskStatisticsGroupObjectPageQueryVo extends PageParam {
    private String tenantId;
    @NotBlank private String batchId;
    @NotBlank private String strategyId;
    @NotBlank private String groupId;
    @Size(max = 100) private String keyword;
    /** 服务端按登录用户可信权限回填的成员范围过滤；请求方提交该字段会被覆盖。 */
    private String scopeType;
    /** 范围编码：证监局为辖区组织编码，机构为自身机构编码；由服务端回填。 */
    private String scopeCode;
    @AssertTrue(message = "分页参数仅支持页码大于等于1且每页10、20或50条")
    public boolean isPageRequestValid() {
        return getPageNum() != null && getPageNum() >= 1 && getPageSize() != null
            && Arrays.asList(10, 20, 50).contains(getPageSize());
    }
}
