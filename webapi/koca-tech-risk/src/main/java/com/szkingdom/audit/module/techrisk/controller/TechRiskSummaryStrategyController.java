/*
 * <p>文件名称: TechRiskSummaryStrategyController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskIdVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskSummaryStrategyService;
import com.szkingdom.koca.core.protocol.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 汇总策略配置接口。 */
@Validated
@RestController("techRiskSummaryStrategyController")
@RequestMapping("/techRisk/summaryStrategy")
@Api(tags = "科技风险-汇总策略")
public class TechRiskSummaryStrategyController {

    @Resource
    private TechRiskSummaryStrategyService strategyService;

    /**
     * 查询当前租户可用汇总策略。
     *
     * @param queryVo 查询条件
     * @return 策略列表
     */
    @PostMapping("/query")
    @ApiOperation("查询科技风险汇总策略")
    public Result<List<TechRiskSummaryStrategyVo>> query(
        @RequestBody(required = false) @Valid TechRiskSummaryStrategyQueryVo queryVo) {
        // 查询仅返回强类型主档，不暴露动态键值结构。
        return new Result<>(strategyService.query(queryVo));
    }

    /**
     * 按主键查询汇总策略。
     *
     * @param idVo 主键入参
     * @return 策略详情
     */
    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险汇总策略")
    public Result<TechRiskSummaryStrategyVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        // Service按可信租户校验策略归属。
        return new Result<>(strategyService.queryById(idVo.getId()));
    }

    /**
     * 查询已注册汇总策略处理器。
     *
     * @return 处理器列表
     */
    @PostMapping("/queryHandlers")
    @ApiOperation("查询全局可用汇总策略处理类")
    public Result<List<TechRiskSummaryStrategyHandlerVo>> queryHandlers() {
        // 处理器列表来自Spring注册表，不接受客户端类名。
        return new Result<>(strategyService.queryHandlers());
    }

    /**
     * 新增汇总策略。
     *
     * @param addVo 新增入参
     * @return 新增主键
     */
    @PostMapping("/add")
    @ApiOperation("新增科技风险汇总策略")
    public Result<String> add(@RequestBody @Valid TechRiskSummaryStrategyAddVo addVo) {
        // 写操作由Service补齐可信租户、用户及主键。
        return new Result<>(strategyService.add(addVo));
    }

    /**
     * 修改汇总策略。
     *
     * @param modifyVo 修改入参
     * @return 空结果
     */
    @PostMapping("/modify")
    @ApiOperation("修改科技风险汇总策略")
    public Result<Void> modify(@RequestBody @Valid TechRiskSummaryStrategyModifyVo modifyVo) {
        // Service执行归属、Handler和乐观锁校验。
        strategyService.modify(modifyVo);
        return new Result<>();
    }

    /**
     * 停用汇总策略。
     *
     * @param delVo 停用入参
     * @return 空结果
     */
    @PostMapping("/delete")
    @ApiOperation("停用科技风险汇总策略")
    public Result<Void> delete(@RequestBody @Valid TechRiskSummaryStrategyDelVo delVo) {
        // 停用只影响后续配置，不删除已发布版本快照。
        strategyService.remove(delVo);
        return new Result<>();
    }
}
