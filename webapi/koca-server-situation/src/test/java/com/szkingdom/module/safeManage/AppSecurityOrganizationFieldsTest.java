package com.szkingdom.module.safeManage;

import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import com.szkingdom.module.safeManage.dao.*;
import com.szkingdom.module.safeManage.service.AppSecurityPermissionService;
import com.szkingdom.module.safeManage.service.impl.AppSecurityServiceImpl;
import com.szkingdom.module.safeManage.util.AppSecurityExcel;
import com.szkingdom.module.safeManage.vo.request.*;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.*;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.BeanUtils;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 真实业务服务/Excel/Mapper；H2兼容模式不代表真实MySQL/Kingbase联调。 */
class AppSecurityOrganizationFieldsTest {
    private static final String SQL_ROOT = "src/main/java/com/szkingdom/module/safeManage/sql/";
    private final AppSecurityExcel excel = new AppSecurityExcel();

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void appCodeRoundTripsAcrossBothDatasetsAndCanBeCleared(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            String code = "00123456789012345678901234567890";
            service.importFiling(appCodeFile(service.filingTemplate(), code));
            service.importCertification(appCodeFile(service.certificationTemplate(), code));
            var filingQuery = new AppSecurityFilingPageRequest();
            var certQuery = new AppSecurityCertificationPageRequest();
            for (var row : service.queryFiling(filingQuery))
                assertEquals(code, service.filingDetail(row.getId()).getAppCode());
            for (var row : service.queryCertification(certQuery))
                assertEquals(code, service.certificationDetail(row.getId()).getAppCode());
            assertEquals(code, excel.readFiling(upload(service.exportFiling(filingQuery).getContent())).get(0).getAppCode());
            assertEquals(code, excel.readCertification(upload(service.exportCertification(certQuery).getContent())).get(0).getAppCode());
            var filingEdit = new AppSecurityFilingSaveRequest();
            BeanUtils.copyProperties(service.queryFiling(filingQuery).get(0), filingEdit);
            filingEdit.setAppCode("APP-F-001");
            service.updateFiling(filingEdit);
            var certEdit = new AppSecurityCertificationSaveRequest();
            BeanUtils.copyProperties(service.queryCertification(certQuery).get(0), certEdit);
            certEdit.setAppCode("APP-C-001");
            service.updateCertification(certEdit);
            service.importFiling(upload(service.exportFiling(filingQuery).getContent()));
            service.importCertification(upload(service.exportCertification(certQuery).getContent()));
            assertEquals("APP-F-001", service.queryFiling(filingQuery).get(0).getAppCode());
            assertEquals("APP-C-001", service.queryCertification(certQuery).get(0).getAppCode());
            filingEdit.setId(service.queryFiling(filingQuery).get(0).getId());
            certEdit.setId(service.queryCertification(certQuery).get(0).getId());
            filingEdit.setAppCode(" "); certEdit.setAppCode("");
            service.updateFiling(filingEdit); service.updateCertification(certEdit);
            assertNull(service.filingDetail(filingEdit.getId()).getAppCode());
            assertNull(service.certificationDetail(certEdit.getId()).getAppCode());
            service.importFiling(appCodeFile(service.filingTemplate(), ""));
            service.importCertification(appCodeFile(service.certificationTemplate(), ""));
            assertNull(service.queryFiling(filingQuery).get(0).getAppCode());
            assertNull(service.queryCertification(certQuery).get(0).getAppCode());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void appCodeMigrationRetainsLegacyRecordsInBothTables(String mode) throws Exception {
        try (var session = session(mode); var statement = session.getConnection().createStatement()) {
            for (String table : List.of("TSGZ_APP_FILING", "TSGZ_APP_CERTIFICATION")) {
                statement.execute("ALTER TABLE " + table + " DROP COLUMN APP_CODE");
                statement.execute("INSERT INTO " + table + " (ID, APP_NAME, CREATED_AT, UPDATED_AT, SOURCE_ORDER)"
                        + " VALUES ('legacy','历史APP',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,1)");
            }
            statement.execute(Files.readString(Path.of(SQL_ROOT
                    + "V1_0_1_20261124_150000__app_code_" + suffix(mode) + ".sql")));
            var service = service(session);
            assertEquals("历史APP", service.filingDetail("legacy").getAppName());
            assertNull(service.filingDetail("legacy").getAppCode());
            assertEquals("历史APP", service.certificationDetail("legacy").getAppName());
            assertNull(service.certificationDetail("legacy").getAppCode());
        }
    }

    private MockMultipartFile appCodeFile(DocUtil.DownloadFile template, String code) throws Exception {
        try (var book = new XSSFWorkbook(populate(template, "证券", "北京证监局").getInputStream());
             var output = new ByteArrayOutputStream()) {
            var sheet = book.getSheetAt(0);
            int column = -1;
            for (var header : sheet.getRow(1))
                if ("APP编码".equals(header.getStringCellValue())) column = header.getColumnIndex();
            assertTrue(column > 0);
            assertEquals("@", sheet.getColumnStyle(column).getDataFormatString());
            for (int index = 2; index <= sheet.getLastRowNum(); index++)
                sheet.getRow(index).createCell(column).setCellValue(code);
            book.write(output);
            return upload(output.toByteArray());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void filingDetectionFieldsTemplateImportDetailEditExportAndClear(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            var template = service.filingTemplate();
            try (var book = new XSSFWorkbook(new ByteArrayInputStream(template.getContent()))) {
                var sheet = book.getSheetAt(0);
                int column = AppSecurityConstants.FILING_HEADERS.indexOf("支持华为手机应用市场下载");
                var dropdown = sheet.getDataValidations().stream().filter(rule ->
                        rule.getRegions().getCellRangeAddress(0).getFirstColumn() == column).findFirst().orElseThrow();
                assertEquals(List.of("是", "否"), Arrays.asList(dropdown.getValidationConstraint().getExplicitListValues()));
                assertTrue(dropdown.getEmptyCellAllowed());
                assertTrue(sheet.getColumnStyle(AppSecurityConstants.FILING_HEADERS.indexOf("检测时间"))
                        .getDataFormatString().contains("年"));
            }
            var populated = populate(template, "证券", "北京证监局");
            service.importFiling(detectionFields(populated, "是", "25.50", "2025年10月21日"));
            var query = new AppSecurityFilingPageRequest();
            var records = service.queryFiling(query);
            for (var record : records) {
                var detail = service.filingDetail(record.getId());
                assertEquals("是", detail.getHuaweiMarketDownload());
                assertEquals("25.5", detail.getIpv6TrafficRatio());
                assertEquals(java.time.LocalDate.of(2025, 10, 21), detail.getDetectionDate());
            }
            var detail = records.get(0);
            var edit = new AppSecurityFilingSaveRequest();
            BeanUtils.copyProperties(detail, edit);
            edit.setHuaweiMarketDownload("否");
            edit.setIpv6TrafficRatio("100");
            edit.setDetectionDate("2025-12-31");
            service.updateFiling(edit);
            var exported = excel.readFiling(upload(service.exportFiling(query).getContent()));
            assertEquals("否", exported.get(0).getHuaweiMarketDownload());
            assertEquals("100", exported.get(0).getIpv6TrafficRatio());
            assertEquals(java.time.LocalDate.of(2025, 12, 31), exported.get(0).getDetectionDate());
            service.importFiling(upload(service.exportFiling(query).getContent()));
            assertEquals("100", service.queryFiling(query).get(0).getIpv6TrafficRatio());
            edit.setId(service.queryFiling(query).get(0).getId());
            edit.setHuaweiMarketDownload(""); edit.setIpv6TrafficRatio(" "); edit.setDetectionDate("");
            service.updateFiling(edit);
            var cleared = service.filingDetail(edit.getId());
            assertNull(cleared.getHuaweiMarketDownload());
            assertNull(cleared.getIpv6TrafficRatio());
            assertNull(cleared.getDetectionDate());
            service.importFiling(detectionFields(populated, "", "0", ""));
            assertEquals("0", service.queryFiling(query).get(0).getIpv6TrafficRatio());
            service.importFiling(populated);
            assertNull(service.queryFiling(query).get(0).getIpv6TrafficRatio());
            var old = service.queryFiling(query).get(0);
            var importedAt = service.filingSummary().getLastImportAt();
            for (var invalid : List.of(
                    detectionFields(populated, "其它", "25.5", "2025-10-21"),
                    detectionFields(populated, "是", "101", "2025-10-21"),
                    detectionFields(populated, "是", "-1", "2025-10-21"),
                    detectionFields(populated, "是", "25%", "2025-10-21"),
                    detectionFields(populated, "是", "文本", "2025-10-21"),
                    detectionFields(populated, "是", "25.5", "2025-02-30"))) {
                assertThrows(BizException.class, () -> service.importFiling(invalid));
                assertEquals(old.getId(), service.queryFiling(query).get(0).getId());
                assertEquals(importedAt, service.filingSummary().getLastImportAt());
            }
            edit.setId(old.getId()); edit.setIpv6TrafficRatio("101");
            assertThrows(BizException.class, () -> service.updateFiling(edit));
            assertNull(service.filingDetail(old.getId()).getIpv6TrafficRatio());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void filingDetectionMigrationPreservesLegacyRecords(String mode) throws Exception {
        try (var session = session(mode); var statement = session.getConnection().createStatement()) {
            for (String column : List.of("HUAWEI_MARKET_DOWNLOAD", "IPV6_TRAFFIC_RATIO", "DETECTION_DATE"))
                statement.execute("ALTER TABLE TSGZ_APP_FILING DROP COLUMN " + column);
            statement.execute("INSERT INTO TSGZ_APP_FILING (ID, APP_NAME, CREATED_AT, UPDATED_AT, SOURCE_ORDER)"
                    + " VALUES ('legacy','历史备案',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,1)");
            statement.execute(Files.readString(Path.of(SQL_ROOT
                    + "V1_0_1_20261102_150000__app_filing_detection_" + suffix(mode) + ".sql")));
            var row = service(session).filingDetail("legacy");
            assertEquals("历史备案", row.getAppName());
            assertNull(row.getHuaweiMarketDownload()); assertNull(row.getIpv6TrafficRatio()); assertNull(row.getDetectionDate());
        }
    }

    private MockMultipartFile detectionFields(MockMultipartFile original, String huawei, String ratio, String date) throws Exception {
        try (var book = new XSSFWorkbook(original.getInputStream()); var output = new ByteArrayOutputStream()) {
            var sheet = book.getSheetAt(0);
            for (int index = 2; index <= sheet.getLastRowNum(); index++) {
                var row = sheet.getRow(index);
                row.createCell(AppSecurityConstants.FILING_HEADERS.indexOf("支持华为手机应用市场下载")).setCellValue(huawei);
                row.createCell(AppSecurityConstants.FILING_HEADERS.indexOf("检测支持IPV6访问的应用流量占比")).setCellValue(ratio);
                var cell = row.createCell(AppSecurityConstants.FILING_HEADERS.indexOf("检测时间"));
                if (index == 2 && "2025年10月21日".equals(date)) {
                    cell.setCellValue(java.sql.Date.valueOf("2025-10-21"));
                    cell.setCellStyle(sheet.getColumnStyle(cell.getColumnIndex()));
                } else cell.setCellValue(date);
            }
            book.write(output);
            return upload(output.toByteArray());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void bureauOptionsComeFromEachImportedDatasetAndFollowEditDeleteAndReplacement(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            assertTrue(service.filingBureaus().isEmpty());
            assertTrue(service.certificationBureaus().isEmpty());
            String filingBureau = "浙局（备案手填）";
            String certBureau = "浙江监管分局（认证手填）";
            service.importFiling(populate(service.filingTemplate(), "期货", filingBureau));
            service.importCertification(populate(service.certificationTemplate(), "期货", certBureau));
            assertEquals(java.util.Set.of(filingBureau, "上海证监局"), new java.util.HashSet<>(service.filingBureaus()));
            assertEquals(java.util.Set.of(certBureau, "上海证监局"), new java.util.HashSet<>(service.certificationBureaus()));
            var fq = new AppSecurityFilingPageRequest(); fq.setBureau(filingBureau);
            var cq = new AppSecurityCertificationPageRequest(); cq.setBureau(certBureau);
            var filing = service.queryFiling(fq).get(0);
            var cert = service.queryCertification(cq).get(0);
            assertEquals(filingBureau, excel.readFiling(upload(service.exportFiling(fq).getContent())).get(0).getBureau());
            assertEquals(certBureau, excel.readCertification(upload(service.exportCertification(cq).getContent())).get(0).getBureau());

            var filingEdit = new AppSecurityFilingSaveRequest(); BeanUtils.copyProperties(filing, filingEdit);
            filingEdit.setBureau("备案更新局"); service.updateFiling(filingEdit);
            assertFalse(service.filingBureaus().contains(filingBureau));
            assertTrue(service.filingBureaus().contains("备案更新局"));
            var certEdit = new AppSecurityCertificationSaveRequest(); BeanUtils.copyProperties(cert, certEdit);
            certEdit.setBureau("认证更新局"); service.updateCertification(certEdit);
            assertFalse(service.certificationBureaus().contains(certBureau));
            assertTrue(service.certificationBureaus().contains("认证更新局"));
            service.deleteFiling(filing.getId());
            assertEquals(List.of("上海证监局"), service.filingBureaus());
            assertTrue(service.certificationBureaus().contains("认证更新局"));
            service.deleteCertification(cert.getId());
            assertEquals(List.of("上海证监局"), service.certificationBureaus());
            service.importFiling(populate(service.filingTemplate(), "基金", "备案重导局"));
            assertTrue(service.filingBureaus().contains("备案重导局"));
            assertFalse(service.filingBureaus().contains("备案更新局"));
            assertEquals(List.of("上海证监局"), service.certificationBureaus());
            service.importCertification(populate(service.certificationTemplate(), "基金", "认证重导局"));
            assertTrue(service.certificationBureaus().contains("认证重导局"));
            assertFalse(service.certificationBureaus().contains("认证更新局"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void bureauOptionsExcludeBlanksAndDeletedRowsDeduplicateAndDoNotStopAtFifty(String mode) throws Exception {
        try (var session = session(mode)) {
            for (String table : List.of("TSGZ_APP_FILING", "TSGZ_APP_CERTIFICATION")) {
                try (var insert = session.getConnection().prepareStatement("INSERT INTO " + table
                        + " (ID, APP_NAME, BUREAU, CREATED_AT, UPDATED_AT, SOURCE_ORDER, DELETED_FLAG)"
                        + " VALUES (?, '测试', ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, ?)")) {
                    for (int i = 0; i < 65; i++) {
                        insert.setString(1, "row-" + i);
                        insert.setString(2, i < 60 ? "业务手填局-" + i : switch (i) {
                            case 60 -> "业务手填局-0";
                            case 61 -> null;
                            case 62 -> "";
                            case 63 -> "   ";
                            default -> "已删除局";
                        });
                        insert.setString(3, i == 64 ? "Y" : "N");
                        insert.executeUpdate();
                    }
                }
            }
            var service = service(session);
            for (var options : List.of(service.filingBureaus(), service.certificationBureaus())) {
                assertEquals(60, options.size());
                assertEquals(60, new java.util.HashSet<>(options).size());
                assertTrue(options.contains("业务手填局-59"));
                assertFalse(options.contains("已删除局"));
                assertTrue(options.stream().noneMatch(String::isBlank));
                assertEquals(options.stream().sorted().toList(), options);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void bureauReadEndpointsRequireLoginBeforeReadingEitherTable(boolean filing) {
        var permissions = mock(AppSecurityPermissionService.class);
        doThrow(new BizException("200001", "未登录")).when(permissions).requireLogin();
        var filingDao = mock(AppSecurityFilingDao.class);
        var certDao = mock(AppSecurityCertificationDao.class);
        var service = new AppSecurityServiceImpl(mock(AppSecurityNewsDao.class), filingDao, certDao,
                mock(AppSecurityDatasetDao.class), mock(IdGenerator.class), mock(FileInfoService.class), excel, permissions);
        assertThrows(BizException.class, () -> {
            if (filing) service.filingBureaus(); else service.certificationBureaus();
        });
        verify(permissions).requireLogin();
        verifyNoInteractions(filingDao, certDao);
    }

    static Stream<Arguments> typesAndModes() {
        return Stream.of("MySQL", "PostgreSQL").flatMap(mode ->
                AppSecurityConstants.ORG_TYPES.stream().map(type -> Arguments.of(mode, type)));
    }

    @ParameterizedTest
    @MethodSource("typesAndModes")
    void templateImportFilterDetailEditAndExportPreserveBothFields(String mode, String type) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            assertEquals(List.of("证券", "基金", "期货", "会管单位"), service.dict().get("orgTypes"));
            service.importFiling(populate(service.filingTemplate(), type, "北京证监局"));
            service.importCertification(populate(service.certificationTemplate(), type, "北京证监局"));
            var filingQuery = new AppSecurityFilingPageRequest();
            filingQuery.setOrgType(type);
            filingQuery.setBureau("北京");
            var filings = service.queryFiling(filingQuery);
            assertEquals(1, filings.size());
            var filing = service.filingDetail(filings.get(0).getId());
            assertEquals(type, filing.getOrgType());
            assertEquals("北京证监局", filing.getBureau());
            assertEquals("001234567890123456", filing.getUnifiedSocialCreditCode());
            filingQuery.setBureau("上海");
            assertTrue(service.queryFiling(filingQuery).isEmpty());
            filingQuery.setBureau("北京");
            filingQuery.setOrgType(otherType(type));
            assertTrue(service.queryFiling(filingQuery).isEmpty());

            var certQuery = new AppSecurityCertificationPageRequest();
            certQuery.setOrgType(type);
            certQuery.setBureau("北京");
            var certs = service.queryCertification(certQuery);
            assertEquals(1, certs.size());
            var cert = service.certificationDetail(certs.get(0).getId());
            assertEquals(type, cert.getOrgType());
            assertEquals("北京证监局", cert.getBureau());
            certQuery.setBureau("上海");
            assertTrue(service.queryCertification(certQuery).isEmpty());
            certQuery.setBureau("北京");
            certQuery.setOrgType(otherType(type));
            assertTrue(service.queryCertification(certQuery).isEmpty());

            var filingEdit = new AppSecurityFilingSaveRequest();
            BeanUtils.copyProperties(filing, filingEdit);
            filingEdit.setOrgType(otherType(type));
            filingEdit.setBureau("广东证监局");
            service.updateFiling(filingEdit);
            var certEdit = new AppSecurityCertificationSaveRequest();
            BeanUtils.copyProperties(cert, certEdit);
            certEdit.setOrgType(otherType(type));
            certEdit.setBureau("广东证监局");
            service.updateCertification(certEdit);
            filingQuery.setBureau("广东");
            certQuery.setBureau("广东");
            filingQuery.setPageNum(2);
            filingQuery.setPageSize(1);
            certQuery.setPageNum(2);
            certQuery.setPageSize(1);
            var filingExport = excel.readFiling(upload(service.exportFiling(filingQuery).getContent()));
            var certExport = excel.readCertification(upload(service.exportCertification(certQuery).getContent()));
            assertEquals(1, filingExport.size(), "导出筛选包含新字段且不受分页影响");
            assertEquals(1, certExport.size());
            assertEquals(otherType(type), filingExport.get(0).getOrgType());
            assertEquals(otherType(type), certExport.get(0).getOrgType());
            assertEquals("广东证监局", filingExport.get(0).getBureau());
            assertEquals("广东证监局", certExport.get(0).getBureau());
            assertEquals("广东证监局", service.filingSuggestions("广东").get("bureaus").get(0));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void optionalFieldsCanBeImportedAndCleared(String mode) throws Exception {
        try (var session = session(mode)) {
            var service = service(session);
            service.importFiling(populate(service.filingTemplate(), null, null));
            service.importCertification(populate(service.certificationTemplate(), null, null));
            var filing = service.queryFiling(new AppSecurityFilingPageRequest()).get(0);
            var cert = service.queryCertification(new AppSecurityCertificationPageRequest()).get(0);
            assertNull(filing.getOrgType());
            assertNull(cert.getOrgType());
            assertNull(cert.getBureau());
            var filingEdit = new AppSecurityFilingSaveRequest();
            BeanUtils.copyProperties(filing, filingEdit);
            filingEdit.setOrgType("证券");
            filingEdit.setBureau("北京证监局");
            service.updateFiling(filingEdit);
            filingEdit.setOrgType(" ");
            filingEdit.setBureau("");
            service.updateFiling(filingEdit);
            var certEdit = new AppSecurityCertificationSaveRequest();
            BeanUtils.copyProperties(cert, certEdit);
            certEdit.setOrgType("基金");
            certEdit.setBureau("上海证监局");
            service.updateCertification(certEdit);
            certEdit.setOrgType("");
            certEdit.setBureau(" ");
            service.updateCertification(certEdit);
            assertNull(service.filingDetail(filing.getId()).getOrgType());
            assertNull(service.filingDetail(filing.getId()).getBureau());
            assertNull(service.certificationDetail(cert.getId()).getOrgType());
            assertNull(service.certificationDetail(cert.getId()).getBureau());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"银行", "证券,基金", "unknown"})
    void invalidTypesFailOnQueryEditAndImportWithoutReplacingData(String type) throws Exception {
        try (var session = session("MySQL")) {
            var service = service(session);
            service.importFiling(populate(service.filingTemplate(), "证券", "北京证监局"));
            service.importCertification(populate(service.certificationTemplate(), "证券", "北京证监局"));
            var fq = new AppSecurityFilingPageRequest(); fq.setOrgType(type);
            var cq = new AppSecurityCertificationPageRequest(); cq.setOrgType(type);
            assertThrows(BizException.class, () -> service.queryFiling(fq));
            assertThrows(BizException.class, () -> service.queryCertification(cq));
            var f = new AppSecurityFilingSaveRequest(); f.setId("any"); f.setAppName("App");
            f.setOrg("机构"); f.setUnifiedSocialCreditCode("001234567890123456"); f.setOrgType(type);
            var c = new AppSecurityCertificationSaveRequest(); c.setId("any"); c.setAppName("App"); c.setOrgType(type);
            assertThrows(BizException.class, () -> service.updateFiling(f));
            assertThrows(BizException.class, () -> service.updateCertification(c));
            assertThrows(BizException.class, () -> service.importFiling(populate(service.filingTemplate(), type, "北京证监局")));
            assertThrows(BizException.class, () -> service.importCertification(populate(service.certificationTemplate(), type, "北京证监局")));
            assertEquals(2, service.queryFiling(new AppSecurityFilingPageRequest()).size());
            assertEquals(2, service.queryCertification(new AppSecurityCertificationPageRequest()).size());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MySQL", "PostgreSQL"})
    void upgradePreservesOldRowsAndExistingFilingBureau(String mode) throws Exception {
        try (var session = session(mode); var statement = session.getConnection().createStatement()) {
            statement.execute("ALTER TABLE TSGZ_APP_FILING DROP COLUMN ORG_TYPE");
            statement.execute("ALTER TABLE TSGZ_APP_CERTIFICATION DROP COLUMN ORG_TYPE");
            statement.execute("ALTER TABLE TSGZ_APP_CERTIFICATION DROP COLUMN BUREAU");
            statement.execute("INSERT INTO TSGZ_APP_FILING (ID, APP_NAME, BUREAU, CREATED_AT, UPDATED_AT, SOURCE_ORDER) VALUES ('old-f','旧备案','北京证监局',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,1)");
            statement.execute("INSERT INTO TSGZ_APP_CERTIFICATION (ID, APP_NAME, CREATED_AT, UPDATED_AT, SOURCE_ORDER) VALUES ('old-c','旧认证',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,1)");
            statement.execute(Files.readString(Path.of(SQL_ROOT + "V1_0_1_20261028_150000__app_org_type_bureau_" + suffix(mode) + ".sql")));
            var service = service(session);
            assertEquals("北京证监局", service.filingDetail("old-f").getBureau());
            assertNull(service.filingDetail("old-f").getOrgType());
            assertEquals("旧认证", service.certificationDetail("old-c").getAppName());
            assertNull(service.certificationDetail("old-c").getOrgType());
            assertNull(service.certificationDetail("old-c").getBureau());
        }
    }

    private MockMultipartFile populate(DocUtil.DownloadFile template, String type, String bureau) throws Exception {
        try (var book = new XSSFWorkbook(new ByteArrayInputStream(template.getContent()));
             var output = new ByteArrayOutputStream()) {
            var sheet = book.getSheetAt(0);
            int typeColumn = -1;
            for (var cell : sheet.getRow(1)) {
                if (cell.getStringCellValue().equals("机构类型")) typeColumn = cell.getColumnIndex();
            }
            final int expectedColumn = typeColumn;
            var dropdown = sheet.getDataValidations().stream().filter(rule ->
                    rule.getRegions().getCellRangeAddress(0).getFirstColumn() == expectedColumn).findFirst().orElseThrow();
            assertEquals(DataValidationConstraint.ValidationType.LIST, dropdown.getValidationConstraint().getValidationType());
            assertEquals(AppSecurityConstants.ORG_TYPES, Arrays.asList(dropdown.getValidationConstraint().getExplicitListValues()));
            assertEquals(2, dropdown.getRegions().getCellRangeAddress(0).getFirstRow());
            assertEquals(10001, dropdown.getRegions().getCellRangeAddress(0).getLastRow());
            for (int i = 0; i < 2; i++) {
                var row = sheet.createRow(i + 2);
                for (var header : sheet.getRow(1)) {
                    String value = switch (header.getStringCellValue()) {
                        case "App 名称", "App 产品名称" -> "App-" + i;
                        case "机构名称", "单位名称" -> "测试机构";
                        case "统一社会信用代码" -> "001234567890123456";
                        case "机构类型" -> i == 0 ? type : otherType(type);
                        case "所属证监局" -> i == 0 ? bureau : "上海证监局";
                        default -> null;
                    };
                    if (value != null) row.createCell(header.getColumnIndex()).setCellValue(value);
                }
            }
            book.write(output);
            return upload(output.toByteArray());
        }
    }

    private SqlSession session(String mode) throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:app_org_" + UUID.randomUUID()
                + ";MODE=" + mode + ";DATABASE_TO_LOWER=TRUE", "sa", "");
        var config = new Configuration(new Environment("app-org", new JdbcTransactionFactory(), source));
        for (String mapper : List.of("AppSecurityFilingDao", "AppSecurityCertificationDao", "AppSecurityDatasetDao")) {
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
        var ids = mock(IdGenerator.class);
        var sequence = new AtomicInteger();
        when(ids.getId(anyString())).thenAnswer(call -> "id-" + sequence.incrementAndGet());
        return new AppSecurityServiceImpl(mock(AppSecurityNewsDao.class), session.getMapper(AppSecurityFilingDao.class),
                session.getMapper(AppSecurityCertificationDao.class), session.getMapper(AppSecurityDatasetDao.class),
                ids, mock(FileInfoService.class), excel, mock(AppSecurityPermissionService.class));
    }

    private String otherType(String type) { return "证券".equals(type) ? "基金" : "证券"; }
    private String suffix(String mode) { return mode.equals("MySQL") ? "mysql" : "kingbase"; }
    private MockMultipartFile upload(byte[] bytes) {
        return new MockMultipartFile("file", "名单.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);
    }
}
