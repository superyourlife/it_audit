/*
 * <p>文件名称: TechRiskMetricController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricFormulaTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricMutationResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricBatchDataTestResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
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
import javax.validation.Valid;
import java.util.List;

/** 科技风险指标接口。 */
@RestController("techRiskMetricController")
@Validated
@RequestMapping("/techRisk/metric")
@Api(tags = "科技风险-指标")
public class TechRiskMetricController {

    @Resource
    private TechRiskMetricService techRiskMetricService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险指标")
    public Result<List<TechRiskMetricVo>> query(
        @RequestBody(required = false) @Valid TechRiskMetricQueryVo queryVo) {
        return new Result<>(techRiskMetricService.query(queryVo));
    }

    @PostMapping("/queryPage")
    @ApiOperation("分页查询科技风险指标")
    public PageListResult<TechRiskMetricVo> queryPage(
        @RequestBody @Valid TechRiskMetricPageQueryVo queryVo) {
        return techRiskMetricService.queryPage(queryVo);
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险指标")
    public Result<TechRiskMetricVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(techRiskMetricService.queryById(idVo.getId()));
    }

    /**
     * 查询全局固定指标处理 Bean，供指标编辑器远程筛选。
     *
     * @param queryVo 关键词与返回数量
     * @return 最多10条处理 Bean
     */
    @PostMapping("/queryHandlers")
    @ApiOperation("查询固定指标处理类")
    public Result<List<TechRiskMetricHandlerVo>> queryHandlers(
        @RequestBody(required = false) @Valid TechRiskMetricHandlerQueryVo queryVo) {
        return new Result<>(techRiskMetricService.queryHandlers(queryVo));
    }

    /**
     * 查询当前领域可用的统计指标处理器目录。
     *
     * @param queryVo 领域、关键词与返回数量
     * @return 最多10条统计处理器
     */
    @PostMapping("/queryStatHandlers")
    @ApiOperation("查询统计指标处理器")
    public Result<List<TechRiskMetricHandlerVo>> queryStatHandlers(
        @RequestBody(required = false) @Valid TechRiskStatHandlerQueryVo queryVo) {
        return new Result<>(techRiskMetricService.queryStatHandlers(queryVo));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险指标")
    public Result<String> add(@RequestBody @Valid TechRiskMetricAddVo addVo) {
        return new Result<>(techRiskMetricService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险指标")
    public Result<TechRiskMetricMutationResultVo> modify(
        @RequestBody @Valid TechRiskMetricModifyVo modifyVo) {
        return new Result<>(techRiskMetricService.modify(modifyVo));
    }

    @PostMapping("/validateFormula")
    @ApiOperation("校验科技风险运算指标公式")
    public Result<Void> validateFormula(
        @RequestBody @Valid TechRiskMetricFormulaValidateVo validateVo) {
        techRiskMetricService.validateFormula(validateVo);
        return new Result<>();
    }

    /**
     * 执行科技风险运算指标公式试算。
     *
     * @param testVo 公式和手工变量
     * @return 强类型试算结果
     */
    @PostMapping("/testFormula")
    @ApiOperation("试算科技风险运算指标公式")
    public Result<TechRiskMetricFormulaTestResultVo> testFormula(
        @RequestBody @Valid TechRiskMetricFormulaTestVo testVo) {
        return new Result<>(techRiskMetricService.testFormula(testVo));
    }

    @PostMapping("/testData")
    @ApiOperation("使用真实对象和时间策略测试指标取值")
    public Result<TechRiskMetricDataTestResultVo> testData(
        @RequestBody @Valid TechRiskMetricDataTestVo testVo) {
        return new Result<>(techRiskMetricService.testData(testVo));
    }

    /**
     * 使用同一对象和时间策略统一测试多个指标。
     *
     * @param testVo 批量测试入参
     * @return 逐项测试值与验证状态
     */
    @PostMapping("/testDataBatch")
    @ApiOperation("批量测试指标真实取值")
    public Result<TechRiskMetricBatchDataTestResultVo> testDataBatch(
        @RequestBody @Valid TechRiskMetricBatchDataTestVo testVo) {
        return new Result<>(techRiskMetricService.testDataBatch(testVo));
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险指标")
    public Result<TechRiskMetricMutationResultVo> delete(
        @RequestBody @Valid TechRiskMetricDelVo delVo) {
        return new Result<>(techRiskMetricService.remove(delVo));
    }

    /** 恢复已作废指标，恢复后状态为待验证。 */
    @PostMapping("/restore")
    @ApiOperation("恢复科技风险指标")
    public Result<TechRiskMetricMutationResultVo> restore(
        @RequestBody @Valid TechRiskMetricDelVo delVo) {
        return new Result<>(techRiskMetricService.restore(delVo));
    }
}
