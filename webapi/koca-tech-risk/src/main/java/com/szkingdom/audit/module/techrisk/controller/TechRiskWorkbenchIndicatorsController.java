package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskWorkbenchIndicatorsVo;
import com.szkingdom.audit.module.techrisk.service.impl.TechRiskWorkbenchIndicatorsService;
import com.szkingdom.koca.core.protocol.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/techRisk/workbench")
@Api(tags = "工作台行业指标")
public class TechRiskWorkbenchIndicatorsController {
    private final TechRiskWorkbenchIndicatorsService service;
    public TechRiskWorkbenchIndicatorsController(TechRiskWorkbenchIndicatorsService service) { this.service = service; }
    @PostMapping("/indicators")
    @ApiOperation("最新批次ALL范围的真实行业指标卡")
    public Result<TechRiskWorkbenchIndicatorsVo> indicators() { return new Result<>(service.query()); }
}
