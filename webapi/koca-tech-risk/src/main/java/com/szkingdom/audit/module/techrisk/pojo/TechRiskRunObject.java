/*
 * <p>文件名称: TechRiskRunObject.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
/** 科技风险批次对象快照。 */
@Data
public class TechRiskRunObject {
    private String id; private String tenantId; private String batchId; private String objectId;
    private String objectCode; private String objectName; private String vetoFlag; private String resultStatus;
    private String institutionTypeId; private String institutionTypeName;
    private String categoryCode;
    private String regionCode; private String regionName;
    private BigDecimal rawScore; private BigDecimal finalScore; private String gradeName; private String gradeColor;
    private String errorSummary;
    private List<TechRiskRunScore> scores = new ArrayList<>();
    /** 从有效对象创建待计算快照。 */
    public static TechRiskRunObject pending(String id, String tenantId, String batchId, TechRiskObject object) {
        // 一次固化对象身份和展示字段，后续对象主档变化不影响本批次。
        TechRiskRunObject result=new TechRiskRunObject(); result.id=id; result.tenantId=tenantId;
        result.batchId=batchId; result.objectId=object.getId(); result.objectCode=object.getObjectCode();
        result.objectName=object.getObjectName(); result.institutionTypeId=object.getCategoryId();
        result.institutionTypeName=object.getCategoryName(); result.categoryCode=object.getCategoryCode();
        result.vetoFlag="0"; result.resultStatus="PENDING";
        return result;
    }

    /** 汇总成功的对象评分，否决仅清零最终分而保留原始加权分。 */
    public static TechRiskRunObject success(TechRiskObject object, List<TechRiskRunScore> scores,
        BigDecimal rawScore, boolean veto, TechRiskRatingSegment ratingSegment) {
        // 第一步：复制对象稳定信息和指标评分明细。
        TechRiskRunObject result = new TechRiskRunObject();
        result.objectId = object.getId(); result.objectCode = object.getObjectCode();
        result.objectName = object.getObjectName(); result.scores = new ArrayList<>(scores);
        // 第二步：保留否决前原始分并形成最终展示结果。
        result.rawScore = rawScore;
        result.finalScore = veto ? BigDecimal.ZERO.setScale(8) : rawScore;
        result.vetoFlag = veto ? "1" : "0";
        result.gradeName = ratingSegment == null ? null : ratingSegment.getGradeName();
        result.gradeColor = ratingSegment == null ? null : ratingSegment.getColorValue();
        result.resultStatus = "SUCCESS";
        return result;
    }
    /** 将内存评分结果应用到已持久化对象快照。 */
    public void applyScoredResult(TechRiskRunObject scored) {
        // 第一步：只复制评分产生的结果字段，保持批次与对象身份不变。
        rawScore = scored.rawScore; finalScore = scored.finalScore;
        gradeName = scored.gradeName; gradeColor = scored.gradeColor; vetoFlag = scored.vetoFlag;
        scores = new ArrayList<>(scored.scores);
        // 第二步：清理历史错误并标记本对象成功。
        errorSummary = null; resultStatus = "SUCCESS";
    }
    /** 将当前对象标记为评分失败并保留简洁错误。 */
    public void markFailed(String message) {
        // 失败对象不产生分数明细，错误长度由调用方统一限制。
        rawScore = null; finalScore = null; gradeName = null; gradeColor = null;
        vetoFlag = "0"; scores.clear(); errorSummary = message; resultStatus = "FAILED";
    }
    /** 将纯统计模型中的机构对象标记为完成且不伪造评分。 */
    public void markStatisticsOnlySuccess() {
        // 纯统计运行不产生分数、评级和否决结果，只完成批次对象进度。
        rawScore = null; finalScore = null; gradeName = null; gradeColor = null;
        vetoFlag = "0"; scores.clear(); errorSummary = null; resultStatus = "SUCCESS";
    }
}
