package com.szkingdom.module.dataReport.validator;

/**
 * 指标值校验器
 */
public interface IndicatorValidatable {
    /**
     * 指标值校验，保存时只校验数据格式，提交审核时校验必填
     *
     * @param type 类型：save-保存，submit-提交审核
     */
    void validate(String type, String BizType);
}