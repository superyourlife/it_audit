package com.szkingdom.audit.util.docxUtils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocxContent {
    private String info = null;
    @Autowired
    private List<HashMap<String, String>> listTableInfo;
    @Autowired
    private HashMap<String, String> tableInfo;
    private Integer type; // 1、纯内容 2、表格(横表，第一行是key) 3、表格(竖表，k，v键值对)
}
