package com.szkingdom.module.safeManage;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInterceptor;
import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import com.szkingdom.module.safeManage.dao.*;
import com.szkingdom.module.safeManage.model.*;
import com.szkingdom.module.safeManage.service.AppSecurityPermissionService;
import com.szkingdom.module.safeManage.service.impl.AppSecurityServiceImpl;
import com.szkingdom.module.safeManage.util.*;
import com.szkingdom.module.safeManage.vo.request.*;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.BeanUtils;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppSecurityFilingMergeTest {
    private static final String SQL_ROOT = "src/main/java/com/szkingdom/module/safeManage/sql/";
    private final AppSecurityExcel excel = new AppSecurityExcel();

    @Test
    void mergeDeduplicatesPlatformsInDictionaryOrderWithoutChangingInput() {
        var android = row("测试", "Android");
        var merged = AppSecurityFilingMerger.merge(List.of(row("测试", "iOS"), android,
                row("测试", "其它"), row("测试", "Android"), row("测试", "小程序"), row("测试", "鸿蒙")));
        assertEquals(1, merged.size());
        assertEquals("Android/iOS/鸿蒙/小程序/其它", merged.get(0).getPlatform());
        assertEquals("定制平台", merged.get(0).getOther());
        assertEquals("Android", android.getPlatform());
        assertNull(android.getOther());
    }

    @Test
    void groupsOnlyByAppNameAndKeepsFirstAppearanceOrder() {
        var result = AppSecurityFilingMerger.merge(List.of(row("乙", "iOS"), row("甲", "Android"), row("乙", "Android")));
        assertEquals(List.of("乙", "甲"), result.stream().map(AppSecurityFiling::getAppName).toList());
        assertEquals("Android/iOS", result.get(0).getPlatform());
        assertEquals("Android", result.get(1).getPlatform());
    }

    @ParameterizedTest
    @ValueSource(strings = {"appCode", "org", "unifiedSocialCreditCode", "orgType", "regProvinceCity", "regCity",
            "bureau", "certified", "certNo", "publicStatus", "publicDate", "remark",
            "huaweiMarketDownload", "ipv6TrafficRatio", "detectionDate"})
    void everyNonPlatformBusinessFieldMustMatch(String field) {
        var changed = row("测试", "iOS");
        switch (field) {
            case "appCode" -> changed.setAppCode("APP-002");
            case "org" -> changed.setOrg("另一机构");
            case "unifiedSocialCreditCode" -> changed.setUnifiedSocialCreditCode("009876543210123456");
            case "orgType" -> changed.setOrgType("基金");
            case "regProvinceCity" -> changed.setRegProvinceCity("上海市");
            case "regCity" -> changed.setRegCity("上海市");
            case "bureau" -> changed.setBureau("上海证监局");
            case "certified" -> changed.setCertified("否");
            case "certNo" -> changed.setCertNo("证书002");
            case "publicStatus" -> changed.setPublicStatus("未公示");
            case "publicDate" -> changed.setPublicDate(LocalDate.of(2026, 10, 29));
            case "remark" -> changed.setRemark("不同备注");
            case "huaweiMarketDownload" -> changed.setHuaweiMarketDownload("是");
            case "ipv6TrafficRatio" -> changed.setIpv6TrafficRatio("25.5");
            case "detectionDate" -> changed.setDetectionDate(LocalDate.of(2025, 10, 21));
            default -> fail("未覆盖的字段");
        }
        var error = assertThrows(BizException.class, () -> AppSecurityFilingMerger.merge(List.of(row("测试", "Android"), changed)));
        assertEquals("测试APP存在业务字段不一致，请重新录入", error.getMessage());
    }

    @Test
    void identicalDuplicateRowsMergeButSamePlatformWithConflictingFieldsStillFails() {
        assertEquals(1, AppSecurityFilingMerger.merge(List.of(row("重复APP", "Android"), row("重复APP", "Android"))).size());
        var changed = row("重复APP", "Android"); changed.setRemark(null);
        var error = assertThrows(BizException.class, () -> AppSecurityFilingMerger.merge(List.of(row("重复APP", "Android"), changed)));
        assertEquals("重复APP存在业务字段不一致，请重新录入", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void otherDescriptionSurvivesRegardlessOfInputOrder(boolean otherFirst) {
        var other = row("测试", "其它");
        var android = row("测试", "Android");
        var result = AppSecurityFilingMerger.merge(otherFirst ? List.of(other, android, other) : List.of(android, other, other));
        assertEquals("Android/其它", result.get(0).getPlatform());
        assertEquals("定制平台", result.get(0).getOther());
        var different = row("测试", "其它"); different.setOther("另一平台");
        assertThrows(BizException.class, () -> AppSecurityFilingMerger.merge(List.of(android, other, different)));
    }

    @Test
    void missingPlatformDoesNotCreateExtraRowsAndAllMissingRemainsEmpty() {
        var missing = row("测试", null);
        assertEquals("iOS", AppSecurityFilingMerger.merge(List.of(missing, row("测试", "iOS"))).get(0).getPlatform());
        assertNull(AppSecurityFilingMerger.merge(List.of(missing, missing)).get(0).getPlatform());
    }

    @Test
    void normalizationAllowsFilingMultiSelectButLeavesCertificationSingleSelect() {
        var filing = row("测试", "其它/iOS/Android/Android"); filing.setOther("定制平台");
        AppSecurityValidation.filing(filing);
        assertEquals("Android/iOS/其它", filing.getPlatform());
        filing.setPlatform("Android/iOS");
        AppSecurityValidation.filing(filing);
        assertNull(filing.getOther());
        filing.setPlatform("Android/invalid");
        assertThrows(BizException.class, () -> AppSecurityValidation.filing(filing));
        var cert = new AppSecurityCertification(); cert.setAppName("认证App"); cert.setPlatform("Android/iOS");
        assertThrows(BizException.class, () -> AppSecurityValidation.certification(cert));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void serviceAndMapperSupportMergePaginationFilterEditExportAndReimport(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            var result = service.importFiling(file(List.of(row("测试", "iOS"), row("另一个", "鸿蒙"),
                    row("测试", "Android"), row("测试", "其它"), row("测试", "Android"))));
            assertEquals(2, result.getImportedCount());
            assertEquals(2, service.filingSummary().getTotal());
            var all = service.queryFiling(new AppSecurityFilingPageRequest());
            assertEquals(List.of("测试", "另一个"), all.stream().map(AppSecurityFiling::getAppName).toList());
            assertEquals(List.of(1, 2), all.stream().map(AppSecurityFiling::getSourceOrder).toList());
            String id = all.get(0).getId();
            assertEquals("Android/iOS/其它", service.filingDetail(id).getPlatform());
            try (var page = PageHelper.startPage(2, 1)) {
                assertEquals("另一个", service.queryFiling(new AppSecurityFilingPageRequest()).get(0).getAppName());
                assertEquals(2, page.getTotal());
            }
            for (String platform : List.of("Android", "iOS", "其它")) {
                var query = new AppSecurityFilingPageRequest(); query.setPlatform(platform);
                assertEquals(id, service.queryFiling(query).get(0).getId());
            }
            var notSubstring = new AppSecurityFilingPageRequest(); notSubstring.setPlatform("OS");
            assertTrue(session.getMapper(AppSecurityFilingDao.class).selectPage(notSubstring).isEmpty());
            var query = new AppSecurityFilingPageRequest(); query.setPlatform("iOS"); query.setPageNum(2); query.setPageSize(1);
            var exportedRows = excel.readFiling(upload(service.exportFiling(query).getContent()));
            assertEquals(List.of("Android", "iOS", "其它"), exportedRows.stream().map(AppSecurityFiling::getPlatform).toList());
            assertEquals("定制平台", exportedRows.get(2).getOther());
            assertEquals("001234567890123456", exportedRows.get(0).getUnifiedSocialCreditCode());
            var fullExport = service.exportFiling(new AppSecurityFilingPageRequest());
            assertEquals(4, excel.readFiling(upload(fullExport.getContent())).size());
            assertEquals(2, service.importFiling(upload(fullExport.getContent())).getImportedCount());
            var imported = service.queryFiling(new AppSecurityFilingPageRequest()).get(0);
            assertEquals("Android/iOS/其它", imported.getPlatform());
            var edit = edit(imported);
            edit.setPlatform("其它/Android/小程序/鸿蒙/iOS/Android"); edit.setOther("定制平台");
            service.updateFiling(edit);
            assertEquals("Android/iOS/鸿蒙/小程序/其它", service.filingDetail(imported.getId()).getPlatform());
            assertTrue(service.filingDetail(imported.getId()).getPlatform().length() > 20);
            edit.setPlatform("iOS/Android");
            service.updateFiling(edit);
            assertEquals("Android/iOS", service.filingDetail(imported.getId()).getPlatform());
            assertNull(service.filingDetail(imported.getId()).getOther());
            query.setPlatform("其它"); assertTrue(service.queryFiling(query).isEmpty());
            try (var book = new XSSFWorkbook(new ByteArrayInputStream(service.filingTemplate().getContent()))) {
                int column = AppSecurityConstants.FILING_HEADERS.indexOf("适用移动平台类型");
                var validation = book.getSheetAt(0).getDataValidations().stream()
                        .filter(rule -> rule.getRegions().getCellRangeAddress(0).getFirstColumn() == column).findFirst().orElseThrow();
                assertArrayEquals(AppSecurityConstants.PLATFORMS.toArray(String[]::new), validation.getValidationConstraint().getExplicitListValues());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void conflictRejectsWholeImportWithoutChangingOldRowsOrImportTime(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            service.importFiling(file(List.of(row("旧名单", "Android"))));
            var old = service.queryFiling(new AppSecurityFilingPageRequest()).get(0);
            var oldAt = service.filingSummary().getLastImportAt();
            for (String field : List.of("org", "other", "certNo")) {
                var first = row("冲突", "其它");
                var second = row("冲突", "其它");
                if (field.equals("org")) second.setOrg("另一机构");
                if (field.equals("other")) second.setOther("另一平台");
                if (field.equals("certNo")) {
                    first.setCertified("否"); second.setCertified("否"); second.setCertNo("另一证书");
                }
                var error = assertThrows(BizException.class, () -> service.importFiling(file(List.of(first, second))));
                assertEquals("冲突APP存在业务字段不一致，请重新录入", error.getMessage());
                assertEquals(old.getId(), service.queryFiling(new AppSecurityFilingPageRequest()).get(0).getId());
                assertEquals(oldAt, service.filingSummary().getLastImportAt());
                assertEquals(1, service.filingSummary().getTotal());
            }
            var first = row("无认证", "Android"); first.setCertified("否");
            var second = row("无认证", "iOS"); second.setCertified("否");
            service.importFiling(file(List.of(first, second)));
            assertNull(service.queryFiling(new AppSecurityFilingPageRequest()).get(0).getCertNo());
            service.importFiling(file(List.of(row("无平台", null), row("无平台", null))));
            var export = service.exportFiling(new AppSecurityFilingPageRequest());
            assertEquals(1, excel.readFiling(upload(export.getContent())).size());
            assertEquals(1, service.importFiling(upload(export.getContent())).getImportedCount());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void wideningMigrationKeepsLegacyRecordAndDoesNotChangeCertificationPlatform(String mode) throws Exception {
        try (var session = session(mode); var statement = session.getConnection().createStatement()) {
            var service = service(session);
            service.importFiling(file(List.of(row("旧名单", "Android"))));
            var old = service.queryFiling(new AppSecurityFilingPageRequest()).get(0);
            statement.execute("ALTER TABLE TSGZ_APP_FILING ALTER COLUMN PLATFORM VARCHAR(20)");
            statement.execute(Files.readString(Path.of(SQL_ROOT + "V1_0_1_20261028_160000__app_filing_platform_merge_" + suffix(mode) + ".sql")));
            assertEquals("Android", service.filingDetail(old.getId()).getPlatform());
            var edit = edit(old); edit.setPlatform("Android/iOS/鸿蒙/小程序/其它"); edit.setOther("定制平台");
            service.updateFiling(edit);
            assertEquals(edit.getPlatform(), service.filingDetail(old.getId()).getPlatform());
            try (var columns = session.getConnection().getMetaData().getColumns(null, null, "tsgz_app_certification", "platform")) {
                assertTrue(columns.next()); assertEquals(20, columns.getInt("COLUMN_SIZE"));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void detectionFieldsParticipateInImportMergeAndConflictsPreservePreviousDataset(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            var android = row("检测APP", "Android");
            android.setHuaweiMarketDownload("是"); android.setIpv6TrafficRatio("25.50");
            android.setDetectionDate(LocalDate.of(2025, 10, 21));
            var ios = row("检测APP", "iOS");
            ios.setHuaweiMarketDownload("是"); ios.setIpv6TrafficRatio("25.5");
            ios.setDetectionDate(android.getDetectionDate());
            assertEquals(1, service.importFiling(file(List.of(android, ios))).getImportedCount());
            var merged = service.queryFiling(new AppSecurityFilingPageRequest()).get(0);
            assertEquals("Android/iOS", merged.getPlatform());
            assertEquals("25.5", merged.getIpv6TrafficRatio());
            assertEquals("是", merged.getHuaweiMarketDownload());
            assertEquals(android.getDetectionDate(), merged.getDetectionDate());
            for (String field : List.of("huawei", "ratio", "date")) {
                ios.setHuaweiMarketDownload(field.equals("huawei") ? "否" : "是");
                ios.setIpv6TrafficRatio(field.equals("ratio") ? "30" : "25.5");
                ios.setDetectionDate(field.equals("date") ? LocalDate.of(2025, 10, 22) : android.getDetectionDate());
                var error = assertThrows(BizException.class, () -> service.importFiling(file(List.of(android, ios))));
                assertEquals("检测APP存在业务字段不一致，请重新录入", error.getMessage());
                assertEquals(merged, service.filingDetail(merged.getId()));
            }
        }
    }

    private AppSecurityFiling row(String name, String platform) {
        var row = new AppSecurityFiling(); row.setAppName(name); row.setAppCode("00123"); row.setOrg("测试机构");
        row.setUnifiedSocialCreditCode("001234567890123456"); row.setOrgType("证券");
        row.setRegProvinceCity("北京市"); row.setRegCity("北京市"); row.setBureau("北京证监局");
        row.setPlatform(platform); row.setOther("其它".equals(platform) ? "定制平台" : null);
        row.setCertified("是"); row.setCertNo("证书001"); row.setPublicStatus("已公示");
        row.setPublicDate(LocalDate.of(2026, 10, 28)); row.setRemark("相同备注");
        return row;
    }

    private AppSecurityFilingSaveRequest edit(AppSecurityFiling row) {
        var edit = new AppSecurityFilingSaveRequest(); BeanUtils.copyProperties(row, edit);
        edit.setPublicDate(row.getPublicDate() == null ? null : row.getPublicDate().toString());
        return edit;
    }

    private MockMultipartFile file(List<AppSecurityFiling> rows) {
        return upload(excel.exportFiling(rows, false).getContent());
    }

    private MockMultipartFile upload(byte[] bytes) {
        return new MockMultipartFile("file", "备案.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);
    }

    private String suffix(String mode) { return mode.equals("MySQL") ? "mysql" : "kingbase"; }

    private SqlSession session(String mode) throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:app_merge_" + UUID.randomUUID()
                + ";MODE=" + mode + ";DATABASE_TO_LOWER=TRUE", "sa", "");
        var config = new Configuration(new Environment("app-merge", new JdbcTransactionFactory(), source));
        config.addInterceptor(new PageInterceptor());
        for (String mapper : List.of("AppSecurityFilingDao", "AppSecurityDatasetDao")) {
            String resource = "mybatis/safeManage/" + mapper + ".xml";
            try (var stream = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
            }
        }
        var session = new SqlSessionFactoryBuilder().build(config).openSession(true);
        try (var statement = session.getConnection().createStatement()) {
            statement.execute(Files.readString(Path.of(SQL_ROOT + "V1_0_1_20261010_150000__app_security_" + suffix(mode) + ".sql")));
        }
        return session;
    }

    private AppSecurityServiceImpl service(SqlSession session) {
        var ids = mock(IdGenerator.class); var sequence = new AtomicInteger();
        when(ids.getId(anyString())).thenAnswer(call -> "id-" + sequence.incrementAndGet());
        return new AppSecurityServiceImpl(mock(AppSecurityNewsDao.class), session.getMapper(AppSecurityFilingDao.class),
                mock(AppSecurityCertificationDao.class), session.getMapper(AppSecurityDatasetDao.class),
                ids, mock(FileInfoService.class), excel, mock(AppSecurityPermissionService.class));
    }
}
