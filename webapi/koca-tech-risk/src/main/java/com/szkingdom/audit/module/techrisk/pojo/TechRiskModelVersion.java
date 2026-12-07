/*
 * <p>文件名称: TechRiskModelVersion.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskModelVersionState;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 科技风险模型版本快照。 */
@Data
public class TechRiskModelVersion {
    private String id;
    private String tenantId;
    private String modelId;
    private String versionNo;
    private String versionName;
    private String versionState;
    private String timeStrategyId;
    private String ratingStandardId;
    private BigDecimal totalScore;
    private String validatedFlag;
    private String createdUserNo;
    private Timestamp gmtCreated;
    private String modifiedUserNo;
    private Timestamp gmtModified;
    private Integer revision;
    /** 模型版本统一配置的有序汇总策略服务器快照。 */
    @Setter(AccessLevel.NONE)
    private List<TechRiskSummaryStrategy> summaryStrategies = Collections.emptyList();

    /** 创建最小草稿，供领域状态机和测试使用。 */
    public static TechRiskModelVersion draft(String id, String modelId, String versionNo, String userNo) {
        Assert.hasText(id, "版本主键不能为空");
        Assert.hasText(modelId, "模型主键不能为空");
        Assert.hasText(versionNo, "版本号不能为空");
        TechRiskModelVersion version = new TechRiskModelVersion();
        version.id = id;
        version.modelId = modelId;
        version.versionNo = versionNo;
        version.versionState = TechRiskModelVersionState.DRAFT.name();
        version.validatedFlag = "0";
        version.totalScore = new BigDecimal("100");
        version.createdUserNo = userNo;
        version.gmtCreated = new Timestamp(System.currentTimeMillis());
        version.revision = 0;
        return version;
    }

    /** 创建带租户和完整模型配置的草稿版本。 */
    public static TechRiskModelVersion createDraft(String id, String tenantId, String modelId,
        String versionNo, String versionName, String timeStrategyId, String ratingStandardId,
        BigDecimal totalScore, String userNo) {
        // 第一步：复用草稿状态机初始化公共字段。
        TechRiskModelVersion version = draft(id, modelId, versionNo, userNo);
        // 第二步：补齐租户及运行配置快照。
        version.tenantId = tenantId;
        version.versionName = versionName;
        version.timeStrategyId = timeStrategyId;
        version.ratingStandardId = ratingStandardId;
        version.updateTotalScore(totalScore);
        return version;
    }

    /** 保存草稿版本配置并使上次校验结果失效。 */
    public void updateDraft(String versionName, String timeStrategyId, String ratingStandardId,
        BigDecimal totalScore, String userNo) {
        // 第一步：仅草稿允许被修改。
        Assert.isTrue(TechRiskModelVersionState.DRAFT.name().equals(versionState), "只有草稿可以修改");
        Assert.hasText(timeStrategyId, "时间策略不能为空");
        // 第二步：更新配置并要求发布前重新校验。
        this.versionName = versionName;
        this.timeStrategyId = timeStrategyId;
        this.ratingStandardId = ratingStandardId;
        updateTotalScore(totalScore);
        this.validatedFlag = "0";
        this.modifiedUserNo = userNo;
        this.gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /** 使用历史版本配置覆盖当前唯一草稿并重置版本号及校验状态。 */
    public void replaceDraft(String versionNo, String versionName, String timeStrategyId,
        String ratingStandardId, BigDecimal totalScore, String userNo) {
        // 第一步：仅允许覆盖草稿，历史发布版本保持不可变。
        Assert.isTrue(TechRiskModelVersionState.DRAFT.name().equals(versionState), "只有草稿可以覆盖");
        Assert.hasText(versionNo, "草稿版本号不能为空");
        // 第二步：替换版本定义并使历史校验结果失效。
        this.versionNo = versionNo; this.versionName = versionName;
        this.timeStrategyId = timeStrategyId; this.ratingStandardId = ratingStandardId;
        updateTotalScore(totalScore);
        this.validatedFlag = "0"; this.modifiedUserNo = userNo;
        this.gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /** 校验通过后发布不可变版本，但不自动激活。 */
    public void publish(boolean validated, String userNo) {
        Assert.isTrue(TechRiskModelVersionState.DRAFT.name().equals(versionState), "只有草稿可以发布");
        Assert.isTrue(validated, "模型配置校验未通过");
        validatedFlag = "1";
        changeState(TechRiskModelVersionState.PUBLISHED, userNo);
    }

    /** 将已发布或已归档版本激活为运行版本。 */
    public void activate(String userNo) {
        boolean activatable = TechRiskModelVersionState.PUBLISHED.name().equals(versionState)
            || TechRiskModelVersionState.ARCHIVED.name().equals(versionState);
        Assert.isTrue(activatable, "只有已发布或已归档版本可以激活");
        changeState(TechRiskModelVersionState.ACTIVE, userNo);
    }

    /** 将当前运行版本归档。 */
    public void archive(String userNo) {
        Assert.isTrue(TechRiskModelVersionState.ACTIVE.name().equals(versionState), "只有运行版本可以归档");
        changeState(TechRiskModelVersionState.ARCHIVED, userNo);
    }

    /** 统一修改版本状态和审计信息。 */
    private void changeState(TechRiskModelVersionState state, String userNo) {
        this.versionState = state.name();
        this.modifiedUserNo = userNo;
        this.gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /**
     * 校验并保存模型版本的目标总得分。
     *
     * @param totalScore 目标总得分，为空时使用100分
     */
    private void updateTotalScore(BigDecimal totalScore) {
        BigDecimal value = totalScore == null ? new BigDecimal("100") : totalScore;
        Assert.isTrue(value.signum() > 0, "总得分必须大于0");
        this.totalScore = value;
    }

    /**
     * 防御性替换模型版本的有序汇总策略快照。
     *
     * @param strategies 服务器解析后的策略快照
     */
    public void replaceSummaryStrategies(List<TechRiskSummaryStrategy> strategies) {
        // 对外部列表执行防御性复制并禁止后续增删，保护版本配置顺序。
        List<TechRiskSummaryStrategy> effective = strategies == null
            ? Collections.emptyList() : strategies;
        this.summaryStrategies = Collections.unmodifiableList(new ArrayList<>(effective));
    }

}
