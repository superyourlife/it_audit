/*
 * <p>文件名称: TechRiskDomainController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.koca.core.protocol.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import javax.validation.Valid;
import java.util.List;

/** 科技风险评价领域接口。 */
@RestController("techRiskDomainController")
@Validated
@RequestMapping("/techRisk/domain")
@Api(tags = "科技风险-评价领域")
public class TechRiskDomainController {

    @Resource
    private TechRiskDomainService techRiskDomainService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险评价领域")
    public Result<List<TechRiskDomainVo>> query(
        @RequestBody(required = false) @Valid TechRiskDomainQueryVo queryVo) {
        return new Result<>(techRiskDomainService.query(queryVo));
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险评价领域")
    public Result<TechRiskDomainVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(techRiskDomainService.queryById(idVo.getId()));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险评价领域")
    public Result<String> add(@RequestBody @Valid TechRiskDomainAddVo addVo) {
        return new Result<>(techRiskDomainService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险评价领域")
    public Result<Void> modify(@RequestBody @Valid TechRiskDomainModifyVo modifyVo) {
        techRiskDomainService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险评价领域")
    public Result<Void> delete(@RequestBody @Valid TechRiskDomainDelVo delVo) {
        techRiskDomainService.remove(delVo);
        return new Result<>();
    }
}
