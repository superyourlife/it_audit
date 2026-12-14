package com.szkingdom.module.dataReport.validator;

import com.szkingdom.koca.core.exception.BizException;

import java.util.ArrayList;
import java.util.List;

/** 复用表单 DTO 的校验规则，支持在 Excel 预检时一次收集多个字段错误。 */
public final class ReportFieldValidation {
    private static final ThreadLocal<List<Failure>> COLLECTING = new ThreadLocal<>();

    /** 保留提交规则中的字段名称及错误原因，供导入预检定位。 */
    public record Failure(String field, String message) {}

    /** 在预检中登记字段错误，在线提交等其他场景直接抛出业务异常。 */
    public static void reject(String field, String message) {
        List<Failure> failures = COLLECTING.get();
        if (failures == null) throw new BizException("200001", message);
        failures.add(new Failure(field, message));
    }

    /** 在本次校验调用中收集并去重字段问题，结束时释放线程内的收集状态。 */
    public static List<Failure> collect(Runnable validator) {
        List<Failure> failures = new ArrayList<>();
        COLLECTING.set(failures);
        try {
            validator.run();
        } catch (BizException e) {
            failures.add(new Failure(null, e.getMessage()));
        } finally {
            COLLECTING.remove();
        }
        return failures.stream().distinct().toList();
    }

    private ReportFieldValidation() {}
}

