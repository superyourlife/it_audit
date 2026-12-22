package com.szkingdom.module.workNotice.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeServiceImpl;
import com.szkingdom.module.warningnotice.dao.WarningNoticeOrgDao;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeFormOccupancyVo;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.workNotice.dao.WorkNoticeDao;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import com.szkingdom.module.workNotice.vo.request.WorkNoticeSaveRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class WorkNoticeWholeFormTest {
    private final WorkNoticeDao notices = mock(WorkNoticeDao.class);
    private final WarningNoticeOrgDao orgs = mock(WarningNoticeOrgDao.class);
    private final IdGenerator ids = mock(IdGenerator.class);
    private final IndicatorDao indicators = mock(IndicatorDao.class);
    private final WarnNoticeServiceImpl attachments = mock(WarnNoticeServiceImpl.class);
    private final WorkNoticeServiceImpl service = new WorkNoticeServiceImpl(notices, orgs, ids, indicators);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "warnNoticeService", attachments);
        when(indicators.selectNoticeFormCodesForUpdate())
                .thenReturn(List.of("1020100", "1020200", "1030000", "1060000", "1100000", "3010000",
                        "1010000", "1080000", "1090000", "1020300", "1020400", "1120100", "1120200",
                        "1120300", "1120400", "1120500", "2010100", "2010200", "2010300", "2010400",
                        "2010500", "2020100", "2020200"));
        when(ids.getId("TSGZ_NOTICE_INFO")).thenReturn("N1");
        WarningNoticeOrg recipient = new WarningNoticeOrg();
        recipient.setOrgCode("ORG1");
        when(orgs.searchOrgNonPage()).thenReturn(List.of(recipient));
    }

    @Test
    void fundWholeFormAndOrdinarySecondLevelAreStoredWithoutExpandingChildren() {
        assertEquals("N1", service.saveNotice(request(" 1030000 ;1020100,1030000;3010000")));

        var saved = ArgumentCaptor.forClass(WorkNoticeInfo.class);
        verify(notices).insertNotice(saved.capture());
        assertEquals("1030000;1020100;3010000", saved.getValue().getSelectedForm());
        verify(indicators).selectNoticeFormCodesForUpdate();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1010101", "1030100", "1030101", "1030102",
            "1030103", "1030104", "1030105", "1060600", "1080100", "1080101", "1090100",
            "1100100", "1020000", "1120000", "2010000", "2020000", "2010201", "9999999"})
    void directoryGroupsAndWholeFormChildrenAreRejectedBeforeWriting(String code) {
        assertThrows(BizException.class, () -> service.saveNotice(request(code)));
        verifyNoInteractions(notices, orgs, attachments);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1010000", "1020100", "1020200", "1020300", "1020400", "1030000",
            "1080000", "1090000", "1100000", "1120100", "1120200", "1120300",
            "1120400", "1120500", "2010100", "2010300", "2010400", "2010500",
            "2020100", "2020200", "3010000"})
    void effectiveUnitCanBePublishedForHistoricalYear(String code) {
        WorkNoticeSaveRequest request = request(code);
        request.setReportYear("2024");
        service.saveNotice(request);
        var saved = ArgumentCaptor.forClass(WorkNoticeInfo.class);
        verify(notices).insertNotice(saved.capture());
        assertEquals(code, saved.getValue().getSelectedForm());
        assertEquals("2024", saved.getValue().getReportYear());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1060000;1120200;2010100", "1060000;1120100;2010100",
            "1060000;1120100;1120200", "2010200"})
    void missingDependencyRejectsNoticeBeforeWriting(String forms) {
        assertThrows(BizException.class, () -> service.saveNotice(request(forms)));
        verifyNoInteractions(notices, orgs, attachments);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1060000;1120100;1120200;2010100", "2010200;2010100",
            "1060000;2010200;1120100;1120200;2010100"})
    void completeDependenciesCanBePublished(String forms) {
        assertEquals("N1", service.saveNotice(request(forms)));
        verify(notices).insertNotice(argThat(row -> forms.equals(row.getSelectedForm())));
    }

    @Test
    void periodicAndChangeUnitsAreStoredTogetherWithoutPromotingOrExpandingThem() {
        service.saveNotice(request(" 1080000 ;1020100,1090000;1020300;1080000"));
        var saved = ArgumentCaptor.forClass(WorkNoticeInfo.class);
        verify(notices).insertNotice(saved.capture());
        assertEquals("1080000;1020100;1090000;1020300", saved.getValue().getSelectedForm());
    }

    @Test
    void occupiedChangeUnitBlocksNoticeInSameHistoricalYear() {
        WorkNoticeFormOccupancyVo occupied = new WorkNoticeFormOccupancyVo();
        occupied.setSelectedForm("1120100;1090000");
        when(notices.selectNoticeInfoByForm("2023", null, List.of("ORG1"))).thenReturn(List.of(occupied));
        WorkNoticeSaveRequest request = request("1090000");
        request.setReportYear("2023");
        assertThrows(BizException.class, () -> service.saveNotice(request));
        verify(notices, never()).insertNotice(any());
        verifyNoInteractions(attachments);
    }

    @Test
    void emptyDirectoryFailsBeforeSavingEvenForOtherForm() {
        when(indicators.selectNoticeFormCodesForUpdate()).thenReturn(List.of());
        assertThrows(BizException.class, () -> service.saveNotice(request("3010000")));
        verifyNoInteractions(notices, orgs, attachments);
    }

    @Test
    void occupiedFundWholeFormStillBlocksAnotherNotice() {
        WorkNoticeFormOccupancyVo occupied = new WorkNoticeFormOccupancyVo();
        occupied.setSelectedForm("1030000;1060000");
        when(notices.selectNoticeInfoByForm("2026", null, List.of("ORG1"))).thenReturn(List.of(occupied));

        assertThrows(BizException.class, () -> service.saveNotice(request("1030000")));
        verify(notices, never()).insertNotice(any());
        verifyNoInteractions(attachments);
    }

    @Test
    void occupancyQueryUsesTrimmedYearAndExcludesNoticeBeingEdited() {
        WorkNoticeSaveRequest request = request("1030000");
        request.setReportYear(" 2025 ");
        request.setNoticeId(" N2 ");
        WorkNoticeInfo existing = new WorkNoticeInfo();
        existing.setNoticeId("N2");
        when(notices.selectNoticeById("N2")).thenReturn(existing);

        assertEquals("N2", service.saveNotice(request));
        verify(notices).selectNoticeInfoByForm("2025", "N2", List.of("ORG1"));
        verify(notices).updateNotice(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025-01", "2030-01", "2026-06"})
    void monthlyPeriodDerivesYearAndCopiesItToRecipients(String start) {
        WorkNoticeSaveRequest request = request("1030000");
        request.setReportYear("1999");
        request.setStartMonth(start);
        request.setEndMonth(start.substring(0, 4) + "-12");
        service.saveNotice(request);
        var saved = ArgumentCaptor.forClass(WorkNoticeInfo.class);
        verify(notices).insertNotice(saved.capture());
        assertEquals(start.substring(0, 4), saved.getValue().getReportYear());
        assertEquals(start, saved.getValue().getStartMonth());
        verify(notices).selectNoticeInfoByForm(start.substring(0, 4), null, List.of("ORG1"));
        verify(notices).insertOrgInfoBatch(argThat(rows -> rows.size() == 1
                && rows.get(0).getReportYear().equals(start.substring(0, 4))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2027-01", "2026-00", "2026-13", "2026-1", "2026-01-01", ""})
    void invalidAndCrossYearPeriodsAreRejectedBeforeDatabaseCalls(String end) {
        WorkNoticeSaveRequest request = request("1030000");
        request.setStartMonth("2026-06");
        request.setEndMonth(end);
        assertThrows(BizException.class, () -> service.saveNotice(request));
        verifyNoInteractions(notices, orgs, attachments, indicators);
    }

    @Test
    void reversedPeriodIsRejectedAndSameMonthIsAllowed() {
        WorkNoticeSaveRequest request = request("1030000");
        request.setStartMonth("2026-06");
        request.setEndMonth("2026-05");
        assertThrows(BizException.class, () -> service.saveNotice(request));
        request.setEndMonth("2026-06");
        assertEquals("N1", service.saveNotice(request));
    }

    @Test
    void annualPeriodPersistsNullMonths() {
        WorkNoticeSaveRequest request = request("1030000");
        request.setStartMonth(" ");
        service.saveNotice(request);
        var saved = ArgumentCaptor.forClass(WorkNoticeInfo.class);
        verify(notices).insertNotice(saved.capture());
        assertNull(saved.getValue().getStartMonth());
        assertNull(saved.getValue().getEndMonth());
    }

    @Test
    void explicitRecipientsAreUsedForBothOccupancyAndPersistence() {
        WorkNoticeSaveRequest request = request("1030000");
        WarningNoticeOrg recipient = new WarningNoticeOrg();
        recipient.setOrgCode("ORG2");
        request.setTargetOrgs(List.of(recipient));
        service.saveNotice(request);
        verify(orgs, never()).searchOrgNonPage();
        verify(notices).selectNoticeInfoByForm("2026", null, List.of("ORG2"));
        verify(notices).insertOrgInfoBatch(argThat(rows -> rows.size() == 1
                && "ORG2".equals(rows.get(0).getOrgCode())));
    }

    @Test
    void anyConflictingRecipientRejectsEntireRequestAndNamesConflict() {
        var occupied = new WorkNoticeFormOccupancyVo();
        occupied.setNoticeId("OLD");
        occupied.setOrgCode("ORG1");
        occupied.setSelectedForm("1030000");
        when(notices.selectNoticeInfoByForm("2026", null, List.of("ORG1"))).thenReturn(List.of(occupied));
        BizException error = assertThrows(BizException.class, () -> service.saveNotice(request("1030000")));
        assertTrue(error.getMessage().contains("ORG1"));
        assertTrue(error.getMessage().contains("1030000"));
        verify(notices, never()).insertNotice(any());
        verify(notices, never()).deleteOrgInfoByNoticeId(any());
    }

    private WorkNoticeSaveRequest request(String selectedForm) {
        WorkNoticeSaveRequest request = new WorkNoticeSaveRequest();
        request.setReportYear("2026");
        request.setNoticeType("BS_NOTICE");
        request.setTitle("一级整表通知");
        request.setSelectedForm(selectedForm);
        request.setCreatedUserId("tester");
        return request;
    }
}
