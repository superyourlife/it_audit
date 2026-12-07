package com.szkingdom.audit.util.docxUtils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ResultJson {
    private String fileName;
    private String system;
    private String editTeam;
    private String editDate;
    List<FileToJson> contents;
}
