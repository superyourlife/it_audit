/*
 * <p>文件名称: TechRiskObjectController.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.controller;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectSyncHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectSyncResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectService;
import com.szkingdom.koca.core.protocol.PageListResult;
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
@RestController("techRiskObjectController")
@RequestMapping("/techRisk/object")
@Api(tags = "科技风险-对象")
public class TechRiskObjectController {

    @Resource(name = "techRiskObjectService")
    private TechRiskObjectService objectService;

    @PostMapping("/query")
    @ApiOperation("查询科技风险对象")
    public Result<List<TechRiskObjectVo>> query(
        @RequestBody(required = false) @Valid TechRiskObjectQueryVo queryVo) {
        return new Result<>(objectService.query(queryVo));
    }

    /**
     * 分页查询科技风险对象。
     *
     * @param queryVo 分页和筛选条件
     * @return 当前页对象及总数
     */
    @PostMapping("/queryPage")
    @ApiOperation("分页查询科技风险对象")
    public PageListResult<TechRiskObjectVo> queryPage(
        @RequestBody @Valid TechRiskObjectPageQueryVo queryVo) {
        // 第一步：接收并校验分页筛选条件。
        // 第二步：调用服务执行数据库分页查询。
        return objectService.queryPage(queryVo);
    }

    @PostMapping("/queryById")
    @ApiOperation("按主键查询科技风险对象")
    public Result<TechRiskObjectVo> queryById(@RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(objectService.queryById(idVo.getId()));
    }

    @PostMapping("/add")
    @ApiOperation("新增科技风险对象")
    public Result<String> add(@RequestBody @Valid TechRiskObjectAddVo addVo) {
        return new Result<>(objectService.add(addVo));
    }

    @PostMapping("/modify")
    @ApiOperation("修改科技风险对象")
    public Result<Void> modify(@RequestBody @Valid TechRiskObjectModifyVo modifyVo) {
        objectService.modify(modifyVo);
        return new Result<>();
    }

    @PostMapping("/delete")
    @ApiOperation("删除科技风险对象")
    public Result<Void> delete(@RequestBody @Valid TechRiskObjectDelVo delVo) {
        objectService.remove(delVo);
        return new Result<>();
    }

    @PostMapping("/querySyncHandlers")
    @ApiOperation("查询领域可用对象同步处理类")
    public Result<List<TechRiskObjectSyncHandlerVo>> querySyncHandlers(
        @RequestBody @Valid TechRiskIdVo idVo) {
        return new Result<>(objectService.querySyncHandlers(idVo.getId()));
    }

    @PostMapping("/sync")
    @ApiOperation("增量同步科技风险对象")
    public Result<TechRiskObjectSyncResultVo> sync(
        @RequestBody @Valid TechRiskObjectSyncVo syncVo) {
        return new Result<>(objectService.sync(syncVo));
    }
}
