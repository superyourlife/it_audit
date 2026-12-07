package com.szkingdom.module.dataReport.service;

import com.szkingdom.module.dataReport.dto.IndicatorQueryDTO;
import com.szkingdom.module.dataReport.vo.response.IndicatorQueryVo;

import java.util.List;

public interface IndicatorService {


    List<IndicatorQueryVo> query(IndicatorQueryDTO request);
}
