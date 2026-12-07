/*
 * <p>文件名称: TechRiskRatingStandardController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingStandardService;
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
@RestController("techRiskRatingStandardController")
@RequestMapping("/techRisk/ratingStandard")
@Api(tags = "科技风险-评级标准")
public class TechRiskRatingStandardController {

    @Resource
    private TechRiskRatingStandardService standardService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险评级标准")
    public Result<List<TechRiskRatingStandardVo>> query(
        @RequestBody(required = false) @Valid TechRiskRatingStandardQueryVo queryVo) {
        return new Result<>(standardService.query(queryVo));
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险评级标准")
    public Result<TechRiskRatingStandardVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(standardService.queryById(idVo.getId()));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险评级标准")
    public Result<String> add(@RequestBody @Valid TechRiskRatingStandardAddVo addVo) {
        return new Result<>(standardService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险评级标准")
    public Result<Void> modify(@RequestBody @Valid TechRiskRatingStandardModifyVo modifyVo) {
        standardService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险评级标准")
    public Result<Void> delete(@RequestBody @Valid TechRiskRatingStandardDelVo delVo) {
        standardService.remove(delVo);
        return new Result<>();
    }
}
