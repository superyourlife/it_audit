package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRegionOrganizationVo;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 将机构辖区名称唯一映射为证监局组织主档编码。 */
@Component
public class TechRiskRunRegionResolver {
    private final TechRiskRunDao runDao;

    /**
     * 创建辖区解析器。
     *
     * @param runDao 运行数据访问对象
     */
    public TechRiskRunRegionResolver(TechRiskRunDao runDao) {
        this.runDao = runDao;
    }

    /**
     * 为批次机构固化唯一证监局编码。
     *
     * @param objects 批次机构快照
     */
    public void resolve(List<TechRiskRunObject> objects) {
        // 第一步：收集机构主档提供的非空辖区名称，一次查询对应组织主档。
        List<String> regionNames = objects == null ? Collections.emptyList() : objects.stream()
            .map(TechRiskRunObject::getRegionName).filter(this::hasText).distinct()
            .collect(Collectors.toList());
        // 机构主档未维护证监局时不阻断批次：该机构证监局为空，详情页按证监局筛选时不会命中它。
        Map<String, List<TechRiskRegionOrganizationVo>> candidates = regionNames.isEmpty()
            ? Collections.emptyMap() : runDao.selectRegionOrganizations(regionNames).stream()
                .collect(Collectors.groupingBy(TechRiskRegionOrganizationVo::getOrgName));
        // 第二步：每个名称必须且只能对应一个组织编码，禁止重名时猜测或取最小值。
        for (String regionName : regionNames) {
            List<TechRiskRegionOrganizationVo> matches = candidates.getOrDefault(regionName,
                Collections.emptyList());
            Assert.isTrue(matches.size() <= 1, "证监局机构名称无法唯一映射：" + regionName);
        }
        // 第三步：将可信编码写回内存快照，后续与名称一起持久化到本批次对象。
        if (objects != null) {
            for (TechRiskRunObject object : objects) {
                if (!hasText(object.getRegionName())) {
                    object.setRegionCode(null);
                    continue;
                }
                List<TechRiskRegionOrganizationVo> matches = candidates.getOrDefault(object.getRegionName(),
                    Collections.emptyList());
                object.setRegionCode(matches.isEmpty() ? object.getRegionName() : matches.get(0).getOrgCode());
            }
        }
    }

    /** 判断文本是否非空。 */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
