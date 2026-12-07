package com.szkingdom.module.safeManage.vo.response;

import com.szkingdom.module.safeManage.model.AppSecurityAttachment;
import com.szkingdom.module.safeManage.model.AppSecurityNews;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppSecurityNewsDetail extends AppSecurityNews {
    private List<AppSecurityAttachment> attachments;
}
