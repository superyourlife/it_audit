/*
 * <p>文件名称: TechRiskRunObjectPaginationContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.koca.core.protocol.page.PageParam;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

/** 科技风险模块 KOCA 自动分页契约测试。 */
public class TechRiskRunObjectPaginationContractTest {

    /** 运行批次分页 DAO 必须直接接收 PageParam，避免总数退化为当前页条数。 */
    @Test
    public void runBatchDaoShouldExposeDirectKocaPageParameter() {
        // 分页查询使用独立 DAO 方法，避免全量查询方法也被 KOCA 分页切面接管。
        assertTrue("selectBatchPage 必须直接接收一个 PageParam 子类并返回 List",
            hasKocaPaginationMethod(TechRiskRunDao.class, "selectBatchPage"));
    }

    /** DAO 必须直接接收 PageParam 子类，确保 KOCA 分页切面能统计完整总数。 */
    @Test
    public void runObjectDaoShouldExposeDirectKocaPageParameter() {
        assertTrue("selectRunObjectPage 必须直接接收一个 PageParam 子类并返回 List",
            hasKocaPaginationMethod(TechRiskRunDao.class, "selectRunObjectPage"));
    }

    /** 机构风险矩阵行 DAO 必须直接接收 PageParam，确保使用 KOCA 分页总数。 */
    @Test
    public void institutionRiskMatrixDaoShouldExposeDirectKocaPageParameter() {
        // 矩阵响应虽为自定义结构，数据库查询仍必须遵循统一分页契约。
        assertTrue("selectMatrixRows 必须直接接收一个 PageParam 子类并返回 List",
            hasKocaPaginationMethod(TechRiskRunDao.class, "selectMatrixRows"));
    }

    /** 科技风险对象 DAO 必须直接接收 PageParam，确保分页入口保持统一。 */
    @Test
    public void techRiskObjectDaoShouldExposeDirectKocaPageParameter() {
        // 对象列表同样由 KOCA DAO 切面生成包含完整总数的 PageList。
        assertTrue("selectPageByQuery 必须直接接收一个 PageParam 子类并返回 List",
            hasKocaPaginationMethod(TechRiskObjectDao.class, "selectPageByQuery"));
    }

    /** 科技风险指标 DAO 必须直接接收 PageParam，查询按钮才能返回真实总数。 */
    @Test
    public void techRiskMetricDaoShouldExposeDirectKocaPageParameter() {
        assertTrue("selectPageByQuery 必须直接接收一个 PageParam 子类并返回 List",
            hasKocaPaginationMethod(TechRiskMetricDao.class, "selectPageByQuery"));
    }

    /**
     * 查找符合 KOCA 自动分页约定的指定 DAO 方法。
     *
     * @param daoType DAO 接口类型
     * @param methodName 分页方法名
     * @return 存在符合约定的方法时返回 true
     */
    private static boolean hasKocaPaginationMethod(Class<?> daoType, String methodName) {
        // 只认可直接暴露单个 PageParam 的 List 查询方法。
        return Arrays.stream(daoType.getMethods())
            .filter(method -> methodName.equals(method.getName()))
            .anyMatch(TechRiskRunObjectPaginationContractTest::isKocaPaginationMethod);
    }

    /**
     * 判断方法是否符合 KOCA MyBatis 自动分页切面约定。
     *
     * @param method DAO 方法
     * @return 直接接收分页参数并返回列表时返回 true
     */
    private static boolean isKocaPaginationMethod(Method method) {
        // KOCA 通过 DAO 的直接入参识别 PageParam，查询结果由 PageListResult 读取分页元数据。
        return method.getParameterCount() == 1
            && PageParam.class.isAssignableFrom(method.getParameterTypes()[0])
            && List.class.equals(method.getReturnType());
    }
}
