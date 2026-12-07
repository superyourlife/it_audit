package com.szkingdom.module.dataReport.controller;

import com.szkingdom.module.dataReport.service.RegionCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-report/region-code")
public class RegionCodeController {

    @Autowired
    private RegionCodeService regionCodeService;
}