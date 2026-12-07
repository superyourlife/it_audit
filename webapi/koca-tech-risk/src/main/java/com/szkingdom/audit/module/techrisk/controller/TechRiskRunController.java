/*
 * <p>文件名称: TechRiskRunController.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.TechRiskInstitutionRiskDetailService;
import com.szkingdom.audit.module.techrisk.service.TechRiskOverallRiskService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunService;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsResultService;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.List;
/** 科技风险模型执行接口。 */
@RestController("techRiskRunController") @RequestMapping("/techRisk/run") @Validated @Api(tags="科技风险-模型执行")
public class TechRiskRunController {
    @Resource private TechRiskRunService service;
    @Resource private TechRiskStatisticsResultService statisticsResultService;
    @Resource private TechRiskInstitutionRiskDetailService institutionRiskDetailService;
    @Resource private TechRiskOverallRiskService overallRiskService;
    /** 查询运行选项。 */ @PostMapping("/queryOptions") @ApiOperation("查询模型运行选项")
    public Result<List<TechRiskRunOptionVo>> queryOptions(@RequestBody @Valid TechRiskRunOptionsQueryVo vo){return new Result<>(service.queryOptions(vo.getModelId()));}
    /** 提交试跑。 */ @PostMapping("/submitTrial") @ApiOperation("提交模型试跑")
    public Result<String> submitTrial(@RequestBody @Valid TechRiskRunSubmitVo vo){return new Result<>(service.submitTrial(vo));}
    /** 提交正式执行。 */ @PostMapping("/submit") @ApiOperation("提交模型执行")
    public Result<String> submit(@RequestBody @Valid TechRiskRunSubmitVo vo){return new Result<>(service.submit(vo));}
    /** 查询批次进度。 */ @PostMapping("/queryProgress") @ApiOperation("查询模型执行进度")
    public Result<TechRiskRunProgressVo> queryProgress(@RequestBody @Valid TechRiskRunProgressQueryVo vo){return new Result<>(service.queryProgress(vo.getBatchId()));}
    /** 请求终止批次。 */ @PostMapping("/terminate") @ApiOperation("终止模型执行")
    public Result<Void> terminate(@RequestBody @Valid TechRiskRunTerminateVo vo){service.terminate(vo.getBatchId());return new Result<>();}
    /** 查询批次列表。 */ @PostMapping("/query") @ApiOperation("查询模型运行批次")
    public Result<List<TechRiskRunBatchVo>> query(@RequestBody(required=false) TechRiskRunQueryVo vo){return new Result<>(service.query(vo));}
    /**
     * 分页查询运行结果。
     *
     * @param vo 运行结果筛选及分页参数
     * @return KOCA标准分页结果
     */
    @PostMapping("/queryPage") @ApiOperation("分页查询模型运行结果")
    public PageListResult<TechRiskRunBatchVo> queryPage(@RequestBody @Valid TechRiskRunQueryVo vo){return service.queryPage(vo);}
    /** 查询批次统计。 */ @PostMapping("/queryStats") @ApiOperation("查询模型运行统计")
    public Result<TechRiskRunStatsVo> queryStats(@RequestBody(required=false) TechRiskRunQueryVo vo){return new Result<>(service.queryStats(vo));}
    /** 查询批次结果。 */ @PostMapping("/queryBatchDetail") @ApiOperation("查询模型批次结果")
    public Result<TechRiskRunBatchDetailVo> queryBatchDetail(@RequestBody @Valid TechRiskRunProgressQueryVo vo){return new Result<>(service.queryBatchDetail(vo.getBatchId(),vo.getKeyword(),vo.getOnlyVeto(),vo.getIncludeObjects()));}
    /** 查询当前登录用户可见的统计结果及机构下钻。 */
    @PostMapping("/queryStatisticsResult") @ApiOperation("查询批次统计指标结果")
    public Result<TechRiskStatisticsResultVo> queryStatisticsResult(
        @RequestBody @Valid TechRiskRunProgressQueryVo vo) {
        // 权限范围完全由统计结果服务读取认证上下文，请求仅提供批次主键。
        return new Result<>(statisticsResultService.queryResult(vo.getBatchId()));
    }
    /** 查询批次已固化的汇总策略。 */
    @PostMapping("/queryStatisticsStrategies") @ApiOperation("查询批次汇总策略快照")
    public Result<List<TechRiskStatisticsStrategyVo>> queryStatisticsStrategies(
        @RequestBody @Valid TechRiskStatisticsStrategyQueryVo vo) {
        return new Result<>(statisticsResultService.queryStrategies(vo.getBatchId()));
    }
    /** 查询批次策略已固化的分组。 */
    @PostMapping("/queryStatisticsGroups") @ApiOperation("查询批次汇总分组快照")
    public Result<List<TechRiskStatisticsGroupVo>> queryStatisticsGroups(
        @RequestBody @Valid TechRiskStatisticsGroupQueryVo vo) {
        return new Result<>(statisticsResultService.queryGroups(vo.getBatchId(), vo.getStrategyId()));
    }
    /** 查询批次策略分组已持久化的汇总结果。 */
    @PostMapping("/queryStatisticsResults") @ApiOperation("查询汇总结果快照")
    public Result<List<TechRiskStatisticsMetricVo>> queryStatisticsResults(
        @RequestBody @Valid TechRiskStatisticsResultQueryVo vo) {
        return new Result<>(statisticsResultService.queryResults(vo.getBatchId(), vo.getStrategyId(), vo.getGroupId()));
    }
    /** 查询汇总分组成员及其已持久化统计明细。 */
    @PostMapping("/queryStatisticsGroupObjects") @ApiOperation("查询汇总分组对象明细")
    public PageListResult<TechRiskStatisticsGroupObjectVo> queryStatisticsGroupObjects(
        @RequestBody @Valid TechRiskStatisticsGroupObjectPageQueryVo vo) {
        return statisticsResultService.queryGroupObjects(vo);
    }
    @PostMapping("/queryStatisticsGroupObjectOptions") @ApiOperation("查询汇总分组对象选项")
    public Result<List<TechRiskStatisticsGroupObjectOptionVo>> queryStatisticsGroupObjectOptions(@RequestBody @Valid TechRiskStatisticsGroupObjectQueryVo vo) {
        return new Result<>(statisticsResultService.queryGroupObjectOptions(vo.getBatchId(), vo.getStrategyId(), vo.getGroupId()));
    }
    /**
     * 分页查询批次机构得分。
     *
     * @param vo 批次、分页与筛选条件
     * @return KOCA标准分页结果
     */
    @PostMapping("/queryObjectPage") @ApiOperation("分页查询模型批次机构得分")
    public PageListResult<TechRiskRunObjectVo> queryObjectPage(@RequestBody @Valid TechRiskRunObjectPageQueryVo vo){return service.queryObjectPage(vo);}
    /** 查询机构得分。 */ @PostMapping("/queryObjectDetail") @ApiOperation("查询模型机构得分")
    public Result<TechRiskRunObjectDetailVo> queryObjectDetail(@RequestBody @Valid TechRiskRunObjectQueryVo vo){return new Result<>(service.queryObjectDetail(vo.getBatchId(),vo.getObjectId()));}
    /**
     * 查询机构风险指标矩阵。
     *
     * @param vo 批次、指标大类及机构筛选条件
     * @return 动态指标矩阵
     */
    @PostMapping("/queryInstitutionRiskMatrix") @ApiOperation("查询机构风险指标矩阵")
    public Result<TechRiskInstitutionRiskMatrixVo> queryInstitutionRiskMatrix(
        @RequestBody @Valid TechRiskInstitutionRiskMatrixQueryVo vo) {
        // 复用运行服务的租户隔离和批量矩阵查询。
        return new Result<>(service.queryInstitutionRiskMatrix(vo));
    }
    /**
     * 查询机构风险详情（指标原始值的单机构/多机构统计）。
     *
     * @param vo 批次、统计大类、机构类型、证监局及机构筛选条件
     * @return 按当前账号可见范围裁剪后的统计结果
     */
    @PostMapping("/queryInstitutionRiskDetail") @ApiOperation("查询机构风险详情")
    public Result<TechRiskInstitutionRiskDetailVo> queryInstitutionRiskDetail(
        @RequestBody @Valid TechRiskInstitutionRiskDetailQueryVo vo) {
        // 账号范围由服务端认证信息决定，请求中的辖区、机构只能在该范围内收窄。
        return new Result<>(institutionRiskDetailService.query(vo));
    }
    /**
     * 查询整体风险情况（行业关键指标）：按证监局、机构类型、机构的任意组合重算批次统计结果。
     *
     * @param vo 批次及筛选条件
     * @return 按当前账号可见范围裁剪后的结果
     */
    @PostMapping("/queryOverallRisk") @ApiOperation("查询整体风险情况")
    public Result<TechRiskOverallRiskVo> queryOverallRisk(@RequestBody @Valid TechRiskOverallRiskQueryVo vo) {
        // 账号范围由服务端认证信息决定，请求中的辖区、机构只能在该范围内收窄。
        return new Result<>(overallRiskService.query(vo));
    }
    /** 导出批次机构结果，文件名由服务端生成。 */ @PostMapping("/exportBatch") @ApiOperation("导出模型批次结果")
    public void exportBatch(@RequestBody @Valid TechRiskRunProgressQueryVo vo,HttpServletResponse response) throws IOException {
        // 第一步：通过租户隔离服务查询完整批次结果。
        TechRiskRunBatchDetailVo detail=service.queryBatchDetail(vo.getBatchId(),null,false,true);
        // 第二步：以服务端文件名输出通用 UTF-8 CSV 下载流。
        prepareCsv(response,"模型批次结果-"+vo.getBatchId()+".csv"); response.getWriter().println("机构编码,机构名称,原始加权分,最终分,评级,一票否决");
        for(TechRiskRunObjectVo item:detail.getObjects()) response.getWriter().println(csv(item.getObjectCode())+","+csv(item.getObjectName())+","+csv(roundScore(item.getRawWeightedScore()))+","+csv(roundScore(item.getFinalScore()))+","+csv(item.getRating())+","+Boolean.TRUE.equals(item.getVetoFlag()));
        response.getWriter().flush();
    }
    /** 导出单个对象指标得分，文件名由服务端生成。 */ @PostMapping("/exportObject") @ApiOperation("导出模型对象得分")
    public void exportObject(@RequestBody @Valid TechRiskRunObjectQueryVo vo,HttpServletResponse response) throws IOException {
        // 第一步：通过批次、对象及租户三重约束查询得分。
        TechRiskRunObjectDetailVo detail=service.queryObjectDetail(vo.getBatchId(),vo.getObjectId());
        // 第二步：输出可追溯的原值、命中规则、权重和否决字段。
        prepareCsv(response,"对象指标得分-"+detail.getObjectCode()+".csv"); response.getWriter().println("指标编码,指标名称,原始值,得分,权重,加权得分,命中规则,一票否决");
        for(TechRiskRunScoreVo item:detail.getScores()) response.getWriter().println(csv(item.getMetricCode())+","+csv(item.getMetricName())+","+csv(item.getRawValue())+","+csv(roundScore(item.getScore()))+","+csv(roundScore(item.getWeight()))+","+csv(roundScore(item.getWeightedScore()))+","+csv(item.getRuleDescription())+","+Boolean.TRUE.equals(item.getVetoFlag()));
        response.getWriter().flush();
    }
    /** 准备 UTF-8 CSV 下载响应。 */ private void prepareCsv(HttpServletResponse response,String fileName) throws IOException { response.setCharacterEncoding("UTF-8"); response.setContentType("text/csv;charset=UTF-8"); response.setHeader("Content-Disposition","attachment; filename*=UTF-8''"+URLEncoder.encode(fileName,"UTF-8").replace("+","%20")); response.getWriter().write('\ufeff'); }
    /** 转义 CSV 单元格并阻断电子表格公式注入。 */ private String csv(Object value){String text=value==null?"":String.valueOf(value);if(!text.isEmpty()&&"=+-@".indexOf(text.charAt(0))>=0){text="'"+text;}return "\""+text.replace("\"","\"\"")+"\"";}
    /** 得分导出统一四舍五入至最多两位小数。 */ private Object roundScore(Number value){if(value==null)return null;return BigDecimal.valueOf(value.doubleValue()).setScale(2,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();}
}
