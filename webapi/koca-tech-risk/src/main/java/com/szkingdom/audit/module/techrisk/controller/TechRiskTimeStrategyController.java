/*
 * <p>文件名称: TechRiskTimeStrategyController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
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

@Validated
@RestController("techRiskTimeStrategyController")
@RequestMapping("/techRisk/timeStrategy")
@Api(tags = "科技风险-时间策略")
public class TechRiskTimeStrategyController {

    @Resource
    private TechRiskTimeStrategyService strategyService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险时间策略")
    public Result<List<TechRiskTimeStrategyVo>> query(
        @RequestBody(required = false) @Valid TechRiskTimeStrategyQueryVo queryVo) {
        return new Result<>(strategyService.query(queryVo));
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险时间策略")
    public Result<TechRiskTimeStrategyVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(strategyService.queryById(idVo.getId()));
    }

    /**
     * 查询全局可用的动态时间策略处理 Bean。
     *
     * @return 全局处理 Bean 列表
     */
    @PostMapping("/queryHandlers")
    @ApiOperation("查询全局可用时间策略处理类")
    public Result<List<TechRiskTimeStrategyHandlerVo>> queryHandlers() {
        return new Result<>(strategyService.queryHandlers());
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险时间策略")
    public Result<String> add(@RequestBody @Valid TechRiskTimeStrategyAddVo addVo) {
        return new Result<>(strategyService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险时间策略")
    public Result<Void> modify(@RequestBody @Valid TechRiskTimeStrategyModifyVo modifyVo) {
        strategyService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/setDefault")
    @ApiOperation("设置领域默认科技风险时间策略")
    public Result<Void> setDefault(@RequestBody @Valid TechRiskTimeStrategyDefaultVo defaultVo) {
        strategyService.setDefault(defaultVo.getId());
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险时间策略")
    public Result<Void> delete(@RequestBody @Valid TechRiskTimeStrategyDelVo delVo) {
        strategyService.remove(delVo);
        return new Result<>();
    }
}
