/*
 * <p>文件名称: TechRiskSceneController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskSceneService;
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
@RestController("techRiskSceneController")
@RequestMapping("/techRisk/scene")
@Api(tags = "科技风险-场景")
public class TechRiskSceneController {

    @Resource
    private TechRiskSceneService sceneService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险场景")
    public Result<List<TechRiskSceneVo>> query(
        @RequestBody(required = false) @Valid TechRiskSceneQueryVo queryVo) {
        return new Result<>(sceneService.query(queryVo));
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险场景")
    public Result<TechRiskSceneVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(sceneService.queryById(idVo.getId()));
    }

    @PostMapping("/queryObjects")
    @ApiOperation("查询科技风险场景关联对象")
    public Result<List<TechRiskSceneObjectVo>> queryObjects(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(sceneService.queryObjects(idVo.getId()));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险场景")
    public Result<String> add(@RequestBody @Valid TechRiskSceneAddVo addVo) {
        return new Result<>(sceneService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险场景")
    public Result<Void> modify(@RequestBody @Valid TechRiskSceneModifyVo modifyVo) {
        sceneService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险场景")
    public Result<Void> delete(@RequestBody @Valid TechRiskSceneDelVo delVo) {
        sceneService.remove(delVo);
        return new Result<>();
    }
}
