/*
 * <p>文件名称: TechRiskModelController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelService;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelVersionService;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.koca.core.protocol.PageListResult;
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

/** 科技风险模型管理接口。 */
@RestController("techRiskModelController")
@RequestMapping("/techRisk/model")
@Validated
@Api(tags = "科技风险-模型管理")
public class TechRiskModelController {
    @Resource private TechRiskModelService techRiskModelService;
    @Resource private TechRiskModelVersionService techRiskModelVersionService;

    /** 查询模型列表。 */
    @PostMapping("/query")
    @ApiOperation("查询科技风险模型")
    public Result<List<TechRiskModelListVo>> query(@RequestBody(required = false) TechRiskModelQueryVo queryVo) {
        return new Result<>(techRiskModelService.query(queryVo));
    }

    /** 新增科技风险模型。 */
    @PostMapping("/add")
    @ApiOperation("新增科技风险模型")
    public Result<String> add(@RequestBody @Valid TechRiskModelAddVo addVo) {
        return new Result<>(techRiskModelService.add(addVo));
    }

    /** 查询模型当前草稿。 */
    @PostMapping("/queryDraft")
    @ApiOperation("查询科技风险模型草稿")
    public Result<TechRiskModelDraftVo> queryDraft(@RequestBody @Valid TechRiskModelIdVo idVo) {
        return new Result<>(techRiskModelVersionService.queryDraft(idVo.getModelId()));
    }

    /** 保存模型完整草稿。 */
    @PostMapping("/saveDraft")
    @ApiOperation("保存科技风险模型草稿")
    public Result<Void> saveDraft(@RequestBody @Valid TechRiskModelDraftSaveVo saveVo) {
        techRiskModelVersionService.saveDraft(saveVo);
        return new Result<>();
    }

    /** 对数据库中的草稿执行服务端校验。 */
    @PostMapping("/validateDraft")
    @ApiOperation("校验科技风险模型草稿")
    public Result<TechRiskValidationResultVo> validateDraft(@RequestBody @Valid TechRiskModelPublishVo publishVo) {
        return new Result<>(techRiskModelVersionService.validateDraft(
            publishVo.getModelId(), publishVo.getVersionId()));
    }

    /** 发布模型草稿，但不自动激活。 */
    @PostMapping("/publish")
    @ApiOperation("发布科技风险模型版本")
    public Result<Void> publish(@RequestBody @Valid TechRiskModelPublishVo publishVo) {
        techRiskModelVersionService.publish(publishVo);
        return new Result<>();
    }

    /** 查询模型历史版本。 */
    @PostMapping("/queryVersions")
    @ApiOperation("查询科技风险模型版本")
    public Result<List<TechRiskModelVersionVo>> queryVersions(@RequestBody @Valid TechRiskModelIdVo idVo) {
        return new Result<>(techRiskModelVersionService.queryVersions(idVo.getModelId()));
    }

    /** 分页查询模型历史版本，支持版本号和版本名称。 */
    @PostMapping("/queryVersionsPage")
    @ApiOperation("分页查询科技风险模型版本")
    public PageListResult<TechRiskModelVersionVo> queryVersionsPage(
        @RequestBody @Valid TechRiskModelVersionQueryVo queryVo) {
        return techRiskModelVersionService.queryVersionsPage(queryVo);
    }

    /** 查询历史版本完整只读配置。 */
    @PostMapping("/queryVersionDetail")
    @ApiOperation("查询科技风险模型历史版本完整配置")
    public Result<TechRiskModelVersionDetailVo> queryVersionDetail(
        @RequestBody @Valid TechRiskModelVersionDetailQueryVo queryVo) {
        return new Result<>(techRiskModelVersionService.queryVersionDetail(
            queryVo.getModelId(), queryVo.getVersionId()));
    }

    /** 基于历史版本复制新草稿。 */
    @PostMapping("/cloneDraft")
    @ApiOperation("复制科技风险模型草稿")
    public Result<String> cloneDraft(@RequestBody @Valid TechRiskModelDraftCloneVo cloneVo) {
        return new Result<>(techRiskModelVersionService.cloneDraft(cloneVo));
    }

    /** 激活已发布或已归档版本。 */
    @PostMapping("/activate")
    @ApiOperation("激活科技风险模型版本")
    public Result<Void> activate(@RequestBody @Valid TechRiskModelActivateVo activateVo) {
        techRiskModelVersionService.activate(activateVo);
        return new Result<>();
    }

    /** 查询模型变更日志。 */
    @PostMapping("/queryChangeLogs")
    @ApiOperation("查询科技风险模型变更日志")
    public Result<List<TechRiskModelChangeLogVo>> queryChangeLogs(@RequestBody @Valid TechRiskModelIdVo idVo) {
        return new Result<>(techRiskModelVersionService.queryChangeLogs(idVo.getModelId()));
    }
}
