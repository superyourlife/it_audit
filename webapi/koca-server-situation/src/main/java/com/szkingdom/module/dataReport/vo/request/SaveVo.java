package com.szkingdom.module.dataReport.vo.request;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
@Schema(name = "SaveIndicatorVo", description = "一级分类VO对象")
public class SaveVo {

    @Schema(description = """
            表单代码，字典值：
            1010000 - 机构基本信息
            1020100	- 人员投入
            1020200	- 信息技术治理委员会或类似机构
            1020300	- 分管信息技术的公司领导
            1020400	- 信息科技部门信息
            1030000 - 资金投入
            1120100	- 机房
            1120200	- 云平台
            1120300	- 互联网资源信息
            1120400	- 网络设备
            1120500	- 网络安全防护
            1060000 - 重要信息系统
            1080000	- 门户网站
            1090000	- 生成式人工智能（大语言模型）
            1100000	- 重要及核心数据
            2010100	- 网络安全等级保护
            2010200	- 商用密码应用安全评估
            2010300	- 关基保护评估情况
            2010400	- 攻防演习情况
            2010500	- 信息技术审计
            2020100	- 年度重大变更计划
            2020200	- 重大变更记录
            3010000 - 其他
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "请选择表单代码")
    private String categoryCode;

    @Schema(description = "一级分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryName;

    @Schema(description = "当前表单下的指标数据，结构根据 categoryCode 不同而不同")
    private JsonNode data;


    @Schema(description = "通知id")
    private String noticeId;


    @Schema(description = "任务标题")
    @Length(max = 64, message = "任务标题的最大长度不能超过64个字符")
    private String title;


    @Schema(description = "报送年度, yyyy格式")
    private String reportYear;


}
