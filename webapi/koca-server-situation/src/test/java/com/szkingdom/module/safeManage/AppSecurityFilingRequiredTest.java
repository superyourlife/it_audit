package com.szkingdom.module.safeManage;

import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.safeManage.dao.AppSecurityCertificationDao;
import com.szkingdom.module.safeManage.dao.AppSecurityDatasetDao;
import com.szkingdom.module.safeManage.dao.AppSecurityFilingDao;
import com.szkingdom.module.safeManage.dao.AppSecurityNewsDao;
import com.szkingdom.module.safeManage.model.AppSecurityCertification;
import com.szkingdom.module.safeManage.model.AppSecurityFiling;
import com.szkingdom.module.safeManage.service.AppSecurityPermissionService;
import com.szkingdom.module.safeManage.service.impl.AppSecurityServiceImpl;
import com.szkingdom.module.safeManage.util.AppSecurityExcel;
import com.szkingdom.module.safeManage.util.AppSecurityValidation;
import com.szkingdom.module.safeManage.vo.request.AppSecurityFilingSaveRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class AppSecurityFilingRequiredTest {
    private final AppSecurityNewsDao news = mock(AppSecurityNewsDao.class);
    private final AppSecurityFilingDao filing = mock(AppSecurityFilingDao.class);
    private final AppSecurityCertificationDao certification = mock(AppSecurityCertificationDao.class);
    private final AppSecurityDatasetDao dataset = mock(AppSecurityDatasetDao.class);
    private final IdGenerator ids = mock(IdGenerator.class);
    private final FileInfoService files = mock(FileInfoService.class);
    private final AppSecurityPermissionService permissions = mock(AppSecurityPermissionService.class);
    private final AppSecurityExcel excel = new AppSecurityExcel();
    private final AppSecurityServiceImpl service = new AppSecurityServiceImpl(
            news, filing, certification, dataset, ids, files, excel, permissions);

    static Stream<Arguments> missingValues() {
        return Stream.of("org", "unifiedSocialCreditCode").flatMap(field ->
                Stream.of(null, "", "   ").map(value -> Arguments.of(field, value,
                        field.equals("org") ? "机构名称" : "统一社会信用代码")));
    }

    @ParameterizedTest
    @MethodSource("missingValues")
    void editsRejectMissingValuesBeforeAnyDatabaseAccess(String field, String value, String label) {
        var request = new AppSecurityFilingSaveRequest();
        request.setId("existing");
        request.setAppName("备案App");
        request.setOrg(field.equals("org") ? value : "机构名称");
        request.setUnifiedSocialCreditCode(field.equals("unifiedSocialCreditCode") ? value : "001234567890123456");
        var error = assertThrows(BizException.class, () -> service.updateFiling(request));
        assertEquals(label + "不能为空", error.getMessage());
        verifyNoInteractions(news, filing, certification, dataset, ids, files);
    }

    @ParameterizedTest
    @MethodSource("missingValues")
    void invalidImportRowRejectsWholeFileWithoutDeletingExistingData(String field, String value, String label) {
        var good = validRow();
        var bad = validRow();
        if (field.equals("org")) bad.setOrg(value);
        else bad.setUnifiedSocialCreditCode(value);
        byte[] bytes = excel.exportFiling(List.of(good, bad), false).getContent();
        var upload = new MockMultipartFile("file", "备案.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);
        var error = assertThrows(BizException.class, () -> service.importFiling(upload));
        assertTrue(error.getMessage().contains(label + "不能为空"), error.getMessage());
        verifyNoInteractions(news, filing, certification, dataset, ids, files);
    }

    @Test
    void validImportStillParsesAndCertificationOrganizationRemainsOptional() {
        var row = validRow();
        byte[] bytes = excel.exportFiling(List.of(row), false).getContent();
        var upload = new MockMultipartFile("file", "备案.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);
        var imported = excel.readFiling(upload).get(0);
        assertEquals(row.getOrg(), imported.getOrg());
        assertEquals(row.getUnifiedSocialCreditCode(), imported.getUnifiedSocialCreditCode());
        var cert = new AppSecurityCertification();
        cert.setAppName("认证App");
        assertDoesNotThrow(() -> AppSecurityValidation.certification(cert));
    }

    private AppSecurityFiling validRow() {
        var row = new AppSecurityFiling();
        row.setAppName("备案App");
        row.setOrg("机构名称");
        row.setUnifiedSocialCreditCode("001234567890123456");
        return row;
    }
}
