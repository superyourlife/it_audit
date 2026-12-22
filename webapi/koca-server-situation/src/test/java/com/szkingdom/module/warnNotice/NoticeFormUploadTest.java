package com.szkingdom.module.warnNotice;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class NoticeFormUploadTest {
    private NoticeForm upload(Consumer<Sheet> setup) throws IOException {
        try (var book = new XSSFWorkbook(); var out = new ByteArrayOutputStream()) {
            setup.accept(book.createSheet());
            book.write(out);
            return NoticeFormTemplate.upload(new MockMultipartFile("file", "自定义.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray()));
        }
    }

    @Test void acceptsOneIndependentFieldAndIgnoresFormattedEmptyColumns() throws Exception {
        var form = upload(sheet -> {
            var header = sheet.createRow(0);
            header.createCell(1).setCellValue("巡检编号＊");
            header.createCell(4).setCellValue("");
            header.createCell(230).setCellStyle(sheet.getWorkbook().createCellStyle());
            sheet.createRow(1).createCell(1).setCellValue("填写本次巡检编号");
        });
        assertEquals(1, form.getFields().size());
        var field = form.getFields().get(0);
        assertEquals("巡检编号", field.getLabel());
        assertEquals("填写本次巡检编号", field.getInstruction());
        assertTrue(field.isRequired());
        assertDoesNotThrow(form::validate);
    }

    @Test void unsupportedExcelRuleDoesNotDiscardFieldsOnEitherSideOfGap() throws Exception {
        var form = upload(sheet -> {
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("巡检编号");
            header.createCell(5).setCellValue("巡检地点");
            var helper = sheet.getDataValidationHelper();
            sheet.addValidationData(helper.createValidation(helper.createCustomConstraint("LEN(F3)>1"),
                new CellRangeAddressList(2, 10, 5, 5)));
        });
        assertEquals(2, form.getFields().size());
        assertEquals("巡检编号", form.getFields().get(0).getLabel());
        assertEquals("巡检地点", form.getFields().get(1).getLabel());
        assertEquals("text", form.getFields().get(1).getType());
    }

    @Test void rejectsWorkbookWithoutAnyNamedBusinessField() {
        assertThrows(BizException.class, () -> upload(sheet -> {
            var row = sheet.createRow(0);
            row.createCell(0).setCellValue("  ");
            row.createCell(4).setCellValue("＊");
            sheet.createRow(1).createCell(4).setCellValue("只有说明");
        }));
    }
}
