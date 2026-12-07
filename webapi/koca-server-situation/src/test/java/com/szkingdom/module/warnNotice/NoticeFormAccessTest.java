package com.szkingdom.module.warnNotice;

import com.alibaba.fastjson.JSON;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.auth.bean.*;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeServiceImpl;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.io.ByteArrayInputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NoticeFormAccessTest {
    final WarnNoticeDao dao=mock(WarnNoticeDao.class);
    final UserInfoService users=mock(UserInfoService.class);
    final WarnNoticeServiceImpl service=new WarnNoticeServiceImpl(dao,null,null,null,users,null);
    final AuthRole role=mock(AuthRole.class);
    final WarnNotice n=new WarnNotice();
    final WarnNoticeReceiptVo r=new WarnNoticeReceiptVo();
    MockedStatic<AuthContextHolder> auth;
    @BeforeEach void setup() {
        var principal=mock(TrustedPrincipal.class);
        when(principal.getAuthRoles()).thenReturn(Set.of(role)); when(principal.getUserNo()).thenReturn("u");
        when(users.userDetail("u")).thenReturn(Map.of("idIssAgcy","上海证监局"));
        auth=mockStatic(AuthContextHolder.class);auth.when(AuthContextHolder::getPrincipal).thenReturn(principal);
        n.setNoticeId("n"); n.setNoticeType("OTHER"); n.setCustomFormJson(JSON.toJSONString(NoticeFormTemplate.defaults()));
        n.setPublisherAgencyName("上海证监局"); n.setPublisherRoleType("证监局");
        r.setReceiptId("r");r.setNoticeId("n");r.setOrgCode("A");r.setOrgName("机构A");
        when(dao.selectNoticeById("n")).thenReturn(n); when(dao.selectReceiptByOrg("r")).thenReturn(r);
    }
    @AfterEach void close(){auth.close();}
    @Test void onlyPublisherRegulatorCanReviewAndDraftCannotBeAccessedByAnotherOrg(){
        NoticeFormAction req=new NoticeFormAction(); req.setReceiptId("r");req.setRevision(1);req.setDecision("PASS");
        when(role.getRoleName()).thenReturn("机构人员");
        assertThrows(BizException.class,()->service.applyFormAction(req,"REVIEW"));
        assertThrows(BizException.class,()->service.applyFormAction(req,"DRAFT"));
        when(role.getRoleName()).thenReturn("证监局");
        n.setPublisherAgencyName("北京证监局"); assertThrows(BizException.class,()->service.applyFormAction(req,"REVIEW"));
        verify(dao,never()).lockFormNotice(anyString());
        n.setPublisherAgencyName("上海证监局"); when(dao.lockFormNotice("n")).thenReturn("PUBLISHED");
        req.setDecision("REJECT");assertThrows(BizException.class,()->service.applyFormAction(req,"REVIEW"));
        req.setDecision("PASS");
        when(dao.writeForm(eq("r"),eq(1),eq("FORM_PASS"),isNull(),anyString(),anyString(),isNull())).thenReturn(1);
        service.applyFormAction(req,"REVIEW");
        verify(dao).completeForm("n");
    }

    @Test void dataQualityVisibilityUsesAuthenticatedRoleNumberAndRecipientOrganization() {
        n.setNoticeType("DATA_QUALITY");
        n.setCustomFormJson(null);
        var principal = AuthContextHolder.getPrincipal();
        when(principal.getOthers()).thenReturn(Map.of("orgInfo", Map.of("orgCode", "A")));
        var detail = new WarnNoticeIdDto();
        detail.setReceiptId("r");
        detail.setOrgCode("A");
        var query = new WarnNoticePageDto();
        query.setOrgCode("A");
        for (String general : List.of("20260713", "10005")) {
            when(role.getRoleNo()).thenReturn(general);
            query.setDataQualityAllowed(true);
            service.queryInstitutionPage(query);
            assertFalse(query.isDataQualityAllowed());
            assertThrows(BizException.class, () -> service.institutionDetail(detail));
        }
        verify(dao, never()).markRead(anyString());
        for (String operations : List.of("20260714", "10006")) {
            when(role.getRoleNo()).thenReturn(operations);
            service.queryInstitutionPage(query);
            assertTrue(query.isDataQualityAllowed());
            assertEquals("A", query.getFormOwnerOrg());
            assertEquals(n, service.institutionDetail(detail).getNotice());
        }
        r.setOrgCode("B");
        detail.setOrgCode("B");
        assertThrows(BizException.class, () -> service.institutionDetail(detail));
        verify(dao, times(2)).markRead("r");
    }

    @Test void workbookContainsAllRecipientsAndOnlyFormalRows() throws Exception {
        when(role.getRoleName()).thenReturn("证监局");
        r.setFeedbackStatus("FORM_RETURN"); r.setCustomRowsJson(JSON.toJSONString(List.of(Map.of("f1","第一条"),Map.of("f1","第二条"))));
        var missing=new WarnNoticeReceiptVo(); missing.setOrgName("未填机构");missing.setFeedbackStatus("PENDING");
        when(dao.selectReceiptsForExport("n",null)).thenReturn(List.of(r,missing));
        var req=new WarnNoticeIdDto();req.setNoticeId("n");req.setIsForWard("0");
        var download=service.exportRegulatorDetail(req);
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(download.getContent()))){
            assertEquals(2,book.getNumberOfSheets());
            var sheet=book.getSheet("机构反馈记录");assertEquals(3,sheet.getLastRowNum());
            assertEquals("项目名称",sheet.getRow(0).getCell(5).getStringCellValue());
            assertEquals("第二条",sheet.getRow(2).getCell(5).getStringCellValue());
            assertEquals("未填机构",sheet.getRow(3).getCell(0).getStringCellValue());
            assertEquals("",sheet.getRow(3).getCell(5).getStringCellValue());
        }
        verify(dao,never()).formDraft(anyString());
    }
}
