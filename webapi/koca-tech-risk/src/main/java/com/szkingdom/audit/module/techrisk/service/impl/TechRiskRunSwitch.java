/*
 * <p>文件名称: TechRiskRunSwitch.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import org.springframework.util.Assert;

/**
 * 跑批开关：互联网只读。
 *
 * <p>科技风险只在证联网跑批（12-16 确认）。互联网的指标明细落库是密文，本服务没有接解密，在互联网跑批或测试取数
 * 只会读到密文；互联网的跑批结果和模型配置由双网同步从证联网推过来。互联网配置 {@code techrisk.run.enabled=false}，
 * 提交执行、试跑、定时回调和指标取数测试直接拒绝。默认 true，证联网和开发环境不用配。</p>
 */
final class TechRiskRunSwitch {

    /** 配置项，注入写法：{@code @Value("${techrisk.run.enabled:true}")}。 */
    static final String PROPERTY = "techrisk.run.enabled";
    static final String MESSAGE = "当前环境不执行科技风险跑批和指标取数，结果从证联网同步";

    private TechRiskRunSwitch() {
    }

    /** 开关关闭时拒绝。 */
    static void check(boolean enabled) {
        Assert.isTrue(enabled, MESSAGE);
    }
}
