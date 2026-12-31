package com.szkingdom.module.warnNotice.controller;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.warnNotice.dto.HuaqingNoticeDto;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 开放给华清调用的接口，每调用一次新建一条中证技术的草稿。
 *
 * <p>不校验登录和调用方身份，只有这一个地址可以加免登录白名单，能访问的来源靠网关或 nginx 限制。
 * 错误在这里直接转成固定格式，不走平台的统一异常返回，便于对方判断。</p>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "预警通报-华清推送", description = "开放给华清调用，生成通报草稿")
public class HuaqingNoticeController {

    private final WarnNoticeFlow flow;

    /** code 为 0 表示成功；noticeNo 只在成功时有值。 */
    public record Reply(String code, String message, String noticeNo) {}

    @PostMapping("/api/warn-notice/huaqing/push")
    @Operation(summary = "推送预警信息，保存为草稿")
    public Reply push(@RequestBody HuaqingNoticeDto request) {
        String noticeNo = flow.receiveHuaqing(request).getNoticeNo();
        log.info("收到华清推送，已生成草稿 {}", noticeNo);
        return new Reply("0", "成功", noticeNo);
    }

    @ExceptionHandler(BizException.class)
    public ResponseEntity<Reply> invalid(BizException e) {
        return fail(400, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Reply> unreadable(HttpMessageNotReadableException e) {
        return fail(400, "请求体不是有效的 JSON");
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Reply> error(RuntimeException e) {
        log.error("处理华清推送失败", e);
        return fail(500, "系统内部错误");
    }

    private static ResponseEntity<Reply> fail(int status, String message) {
        return ResponseEntity.status(status).body(new Reply(String.valueOf(status), message, null));
    }
}
