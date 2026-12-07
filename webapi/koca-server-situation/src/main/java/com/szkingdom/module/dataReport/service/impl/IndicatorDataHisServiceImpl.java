package com.szkingdom.module.dataReport.service.impl;

import com.szkingdom.module.dataReport.dao.IndicatorDataHisDao;
import com.szkingdom.module.dataReport.service.IndicatorDataHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IndicatorDataHisServiceImpl implements IndicatorDataHisService {

    @Autowired
    private IndicatorDataHisDao indicatorDataHisDao;
}