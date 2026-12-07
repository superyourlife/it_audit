package com.szkingdom.audit.util.wordUtils;

import lombok.Data;

import java.util.List;

@Data
public class ResultJson {
    private String fileName;
    private String system;
    private String editTeam;
    private String editDate;
    private List<FileToJsonSuperClass> content;
}
