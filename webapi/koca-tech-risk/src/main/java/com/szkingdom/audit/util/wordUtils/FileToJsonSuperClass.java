package com.szkingdom.audit.util.wordUtils;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class FileToJsonSuperClass {

    private String title;
    private List<DocxContext> content = new ArrayList<>();
    private List<FileToJsonSuperClass> child = new ArrayList<>();
}
