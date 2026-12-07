/*
 * <p>文件名称: TechRiskMetricVerificationStateTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricAddVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 指标验证状态领域行为测试。 */
class TechRiskMetricVerificationStateTest {

    /** 新指标必须从待验证开始，避免未经真实取数即进入模型指标池。 */
    @Test
    void newMetricStartsPending() {
        IdGenerator idGenerator = new IdGenerator() {
            @Override
            public String getId(String idName) {
                return "METRIC001";
            }

            @Override
            public List<String> getIdList(String idName, int count) {
                return List.of("METRIC001");
            }
        };

        TechRiskMetric metric = TechRiskMetric.createFrom(validFixedMetric(), "U1", idGenerator);

        assertEquals("PENDING", metric.getVerifyStatus());
        assertFalse(metric.isVerified());
    }

    /** 真实测试通过和取数配置失效必须形成可审计的状态转换。 */
    @Test
    void markNormalAndPendingUpdateAuditFields() {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setVerifyStatus("PENDING");

        metric.markNormal("U2");

        assertTrue(metric.isVerified());
        assertEquals("U2", metric.getModifiedUserNo());
        assertNotNull(metric.getGmtModified());

        metric.markPending("U3");

        assertEquals("PENDING", metric.getVerifyStatus());
        assertFalse(metric.isVerified());
        assertEquals("U3", metric.getModifiedUserNo());
    }

    private TechRiskMetricAddVo validFixedMetric() {
        TechRiskMetricAddVo input = new TechRiskMetricAddVo();
        input.setDomainId("DOMAIN001");
        input.setTypeId("TYPE001");
        input.setMetricName("测试指标");
        input.setMetricCode("METRIC_CODE");
        input.setDataType("NUMBER");
        input.setSourceType("FIXED");
        input.setHandlerCode("testMetricHandler");
        input.setState("1");
        return input;
    }
}
