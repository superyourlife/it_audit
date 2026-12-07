/*
 * <p>文件名称: TechRiskTimeStrategyService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;

import java.time.LocalDateTime;
import java.util.List;

public interface TechRiskTimeStrategyService {

    List<TechRiskTimeStrategyVo> query(TechRiskTimeStrategyQueryVo queryVo);

    TechRiskTimeStrategyVo queryById(String id);

    /**
     * 查询全局注册的动态时间策略处理 Bean，不按领域过滤。
     *
     * @return 可选处理 Bean 列表
     */
    List<TechRiskTimeStrategyHandlerVo> queryHandlers();

    /**
     * 按 Bean Code 运行动态时间策略，不校验领域。
     *
     * @param handlerCode Spring Bean Code
     * @param executionTime 执行时间
     * @return 动态计算的时间范围
     */
    TechRiskTimeRangeVo calculate(String handlerCode, LocalDateTime executionTime);

    String add(TechRiskTimeStrategyAddVo addVo);

    void modify(TechRiskTimeStrategyModifyVo modifyVo);

    void setDefault(String id);

    void remove(TechRiskTimeStrategyDelVo delVo);
}
