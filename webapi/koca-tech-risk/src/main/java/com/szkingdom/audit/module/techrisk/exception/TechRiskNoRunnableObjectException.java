/*
 * <p>文件名称: TechRiskNoRunnableObjectException.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.exception;

/** 当前统一范围未解析到任何可运行对象时抛出的窄业务异常。 */
public class TechRiskNoRunnableObjectException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /** 创建无可运行对象异常。 */
    public TechRiskNoRunnableObjectException() {
        // 固定业务语义供手动入口展示，并供调度边界精确识别。
        super("当前范围内没有可运行对象");
    }
}
