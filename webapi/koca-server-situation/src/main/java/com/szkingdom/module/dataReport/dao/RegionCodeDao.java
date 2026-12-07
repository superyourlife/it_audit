package com.szkingdom.module.dataReport.dao;

import com.szkingdom.module.dataReport.model.RegionCode;

import java.util.List;

public interface RegionCodeDao {

    List<RegionCode> selectProvinceAndCity();
}
