package com.szkingdom.audit.util.wordUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xwpf.usermodel.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileToJsonUtil {
    public static String FileToJson(String filePath ) {

        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            ResultJson json = new ResultJson();
            List<FileToJsonSuperClass> chapters = new ArrayList<>();

            //解析目录，获取一、二级标题的集合存入Map的key。
            Map<String,String> HeadingLevel1 = new HashMap<>();
            Map <String,String> HeadingLevel2 = new HashMap<>();

            Pattern patternLevel1 = Pattern.compile("^第(\\d+)章\\s+(.*)\\s+(\\d+)$");
            Pattern patternLevel2 = Pattern.compile("^(\\d+\\.\\d+)\\s+(.*)\\s+(\\d+)$");
            //记个数，以便用来结束对目录的遍历
            Integer exitCount = 0;
            //遍历读取目录
            for(XWPFParagraph para : document.getParagraphs()){
                String text = para.getText();
                if (text == null || text.trim().isEmpty()){
                    continue;
                }
                Matcher matcher1 = patternLevel1.matcher(text);
                Matcher matcher2 = patternLevel2.matcher(text);
                if(matcher1.find()){
                    String title = matcher1.group(2);
                    String num = matcher1.group(1);
                    HeadingLevel1.put(title, num);
                    exitCount++;
                } else if (matcher2.find()) {
                    String title = matcher2.group(2);
                    String num = matcher2.group(1);
                    HeadingLevel2.put(title, num);
                } else {
                    if (exitCount > 0) {
                        break;
                    }
                }
            }

            //开始解析正文，定义三个最关键的变量，还有一个标注读取封面内容次数的变量
            FileToJsonSuperClass currentChapter = null;
            FileToJsonSuperClass currentSection = null;
            DocxContext currentContent = null;
            Integer count = 0;

            for (IBodyElement element : document.getBodyElements()) {
                //当前内容为文本段落
                if (element instanceof XWPFParagraph) {
                    XWPFParagraph para = (XWPFParagraph) element;
                    String text = para.getText();

                    if (text == null || text.trim().isEmpty()) {
                        continue;
                    }

                    if (isHeadingLevel(para, HeadingLevel1)) {
                        //处理上一个currentContent，赋值给上一个，并且清空；该代码逻辑要在每个非空新元素被读取时调用。
                        if (currentContent != null) {
                            if (currentSection != null) {
                                currentSection.getContent().add(currentContent);
                            } else if (currentChapter != null) {
                                currentChapter.getContent().add(currentContent);
                            }
                            currentContent = null;
                        }
                        //处理当前currentChapter，加到chapters里
                        if (currentChapter != null) {
                            chapters.add(currentChapter);
                        }
                        currentChapter = new FileToJsonSuperClass();
                        currentChapter.setTitle(text);
                        //新一章，清空节
                        currentSection = null;

                    } else if (isHeadingLevel(para, HeadingLevel2)) {
                        //处理上一个currentContent，赋值给上一个，并且清空
                        if (currentContent != null) {
                            if (currentSection != null) {
                                currentSection.getContent().add(currentContent);
                            } else if (currentChapter != null) {
                                currentChapter.getContent().add(currentContent);
                            }
                            currentContent = null;
                        }

                        if (currentChapter != null) {
                            currentSection = new FileToJsonSuperClass();
                            currentSection.setTitle(text);
                            currentChapter.getChild().add(currentSection);
                        }
                    } else if (count < 4) {
                        //这里处理封面信息
                        switch (count) {
                            case 0:
                                json.setSystem(text);
                                break;
                            case 1:
                                json.setFileName(text);
                                break;
                            case 2:
                                if (text.contains("编写团队：")) {
                                    text = text.substring(5);
                                }
                                json.setEditTeam(text);
                                break;
                            case 3:
                                if (text.contains("编写日期：")) {
                                    text = text.substring(5);
                                }
                                json.setEditDate(text);
                                break;
                            default:
                                break;
                        }
                        count++;
                    } else {
                        //处理正儿八经的正文文本；但是需要防一手非正文部分的文本元素，比如防止目录页在这里被读取。
                        if (currentSection != null || currentChapter != null) {
                            if (currentContent == null) {
                                currentContent = new DocxContext();
                                currentContent.setType("1");
                            }
                            currentContent.updateInfo(text);
                        }
                    }
                    //当前内容为表格
                } else if (element instanceof XWPFTable) {

                    //处理上一个currentContent，赋值给上一个，并且清空；该代码逻辑要在每个非空新元素被读取时调用。
                    if (currentContent != null) {
                        if (currentSection != null) {
                            currentSection.getContent().add(currentContent);
                        } else if (currentChapter != null) {
                            currentChapter.getContent().add(currentContent);
                        }
                        currentContent = null;
                    }

                    //处理表格
                    XWPFTable table = (XWPFTable) element;
                    XWPFTableRow rowJudge = table.getRows().get(0);
                    //这里得判断是横表还是竖表；两种表格用不同的解析逻辑。
                    boolean isRow = true;
                    if (currentSection != null) {
                        isRow = isRowTable(rowJudge);
                    } else if (currentChapter != null) {
                        isRow = isRowTable(rowJudge);
                    }
                    //处理横表，即首行为key，其余行是value的那种表。
                    if (isRow) {
                        List<XWPFTableRow> rows = table.getRows();
                        List<XWPFTableCell> keyCells = rows.get(0).getTableCells();
                        currentContent = new DocxContext();
                        currentContent.setType("2");

                        List<String> lastValues = new ArrayList<>();
                        List<String> currentValues = new ArrayList<>();
                        Integer lastIndex = -1;
                        for (int i = 1; i < rows.size(); i++) {
                            List<XWPFTableCell> valueCells = rows.get(i).getTableCells();
                            Map<String, String> tableInfo = new HashMap<>();

                            //准备处理合并单元格的内容
                            lastValues = currentValues;
                            currentValues = new ArrayList<>();

                            for (int j = 0; j < keyCells.size(); j++) {
                                String key = keyCells.get(j).getText();
                                //获取更自由的表格字段
                                List<XWPFParagraph> paragraphs = valueCells.get(j).getParagraphs();
                                StringBuilder valueBuilder = new StringBuilder();
                                for (int k = 0; k < paragraphs.size(); k++) {
                                    XWPFParagraph paragraph = paragraphs.get(k);
                                    valueBuilder.append(paragraphs.get(k).getText());
                                    if (k < paragraphs.size() - 1) {
                                        valueBuilder.append("，");
                                    }
                                }
                                String value = valueBuilder.toString();

                                //一切为了适配特殊的表，来处理被合并的单元格，总而言之很靠谱了
                                boolean isMerged = false;
                                try {
                                    isMerged = valueCells.get(j).getCTTc().getTcPr().getVMerge() != null;
                                } catch (Exception e) {
                                    isMerged = false; // 出错当作不是合并单元格
                                }
                                if (isMerged && (value == null || value.trim().isEmpty())) {
                                    lastIndex = j;
                                    value = lastValues.get(lastIndex);
                                }
                                currentValues.add(value);

                                tableInfo.put(key, value);
                            }
                            currentContent.getListTableInfo().add(tableInfo);
                        }
                    } else {
                        //处理竖表，即首列为key，紧跟着value的表；选取所有单元，将key、value成对读取；
                        currentContent = new DocxContext();
                        currentContent.setType("3");
                        Map<String, String> tableInfo = new HashMap<>();
                        for (XWPFTableRow row : table.getRows()) {
                            List<XWPFTableCell> cells = row.getTableCells();
                            for (int i = 0; 2 * i < cells.size(); i++) {
                                String key = cells.get(2 * i).getText();
                                String value = cells.get(2 * i + 1).getText();
                                //对选项框进行特殊处理，
                                if ("测试背景和测试目的".equals(key) || "压力测试环境".equals(key)) {
                                    String code = extractOptionCode(value);
                                    String codeKey = "测试背景和测试目的".equals(key) ? "测试背景和测试目的--原文本内容" : "压力测试环境--原文本内容";

                                    tableInfo.put(codeKey, value);
                                    tableInfo.put(key, code);
                                } else {
                                    tableInfo.put(key, value);
                                }
                            }
                        }
                        currentContent.setTableInfo(tableInfo);
                    }

                    //处理一遍currentContent，赋值给上一个，并且清空
                    if (currentContent != null) {
                        if (currentSection != null) {
                            currentSection.getContent().add(currentContent);
                        } else if (currentChapter != null) {
                            currentChapter.getContent().add(currentContent);
                        }
                        currentContent = null;
                    }
                }
            }

            if (currentChapter != null) {
                //最后的最后，该处理的还是得处理，别漏了；
                if (currentContent != null) {
                    if (currentSection != null) {
                        currentSection.getContent().add(currentContent);
                    } else if (currentChapter != null) {
                        currentChapter.getContent().add(currentContent);
                    }
                    currentContent = null;
                }
                chapters.add(currentChapter);
            }

            ObjectMapper mapper = new ObjectMapper();
            json.setContent(chapters);
            String finallyJson = mapper.writeValueAsString(json);
            return finallyJson;

        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    //判断是不是标题的方法
    private static boolean isHeadingLevel(XWPFParagraph paragraph, Map map) {
        String text = paragraph.getText();
        return map.containsKey(text);
    }

    //判断表格类型的方法
    private static boolean isRowTable(FileToJsonSuperClass superClass, Map map) {
        String title = superClass.getTitle();
        if (map.containsKey(title) && ("1".equals(map.get(title)) || "4".equals(map.get(title)))) {
            return false;
        }
        return true;
    }

    //基于单元格背景颜色的一种横表判断方法
    private static boolean isRowTable(XWPFTableRow row) {
        String color1 = row.getTableCells().get(0).getColor();
        String color2 = row.getTableCells().get(1).getColor();
        if (color1 != null && color2 != null) {
            return color1.equals(color2);
        } else if (color1 == null && color2 == null) {
            return true;
        } else {
            return false;
        }
    }

    //用来判断方块勾选框内信息的方法
    private static String extractOptionCode(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        int firstCheck = value.indexOf("☑");
        int withoutCheck = value.indexOf("□");
        if (firstCheck >= 0 && firstCheck + 1 < value.length()) {
            int end = value.indexOf(' ', firstCheck + 1);
            if (end == -1) {
                // 如果后面没有空格，则取到字符串末尾
                return value.substring(firstCheck + 1).trim();
            } else {
                // 否则取到第一个空格前
                return value.substring(firstCheck + 1, end).trim();
            }
        } else if (withoutCheck < 0) {
            return value;
        }

        return "";
    }

//    //判断是否其他内容
//    private static boolean isOtherContent(XWPFParagraph paragraph) {
//        String text = paragraph.getText();
//        String style = paragraph.getStyle();
//        if (text != null && !text.isEmpty()){
//            if (text.startsWith("编写团队：")|| text.startsWith("编写日期：")){
//                return true;
//            }
//        }
//        return false;
//    }
}
