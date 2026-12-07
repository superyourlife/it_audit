package com.szkingdom.module.safeManage.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDepartmentPageRequest extends PageParam {
    private String keyword;
    // SECURITY / STANDARD / UNASSIGNED（未关联），为空时查询全部用户。
    private String departmentCode;
}
