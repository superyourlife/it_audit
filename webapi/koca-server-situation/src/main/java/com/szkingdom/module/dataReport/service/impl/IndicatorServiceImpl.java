package com.szkingdom.module.dataReport.service.impl;


import com.szkingdom.module.dataReport.dao.IndicatorDao;
import com.szkingdom.module.dataReport.dto.IndicatorQueryDTO;
import com.szkingdom.module.dataReport.service.IndicatorService;
import com.szkingdom.module.dataReport.vo.response.IndicatorQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
public class IndicatorServiceImpl implements IndicatorService {

    @Autowired
    private IndicatorDao indicatorDao;


    @Override
    public List<IndicatorQueryVo> query(IndicatorQueryDTO request) {
        return indicatorDao.query(request);
    }
}
