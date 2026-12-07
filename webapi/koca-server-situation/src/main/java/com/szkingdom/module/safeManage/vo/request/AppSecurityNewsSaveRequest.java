package com.szkingdom.module.safeManage.vo.request;

import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "资讯新增或编辑")
public class AppSecurityNewsSaveRequest {
    @Schema(description = "编辑时必填的记录ID")
    private String id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "发布日期")
    private String date;

    @Schema(description = "富文本编辑器输出的正文HTML原文，不做HTML转义或标签剥离")
    private String content;

    @Schema(description = "已经上传至文件服务的附件；编辑时提交完整附件列表")
    private List<AppSecurityAttachment> attachments;

}
