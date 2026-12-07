package com.szkingdom.audit.util.docxUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class FileToJsonUtils {
    private FileToJsonUtils(){}
    // 正则表达式模式预编译
    private static final Pattern CHAPTER_PATTERN = Pattern.compile("^第(\\d+)章\\s+(.*)\\s+(\\d+)$");
    private static final Pattern SECTION_PATTERN = Pattern.compile("^(\\d+\\.\\d+)\\s+(.*)\\s+(\\d+)$");
    private static final Pattern COLON_SPLIT_PATTERN = Pattern.compile("：");

    public static ResultJson FileToJson(String filePath) {

        ParseContext parseContext = new ParseContext();

        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {

            processBodyElements(document.getBodyElements(), parseContext);

            parseContext.resultJson.setContents(parseContext.fileToJson.getChildren());
//            ObjectMapper mapper = new ObjectMapper();
//            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("resultJson.json"), parseContext.resultJson);
        } catch (IOException e) {
            System.err.println("处理文档时发生IO异常: " + e.getMessage());
            e.printStackTrace();
        }

        return parseContext.resultJson;

    }


    /**
     * 内部状态上下文（封装一次解析过程中的所有临时变量）
     */
    private static class ParseContext {
        ResultJson resultJson = new ResultJson();
        FileToJson fileToJson = new FileToJson();
        HashMap<String, Integer> hashMapDirectory = new HashMap<>();
        Integer index = -1;
        String key = "end";
        DocxContent docxContent = null;
        String info = "";
        boolean flag = false;
        Integer localPosition = -1;
    }

    /**
     * 递归处理文档的body元素
     */
    private static void processBodyElements(List<IBodyElement> bodyElements, ParseContext parseContext) {
        parseContext.fileToJson.setChildren(new ArrayList<>());
        for (IBodyElement element : bodyElements) {
            BodyElementType elementType = element.getElementType();
            switch (elementType) {
                case PARAGRAPH:
                    processParagraph((XWPFParagraph) element, parseContext);
                    break;
                case TABLE:
                    processTable((XWPFTable) element, parseContext);
                    break;
                default:
                    System.out.println("未知元素类型: " + elementType);
            }

        }
        // 处理剩余文本 防止以文本信息结尾
        addTextFromDocx(parseContext);
    }


    /**
     * 判断段落是否为目录项
     */
    private static void isTocEntry(XWPFParagraph paragraph, ParseContext parseContext) {

        String text = paragraph.getText().trim();
        String[] arrRes;
        if (text.endsWith("系统") || text.endsWith("平台")) {
            parseContext.resultJson.setSystem(text);
        } else if (text.equals("压力测试报告")) {
            parseContext.resultJson.setFileName(text);
        } else if (text.startsWith("编写团队")) {
            arrRes = COLON_SPLIT_PATTERN.split(text);
            parseContext.resultJson.setEditTeam(arrRes[1]);
        } else if (text.startsWith("编写日期")) {
            arrRes = COLON_SPLIT_PATTERN.split(text);
            parseContext.resultJson.setEditDate(arrRes[1]);
        } else {
            Matcher matcher1 = CHAPTER_PATTERN.matcher(text);
            Matcher matcher2 = SECTION_PATTERN.matcher(text);

            if (matcher1.find()) {
                parseContext.hashMapDirectory.put(matcher1.group(2), 1);
            } else if (matcher2.find()) {
                parseContext.hashMapDirectory.put(matcher2.group(2), 2);
            }
        }

    }

    /**
     * 处理段落，支持识别目录
     */
    private static void processParagraph(XWPFParagraph paragraph, ParseContext parseContext) {
        String text = paragraph.getText().trim();
        if (text.isEmpty()) return;

        if (parseContext.hashMapDirectory.containsKey(text)) {
            parseContext.flag = true;
            addTextFromDocx(parseContext);
            addChildFromDocx(text, parseContext);
        } else if (parseContext.hashMapDirectory.isEmpty() || !parseContext.flag) {
            isTocEntry(paragraph, parseContext);
        } else {
            parseContext.info += text + "\n";
        }

    }

    /**
     * 读取表格中多个段落并连接成一个字符串
     */
    private static String readFileAndConcatLines(List<IBodyElement> bodyElements) {
        IBodyElement element = bodyElements.get(0);
        XWPFParagraph paragraph = (XWPFParagraph) element;
        String text = paragraph.getText().trim();
        for (int i = 1; i < bodyElements.size(); ++i) {
            element = bodyElements.get(i);
            paragraph = (XWPFParagraph) element;
            text += ", " + paragraph.getText().trim();
        }
        return text;
    }

    /**
     * 解析垂直表格(类型3)
     */
    private static void parseVerticalTable(XWPFTable table, ParseContext parseContext) {
        parseContext.docxContent.setTableInfo(new HashMap<>());

        List<XWPFTableRow> rows = table.getRows();
        for (XWPFTableRow row : rows) {
            List<XWPFTableCell> cells = row.getTableCells();
            for (XWPFTableCell cell : cells) {
                String text = readFileAndConcatLines(cell.getBodyElements());
                if (parseContext.key.equals("end")) {
                    parseContext.key = text;
                } else {
                    HashMap<String, String> temp = parseContext.docxContent.getTableInfo();
                    temp.put(parseContext.key, text);
                    parseContext.key = "end";
                }
            }
        }

        FileToJson aClass = parseContext.fileToJson.getChildren().get(parseContext.index);
        if (aClass.getContents() == null)
            aClass.setContents(new ArrayList<>());
        aClass.getContents().add(parseContext.docxContent);
    }

    /**
     * 解析水平表格(类型2)
     */
    private static void parseRowBasedTable(XWPFTable table, ParseContext parseContext) {

        parseContext.docxContent.setListTableInfo(new ArrayList<>());


        List<XWPFTableRow> rows = table.getRows();
        List<XWPFTableCell> keyCells = rows.get(0).getTableCells();
        List<String> keys = new ArrayList<>();
        // 存储横表的value值
        List<String> values = new ArrayList<>();
        // 提取key
        for (XWPFTableCell cell : keyCells) {
            String key = readFileAndConcatLines(cell.getBodyElements());
            keys.add(key);
        }
        for (int i = 1; i < rows.size(); ++i) {
            XWPFTableRow row = rows.get(i);
            List<XWPFTableCell> cells = row.getTableCells();

            parseContext.docxContent.getListTableInfo().add(new HashMap<>());
            int indexName = 0;
            int count = cells.size();
            for (XWPFTableCell cell : cells) {
                String value = readFileAndConcatLines(cell.getBodyElements());
                if (value.isEmpty() && indexName < values.size()) {
                        value = values.get(indexName);
                }
                addListTableInfo(keys.get(indexName), value, parseContext);
                if (values.size() < count) {
                    values.add(value);
                } else {
                    values.set(indexName, value);
                }
                indexName++;
            }
        }

        int last = parseContext.fileToJson.getChildren().get(parseContext.index).getChildren().size();
        FileToJson aClass = parseContext.fileToJson.getChildren().get(parseContext.index).getChildren().get(last - 1);
        if (aClass.getContents() == null) {
            aClass.setContents(new ArrayList<>());
        }

        aClass.getContents().add(parseContext.docxContent);
    }


    /**
     * 将子项添加到文档结构中
     */
    private static void addChildFromDocx(String text, ParseContext parseContext) {
        FileToJson children = new FileToJson();
        children.setTitle(text);
        parseContext.localPosition = parseContext.hashMapDirectory.get(text);
        if (parseContext.localPosition.equals(2)) {
            FileToJson aClass = parseContext.fileToJson.getChildren().get(parseContext.index);
            if (aClass.getChildren() == null) {
                aClass.setChildren(new ArrayList<>());
            }

            aClass.getChildren().add(children);
        } else {
            parseContext.fileToJson.getChildren().add(children);
            parseContext.index++;
        }
    }

    /**
     * 处理文本，将文本添加到contents
     */
    private static void addTextFromDocx(ParseContext parseContext) {
        if (parseContext.info.isEmpty()) return;
        FileToJson aClass;
        int last;
        if (parseContext.localPosition == 1) {
            last = parseContext.fileToJson.getChildren().size();
            if (last == 0)
                return;
            aClass = parseContext.fileToJson.getChildren().get(last - 1);
        } else {
            last = parseContext.fileToJson.getChildren().get(parseContext.index).getChildren().size();
            aClass = parseContext.fileToJson.getChildren().get(parseContext.index).getChildren().get(last - 1);
        }

        DocxContent docxContent = new DocxContent();
        docxContent.setType(1);
        docxContent.setInfo(parseContext.info);
        if (aClass.getContents() == null)
            aClass.setContents(new ArrayList<>());
        aClass.getContents().add(docxContent);

        parseContext.info = "";
    }

    /**
     * 判断是横标还是竖表
     */
    private static boolean isTableType(XWPFTable table) {
        List<XWPFTableCell> cells = table.getRow(0).getTableCells();

        IBodyElement element1 = cells.get(0).getBodyElements().get(0);
        IBodyElement element2 = cells.get(1).getBodyElements().get(0);

        XWPFParagraph paragraph1 = (XWPFParagraph) element1;
        XWPFParagraph paragraph2 = (XWPFParagraph) element2;

        XWPFRun run1 = paragraph1.getRuns().get(0);
        XWPFRun run2 = paragraph2.getRuns().get(0);

        return run1.isBold() == run2.isBold();

    }

    /**
     * 处理表格
     */
    private static void processTable(XWPFTable table, ParseContext parseContext) {
        addTextFromDocx(parseContext);
        parseContext.docxContent = new DocxContent();
        if (isTableType(table)) {
            parseContext.docxContent.setType(2);
            parseRowBasedTable(table, parseContext); // 横表
        } else {
            parseContext.docxContent.setType(3);
            parseVerticalTable(table, parseContext); // 竖表
        }
    }

    /**
     * 处理横表,将内容添加到List<HashMap<String, String>>
     */
    private static void addListTableInfo(String key, String value, ParseContext parseContext) {
        int last = parseContext.docxContent.getListTableInfo().size();
        parseContext.docxContent.getListTableInfo().get(last - 1).put(key, value);
    }


}
