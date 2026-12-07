package com.szkingdom.module.editUser.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.editUser.dao.OrgInfoDao;
import com.szkingdom.module.editUser.service.OrgInfoService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 机构名称查询服务实现。
 *
 * <p>服务层负责清理查询关键字并组装 LIKE 匹配串，Mapper 只接收绑定参数，
 * 避免在 SQL 中使用数据库相关的字符串拼接函数。</p>
 */
@Service("orgInfoService")
@RequiredArgsConstructor
public class OrgInfoServiceImpl implements OrgInfoService {

    private final OrgInfoDao orgInfoDao;

    /**
     * 按机构名称模糊查询所有匹配的机构名称。
     *
     * @param orgName 机构名称关键字，不能为空
     * @return 去重并按名称排序的机构名称列表
     */
    @Override
    public List<String> queryOrgNames(String orgName) {
        // 第一步：清理首尾空白，并拒绝未传或仅包含空白字符的机构名称。
        String normalizedOrgName = StringUtils.trimToNull(orgName);
        if (normalizedOrgName == null) {
            throw new BizException("200001", "机构名称不能为空");
        }

        // 第二步：在服务层组装模糊匹配串，Mapper 只负责参数绑定查询。
        String orgNamePattern = "%" + normalizedOrgName + "%";
        List<String> orgNames = orgInfoDao.queryOrgNames(orgNamePattern);

        // 第三步：统一返回空集合，避免调用方额外处理 null。
        return CollectionUtils.isEmpty(orgNames) ? Collections.emptyList() : orgNames;
    }
}
