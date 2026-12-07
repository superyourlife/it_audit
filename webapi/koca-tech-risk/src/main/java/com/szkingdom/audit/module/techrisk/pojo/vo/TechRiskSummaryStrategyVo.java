/*
 * <p>文件名称: TechRiskSummaryStrategyVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyModifyVo;
import com.szkingdom.audit.util.ExcelDateFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.sql.Timestamp;

/** 汇总策略主档的强类型持久化和展示对象。 */
@Data
@ApiModel("科技风险汇总策略返回对象")
public class TechRiskSummaryStrategyVo {

    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty(hidden = true)
    private String tenantId;

    @ApiModelProperty("所属领域主键；为空表示通用策略")
    private String domainId;

    @ApiModelProperty("汇总策略名称")
    private String strategyName;

    @ApiModelProperty("汇总策略说明")
    private String strategyDesc;

    @ApiModelProperty("汇总策略处理类Spring Bean Code")
    private String handlerCode;

    @ApiModelProperty("排序号")
    private Integer sortNo;

    @ApiModelProperty("状态：1启用，0停用")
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
    private Integer revision;

    /**
     * 使用可信上下文创建待持久化策略主档。
     *
     * @param id 服务端生成主键
     * @param tenantId 可信租户编号
     * @param userNo 可信用户编号
     * @param addVo 新增入参
     * @return 待持久化策略主档
     */
    public static TechRiskSummaryStrategyVo createFrom(String id, String tenantId,
        String userNo, TechRiskSummaryStrategyAddVo addVo) {
        // 第一步：只复制允许客户端配置的业务字段。
        TechRiskSummaryStrategyVo strategy = new TechRiskSummaryStrategyVo();
        strategy.id = id;
        strategy.tenantId = tenantId;
        strategy.domainId = normalizeDomainId(addVo.getDomainId());
        strategy.strategyName = addVo.getStrategyName().trim();
        strategy.strategyDesc = addVo.getStrategyDesc();
        strategy.handlerCode = addVo.getHandlerCode().trim();
        strategy.sortNo = addVo.getSortNo();
        strategy.state = addVo.getState() == null ? "1" : addVo.getState();
        // 第二步：使用可信用户初始化审计字段，拒绝客户端伪造。
        strategy.createdUserNo = userNo;
        strategy.gmtCreated = new Timestamp(System.currentTimeMillis());
        strategy.revision = 0;
        return strategy;
    }

    /**
     * 应用允许修改的配置并刷新可信审计字段。
     *
     * @param modifyVo 修改入参
     * @param userNo 可信用户编号
     */
    public void updateFrom(TechRiskSummaryStrategyModifyVo modifyVo, String userNo) {
        // 第一步：覆盖可编辑业务字段，领域归属由Service提前校验不可变。
        strategyName = modifyVo.getStrategyName().trim();
        strategyDesc = modifyVo.getStrategyDesc();
        handlerCode = modifyVo.getHandlerCode().trim();
        sortNo = modifyVo.getSortNo();
        state = modifyVo.getState() == null ? state : modifyVo.getState();
        revision = modifyVo.getRevision();
        // 第二步：写入可信修改审计信息。
        modifiedUserNo = userNo;
        gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /**
     * 按指定模型配置顺序生成不可变版本策略快照。
     *
     * @param fallbackSortNo 主档未配置排序号时使用的稳定顺序
     * @return 不可变策略快照
     */
    public TechRiskSummaryStrategy toSnapshot(int fallbackSortNo) {
        // 版本只固化服务器主档字段，不采信客户端名称或Handler Code；排序沿用主档排序号。
        return new TechRiskSummaryStrategy(id, domainId, strategyName, handlerCode,
            state, sortNo == null ? fallbackSortNo : sortNo);
    }

    /**
     * 将策略标记为停用并记录可信审计信息。
     *
     * @param revision 客户端读取到的乐观锁版本
     * @param userNo 可信用户编号
     */
    public void markDeleted(Integer revision, String userNo) {
        // 停用保留主档历史，已发布版本仍使用自身不可变快照。
        this.state = "0";
        this.revision = revision;
        this.modifiedUserNo = userNo;
        this.gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /**
     * 判断主档当前是否启用。
     *
     * @return true表示启用
     */
    public boolean isActive() {
        // 统一按状态1识别可配置策略。
        return "1".equals(state);
    }

    /**
     * 标准化通用策略的空领域标识。
     *
     * @param domainId 原领域主键
     * @return 空白时返回null，否则返回去空格后的领域主键
     */
    private static String normalizeDomainId(String domainId) {
        // 数据库统一以null表示通用策略，避免空串产生第二种语义。
        return domainId == null || domainId.trim().isEmpty() ? null : domainId.trim();
    }
}
