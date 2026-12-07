package com.szkingdom.module.workNotice.service;

import com.szkingdom.module.workNotice.vo.request.*;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeDetailVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeOrgVo;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkNoticeService {

    List<WorkNoticeListVo> queryRegulatorPage(WorkNoticePageRequest request);

    WorkNoticeDetailVo regulatorDetail(String noticeId);

    List<WorkNoticeOrgVo> queryRegulatorOrgPage(WorkNoticeOrgPageRequest request);

    String saveNotice(WorkNoticeSaveRequest request);

    void urge(WorkNoticeUrgeRequest request);

    int closeExpiredNotices(LocalDateTime now);

    List<WorkNoticeListVo> queryInstitutionPage(WorkNoticeInstitutionPageRequest request);

    WorkNoticeDetailVo institutionDetail(WorkNoticeDetailRequest request);

    void seal(WorkNoticeUrgeRequest request);

    int updateAuditStatus(LocalDateTime now);
}
