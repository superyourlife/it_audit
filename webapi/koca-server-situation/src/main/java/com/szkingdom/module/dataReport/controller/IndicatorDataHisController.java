package com.szkingdom.module.dataReport.controller;

import com.szkingdom.module.dataReport.service.IndicatorDataHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-report/indicator-data-his")
public class IndicatorDataHisController {

    @Autowired
    private IndicatorDataHisService indicatorDataHisService;
}