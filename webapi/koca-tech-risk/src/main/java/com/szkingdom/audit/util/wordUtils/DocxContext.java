package com.szkingdom.audit.util.wordUtils;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class DocxContext {
    private List<Map<String,String>> listTableInfo = new ArrayList<>();
    private String info;
    private Map<String,String> tableInfo = new HashMap<>();
    private String type; // 1、纯内容 2、横表格，即首行为key，其余行是value的表格 3、竖表。

    public void updateInfo(String info)
    {
        if (this.info == null) {
            this.info = info;
        } else {
            this.info += "\n"+info;
        }
    }
}
