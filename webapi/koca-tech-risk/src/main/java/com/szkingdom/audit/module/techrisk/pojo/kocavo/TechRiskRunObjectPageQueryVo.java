/*
 * <p>文件名称: TechRiskRunObjectPageQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 运行批次机构得分页查询入参。 */
@Data
@ApiModel("运行批次机构得分页查询入参")
public class TechRiskRunObjectPageQueryVo extends PageParam {
    @ApiModelProperty(value = "当前租户主键，由服务端可信上下文写入", hidden = true)
    private String tenantId;

    @NotBlank(message = "批次主键不能为空")
    @ApiModelProperty(value = "批次主键", required = true)
    private String batchId;

    @Size(max = 100, message = "查询关键词不能超过100个字符")
    @ApiModelProperty("机构名称或编码关键词")
    private String keyword;

    @ApiModelProperty("是否命中否决；空值表示全部")
    private Boolean vetoFlag;

    @Size(max = 50, message = "评级筛选不能超过50项")
    @ApiModelProperty("评级名称集合")
    private List<String> ratings;

    /**
     * 校验分页边界，防止绕过页面选项发起近似全量查询。
     *
     * @return 页码和每页数量均符合接口约束时返回 true
     */
    @AssertTrue(message = "分页参数仅支持页码大于等于1且每页10、20或50条")
    public boolean isPageRequestValid() {
        return getPageNum() != null && getPageNum() >= 1
            && getPageSize() != null && java.util.Arrays.asList(10, 20, 50).contains(getPageSize());
    }
}
