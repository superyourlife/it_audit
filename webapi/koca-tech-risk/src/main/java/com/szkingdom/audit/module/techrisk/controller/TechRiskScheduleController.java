/*
 * <p>文件名称: TechRiskScheduleController.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleFireVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleToggleVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScheduleVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskScheduleService;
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
/** 科技风险模型定时任务接口。 */
@RestController("techRiskScheduleController") @RequestMapping("/techRisk/schedule") @Validated @Api(tags="科技风险-定时任务")
public class TechRiskScheduleController {
    @Resource private TechRiskScheduleService service;
    /** 查询任务列表。 */ @PostMapping("/query") @ApiOperation("查询模型定时任务")
    public Result<List<TechRiskScheduleVo>> query(@RequestBody(required=false) TechRiskScheduleQueryVo vo){return new Result<>(service.query(vo));}
    /** 新增任务。 */ @PostMapping("/add") @ApiOperation("新增模型定时任务")
    public Result<String> add(@RequestBody @Valid TechRiskScheduleSaveVo vo){return new Result<>(service.add(vo));}
    /** 修改任务。 */ @PostMapping("/modify") @ApiOperation("修改模型定时任务")
    public Result<Void> modify(@RequestBody @Valid TechRiskScheduleModifyVo vo){service.modify(vo);return new Result<>();}
    /** 启停任务。 */ @PostMapping("/toggle") @ApiOperation("启停模型定时任务")
    public Result<Void> toggle(@RequestBody @Valid TechRiskScheduleToggleVo vo){service.toggle(vo);return new Result<>();}
    /**
     * KOCA 任务调度到点回调。
     *
     * <p>由 koca-job-schedule 按服务名调用，不带登录态；需在鉴权白名单中放行本路径，
     * 安全性由回调签名和服务端任务记录核对保证。返回消息会写入 KOCA 调度流水。</p>
     */
    @PostMapping("/fire") @ApiOperation("KOCA定时任务回调触发跑分")
    public Result<String> fire(@RequestBody TechRiskScheduleFireVo vo){
        String message=service.fire(vo);
        Result<String> result=new Result<>(message);
        result.setMsg(message);
        return result;
    }
    /** 将当前租户全部定时任务补登记到 KOCA，用于上线迁移或对账。 */
    @PostMapping("/syncJobs") @ApiOperation("同步模型定时任务到KOCA任务调度")
    public Result<String> syncJobs(){return new Result<>(service.syncJobs());}
}
