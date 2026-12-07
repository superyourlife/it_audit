package com.szkingdom.audit.util.docxUtils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileToJson {
    private String title;
    @Autowired
    private List<DocxContent> contents;
    @Autowired
    private List<FileToJson> children;
}
