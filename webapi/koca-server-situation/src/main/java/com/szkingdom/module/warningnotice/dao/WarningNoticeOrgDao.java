package com.szkingdom.module.warningnotice.dao;

import com.szkingdom.module.warningnotice.model.WarningNoticeGroup;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.warningnotice.vo.request.GroupPageRequest;
import com.szkingdom.module.warningnotice.vo.request.OrgSearchRequest;
import com.szkingdom.module.warningnotice.vo.request.OrgUserQueryRequest;
import com.szkingdom.module.warningnotice.vo.response.GroupListVo;
import com.szkingdom.module.warningnotice.vo.response.OrgCompositionVo;
import com.szkingdom.module.warningnotice.vo.response.OrgUserVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WarningNoticeOrgDao {

    List<GroupListVo> selectGroupPage(GroupPageRequest request);

    List<OrgCompositionVo> selectGroupCompositions(@Param("groupIds") List<String> groupIds,
                                                   @Param("ownerNo") String ownerNo);

    WarningNoticeGroup selectGroup(@Param("groupId") String groupId,
                                   @Param("ownerNo") String ownerNo);

    int deleteGroup(@Param("groupId") String groupId,
                    @Param("ownerNo") String ownerNo);

    int deleteGroupOrgs(@Param("groupId") String groupId,
                        @Param("ownerNo") String ownerNo);

    int upsertGroupOrg(@Param("group") WarningNoticeGroup group,
                       @Param("org") WarningNoticeOrg org);

    List<WarningNoticeOrg> selectGroupOrgs(@Param("groupId") String groupId,
                                           @Param("ownerNo") String ownerNo);

    List<WarningNoticeOrg> searchOrg(OrgSearchRequest request);

    List<OrgUserVo> selectOrgUsers(OrgUserQueryRequest request);

    List<WarningNoticeOrg> searchOrgNonPage();
}
