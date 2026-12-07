package com.szkingdom.module.dataReport.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "省市区域树节点")
public class RegionTreeVo {

    @Schema(description = "区域名称")
    private String regionName;

    @Schema(description = "下级区域")
    private List<RegionTreeVo> children = new ArrayList<>();

    public RegionTreeVo(String regionName) {
        this.regionName = regionName;
    }
}
