/*
 * <p>文件名称: TechRiskMetricTypeController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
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

/** 科技风险指标分类接口。 */
@RestController("techRiskMetricTypeController")
@Validated
@RequestMapping("/techRisk/metricType")
@Api(tags = "科技风险-指标分类")
public class TechRiskMetricTypeController {

    @Resource
    private TechRiskMetricTypeService techRiskMetricTypeService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险指标分类")
    public Result<List<TechRiskMetricTypeVo>> query(
        @RequestBody(required = false) @Valid TechRiskMetricTypeQueryVo queryVo) {
        return new Result<>(techRiskMetricTypeService.query(queryVo));
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险指标分类")
    public Result<TechRiskMetricTypeVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(techRiskMetricTypeService.queryById(idVo.getId()));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险指标分类")
    public Result<String> add(@RequestBody @Valid TechRiskMetricTypeAddVo addVo) {
        return new Result<>(techRiskMetricTypeService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险指标分类")
    public Result<Void> modify(@RequestBody @Valid TechRiskMetricTypeModifyVo modifyVo) {
        techRiskMetricTypeService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/sort")
    @ApiOperation("批量调整同级科技风险指标分类顺序")
    public Result<Void> sort(@RequestBody @Valid TechRiskMetricTypeSortVo sortVo) {
        techRiskMetricTypeService.sort(sortVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险指标分类")
    public Result<Void> delete(@RequestBody @Valid TechRiskMetricTypeDelVo delVo) {
        techRiskMetricTypeService.remove(delVo);
        return new Result<>();
    }
}
