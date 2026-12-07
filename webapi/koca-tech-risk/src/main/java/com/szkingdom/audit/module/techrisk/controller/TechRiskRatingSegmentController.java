/*
 * <p>文件名称: TechRiskRatingSegmentController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingSegmentVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingSegmentService;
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
@RestController("techRiskRatingSegmentController")
@RequestMapping("/techRisk/ratingSegment")
@Api(tags = "科技风险-评级分段")
public class TechRiskRatingSegmentController {

    @Resource
    private TechRiskRatingSegmentService segmentService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险评级分段")
    public Result<List<TechRiskRatingSegmentVo>> query(
        @RequestBody @Valid TechRiskRatingSegmentQueryVo queryVo) {
        return new Result<>(segmentService.query(queryVo));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险评级分段")
    public Result<String> add(@RequestBody @Valid TechRiskRatingSegmentAddVo addVo) {
        return new Result<>(segmentService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险评级分段")
    public Result<Void> modify(@RequestBody @Valid TechRiskRatingSegmentModifyVo modifyVo) {
        segmentService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险评级分段")
    public Result<Void> delete(@RequestBody @Valid TechRiskRatingSegmentDelVo delVo) {
        segmentService.remove(delVo);
        return new Result<>();
    }
}
