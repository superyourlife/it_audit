package com.szkingdom.module.dataReport.service.impl;

import com.szkingdom.module.dataReport.dao.RegionCodeDao;
import com.szkingdom.module.dataReport.model.RegionCode;
import com.szkingdom.module.dataReport.service.RegionCodeService;
import com.szkingdom.module.dataReport.vo.response.RegionTreeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RegionCodeServiceImpl implements RegionCodeService {

    private static final String PROVINCE_LEVEL = "PROVINCE";
    private static final String CITY_LEVEL = "CITY";

    @Autowired
    private RegionCodeDao regionCodeDao;

    @Override
    public List<RegionTreeVo> getRegionTree() {
        List<RegionCode> regionCodes = regionCodeDao.selectProvinceAndCity();
        Map<String, RegionTreeVo> provinceMap = new LinkedHashMap<>();

        for (RegionCode regionCode : regionCodes) {
            if (PROVINCE_LEVEL.equals(regionCode.getRegionLevel())) {
                provinceMap.put(regionCode.getRegionCode(), new RegionTreeVo(regionCode.getRegionName()));
            }
        }

        for (RegionCode regionCode : regionCodes) {
            if (!CITY_LEVEL.equals(regionCode.getRegionLevel())) {
                continue;
            }

            RegionTreeVo province = provinceMap.get(regionCode.getParentRegionCode());
            if (province != null) {
                province.getChildren().add(new RegionTreeVo(regionCode.getRegionName()));
            }
        }

        return new ArrayList<>(provinceMap.values());
    }
}
