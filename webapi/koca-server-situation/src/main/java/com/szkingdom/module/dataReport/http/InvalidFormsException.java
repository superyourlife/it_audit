package com.szkingdom.module.dataReport.http;

import com.szkingdom.module.dataReport.http.vo.HttpReport.Problem;
import lombok.Getter;

import java.util.List;

/** 事务回滚后由 HTTP 入口返回可定位的整批预检错误。 */
@Getter
public class InvalidFormsException extends RuntimeException {
    private final List<Problem> errors;

    public InvalidFormsException(List<Problem> errors) {
        super(errors.get(0).message());
        this.errors = List.copyOf(errors);
    }
}
