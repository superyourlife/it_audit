<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="risk-detail-page">
      <header class="detail-head">
        <h1>{{ row.orgName || "机构风险管理台账详情" }}</h1>
        <div class="head-actions">
          <kui-button class="back-button" @click="goBack">返回列表</kui-button>
          <kui-button type="primary" @click="exportDetail">
            <img class="button-icon" :src="exportIcon" alt="" />导出详情
          </kui-button>
        </div>
      </header>
      <main v-loading="detailLoading" class="detail-card">
        <section v-for="section in sections" :key="section.key" class="detail-section">
          <button
            type="button"
            class="section-head"
            :class="{ 'is-expandable': hasDetailData(section) }"
            :disabled="!hasDetailData(section)"
            @click="toggle(section.key)"
          >
            <span><i></i>{{ section.label }}：<b :title="String(show(section.value))">{{ show(section.value) }}</b></span>
            <small v-if="hasDetailData(section)">{{ section.count }} 个二级填报项</small>
            <strong v-if="hasDetailData(section)">{{ expandedKeys.includes(section.key) ? "收起" : "展开" }}</strong>
          </button>
          <div v-if="section.groups.length && expandedKeys.includes(section.key)" class="section-content">
            <div v-for="group in section.groups" :key="group.title" class="table-group">
              <div class="sub-title"><span>{{ group.title }}</span>{{ group.columns.length }} 个二级填报项</div>
              <div class="detail-table-scroll">
                <el-table :data="group.rows" class="detail-table" border>
                  <el-table-column v-for="column in group.columns" :key="column.prop" :prop="column.prop"
                    :label="column.label" :min-width="column.width || 180" show-overflow-tooltip>
                    <template #default="{ row: item }">{{ show(item[column.prop]) }}</template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </section>
      </main>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="InstitutionRiskManagementLedgerDetail">
  import { computed, onMounted, ref } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import exportIcon from "../../images/export.svg";
  import { exportRiskManagementDetail, queryRiskManagementDetail } from "../services/ledger-api";

  interface Column { prop: string; label: string; width?: number }
  interface Group { title: string; columns: Column[]; rows: Record<string, any>[] }
  interface Section { key: string; label: string; value: any; count: number; groups: Group[] }

  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const row = route.query as Record<string, any>;
  const detail = ref<Record<string, any>>({});
  const detailLoading = ref(false);
  const expandedKeys = ref<string[]>([]);
  const list = (value: any): Record<string, any>[] => Array.isArray(value) ? value : [];
  const cols = (items: Array<[string, string, number?]>) =>
    items.map(([prop, label, width]) => ({ prop, label, width }));
  const show = (value: any) => value === undefined || value === null || value === "" ? "-" : value;
  const dateRange = (value: any) => {
    if (!value) return "-";
    const text = String(value);
    const dates = text.match(/\d{4}[-/]\d{1,2}[-/]\d{1,2}/g);
    return dates && dates.length > 1 ? `${dates[0]}～${dates[1]}` : text.replace(/\s*(?:,|，|至|~|～)\s*/g, "～");
  };
  const latest = (items: Record<string, any>[], field: string, fallback: any) => {
    const values = items.map((item) => item[field]).filter(Boolean).sort();
    return values.length ? values[values.length - 1] : fallback;
  };
  const unwrap = (response: any): Record<string, any> => {
    if (!response || typeof response !== "object") return {};
    if (response.levelProtect || response.cryptoAssess || response.importantSystems
      || response.SystemChangePlans || response.systemChangePlans) return response;
    const value = response.body ?? response.data?.body ?? response.data ?? response.result;
    return value && value !== response ? unwrap(value) : {};
  };
  const toggle = (key: string) => {
    expandedKeys.value = expandedKeys.value.includes(key)
      ? expandedKeys.value.filter((item) => item !== key)
      : [...expandedKeys.value, key];
  };
  const hasDetailData = (section: Section) =>
    section.count > 0 && section.groups.some((group) => group.rows.length > 0);

  const sections = computed<Section[]>(() => {
    if (!Object.keys(detail.value).length) {
      return [
        { key: "orgName", label: "机构名称", value: row.orgName, count: 0, groups: [] },
        { key: "levelProtect", label: "等级保护备案系统数", value: row.levelProtectionSystemCount, count: 0, groups: [] },
        { key: "crypto", label: "最近一次商用密码评估时间", value: row.commercialCryptoAssessmentTime, count: 0, groups: [] },
        { key: "critical", label: "最近一次关基保护评估时间", value: row.ciiProtectionAssessmentTime, count: 0, groups: [] },
        { key: "drills", label: "最近一次攻防演习时间", value: dateRange(row.attackDefenseDrillTime), count: 0, groups: [] },
        { key: "majorChangePlan", label: "重大变更计划上报时间（限核心机构）", value: dateRange(row.majorChangePlanReportTime), count: 0, groups: [] },
        { key: "changes", label: "最近一次重大变更时间（限核心机构）", value: dateRange(row.latestMajorChangeTime), count: 0, groups: [] },
        { key: "supply", label: "供应链更新时间", value: row.supplierUpdateTime, count: 0, groups: [] },
        { key: "importantSystems", label: "最近一次重要信息系统压力测试时间", value: row.importantSystemStressTestTime, count: 0, groups: [] },
      ];
    }
    const levelSystems = list(detail.value.levelProtect).flatMap((item) =>
      item.levelProtectionSystems ? list(item.levelProtectionSystems) : [item]);//等级保护备案系统数
    const crypto = list(detail.value.cryptoAssess);//最近一次商用密码评估时间
    const critical = list(detail.value.ciiProtect);//最近一次关基保护评估时间
    const drills = list(detail.value.attackDefense);//最近一次攻防演习时间
    const systemChangePlans = list(
      detail.value.SystemChangePlans ?? detail.value.systemChangePlans,
    );//重大变更计划上报时间（限核心机构）
    const changes = list(detail.value.systemChange);//"最近一次重大变更时间（限核心机构）
    const importantSystems = list(detail.value.importantSystems);//最近一次重要信息系统压力测试时间
    const supply = detail.value.supplyChain || {};//供应链更新时间
    const netDevices = list(supply.NetDevices ?? supply.netDevices);//供应链网络设备
    const cloudPlatforms = list(supply.CloudPlatforms ?? supply.cloudPlatforms);//供应链云平台
    const securityDevices = list(supply.SecurityDevices ?? supply.securityDevices);//供应链网络安全设备
    const endpointSecurities = list(
      supply.EndpointSecuritys
      ?? supply.endpointSecuritys
      ?? supply.endpointSecurities
      ?? supply.endpointProducts,
    );//供应链主机/终端安全产品
    const vendor = (item: Record<string, any>) => item.vendorValue || item.vendor;
    const numberedRows = (items: Record<string, any>[], label: string) =>
      items.map((item, index) => ({ ...item, typeDisplay: `${label}${index + 1}` }));
    const supplyGroups: Group[] = [
      { title: "供应链网络设备", columns: cols([["typeDisplay", "网络设备"],["type", "网络设备类型"], ["vendorName", "网络设备供应商名称"], ["creditCode", "网络设备供应商统一社会信用代码", 260]]), rows: numberedRows(netDevices, "网络设备").map((item) => ({ ...item, vendorName: vendor(item) })) },
      { title: "供应链云平台", columns: cols([["typeDisplay", "云平台"],["brandName", "云平台的品牌名称"]]), rows: numberedRows(cloudPlatforms, "云平台").map((item) => ({ ...item, brandName: item.brandValue || item.brand })) },
      { title: "供应链网络安全设备", columns: cols([["typeDisplay", "网络安全设备"], ["type", "网络安全设备类型"], ["vendorName", "网络安全设备供应商名称"], ["creditCode", "网络安全设备供应商统一社会信用代码", 280]]), rows: numberedRows(securityDevices, "网络安全设备").map((item) => ({ ...item, vendorName: vendor(item) })) },
      { title: "供应链主机/终端安全产品", columns: cols([["typeDisplay", "主机/终端安全产品"],["type", "主机/终端安全设备类型"], ["vendorName", "主机/终端安全设备供应商名称"], ["creditCode", "主机/终端安全设备供应商统一社会信用代码", 300]]), rows: numberedRows(endpointSecurities, "主机/终端安全产品").map((item) => ({ ...item, vendorName: vendor(item) })) },
    ];
    const supplyTotal = netDevices.length + cloudPlatforms.length + securityDevices.length + endpointSecurities.length;
    return [
      { key: "orgName", label: "机构名称", value: row.orgName, count: 0, groups: [] },
      { key: "levelProtect", label: "等级保护备案系统数", value: levelSystems.length, count: 5, groups: [{ title: "等级保护备案系统", columns: cols([["systemNames", "等级保护备案系统名称"], ["filingCertificateNo", "等级保护备案证书编号"], ["classificationLevel", "等级保护定级级别"], ["classificationDate", "等级保护定级日期"], ["assessmentReportDate", "等级保护测评报告日期"]]), rows: levelSystems.map((item) => ({ ...item, systemNames: Array.isArray(item.filedSystemNames) ? item.filedSystemNames.join("；") : item.filedSystemNames })) }] },
      { key: "crypto", label: "最近一次商用密码评估时间", value: latest(crypto, "assessmentDate", row.commercialCryptoAssessmentTime), count: 3, groups: crypto.length ? [{ title: "商用密码应用安全评估", columns: cols([["assessmentOrg", "商用密码应用安全评估机构"], ["assessmentResult", "商用密码应用安全评估结果"], ["assessmentDate", "商用密码应用安全评估时间"]]), rows: crypto }] : [] },
      { key: "critical", label: "最近一次关基保护评估时间", value: latest(critical, "assessmentDate", row.ciiProtectionAssessmentTime), count: 3, groups: critical.length ? [{ title: "关基保护评估", columns: cols([["assessmentOrg", "关基保护评估机构"], ["assessmentResult", "关基保护评估结果"], ["assessmentDate", "关基保护评估时间"]]), rows: critical }] : [] },
      { key: "drills", label: "最近一次攻防演习时间", value: dateRange(latest(drills, "drillPeriod", row.attackDefenseDrillTime)), count: 5, groups: drills.length ? [{ title: "攻防演习情况", columns: cols([["drillLevel", "参加的攻防演习活动级别"], ["drillPeriod", "攻防演习活动的起止时间"], ["drillResult", "攻防演习活动的成绩"], ["issues", "攻防演习活动的问题事项", 280], ["rectification", "攻防演习活动的整改情况", 280]]), rows: drills.map((item) => ({ ...item, drillPeriod: dateRange(item.drillPeriod) })) }] : [] },
      { key: "majorChangePlan", label: "重大变更计划上报时间（限核心机构）", value: dateRange(latest(systemChangePlans, "period", row.majorChangePlanReportTime)), count: 5, groups: [{ title: "重大变更计划上报", columns: cols([["name", "系统名称"], ["critical", "是否为关键信息基础设施", 220], ["type", "变更类型"], ["content", "变更内容", 280], ["period", "计划变更时间"]]), rows: systemChangePlans.map((item) => ({ ...item, period: dateRange(item.period) })) }] },
      { key: "changes", label: "最近一次重大变更时间（限核心机构）", value: dateRange(latest(changes, "actualPeriod", row.latestMajorChangeTime)), count: 7, groups: changes.length ? [{ title: "最近一次重大变更", columns: cols([["type", "重大变更类型"], ["name", "变更重要信息系统名称"], ["summary", "重大变更原因及情况概述", 280], ["result", "重大变更结果"], ["emergency", "是否紧急变更"], ["planPeriod", "计划变更时间"], ["actualPeriod", "实际变更时间"]]), rows: changes.map((item) => ({ ...item, planPeriod: dateRange(item.planPeriod), actualPeriod: dateRange(item.actualPeriod) })) }] : [] },
      { key: "supply", label: "供应链更新时间", value: row.supplierUpdateTime || (supplyTotal ? `${supplyTotal} 项` : "-"), count: 14, groups: supplyGroups },
      { key: "importantSystems", label: "最近一次重要信息系统压力测试时间", value: latest(importantSystems, "latestTestTime", row.importantSystemStressTestTime), count: 6, groups: importantSystems.length ? [{ title: "重要信息系统压力测试", columns: cols([["systemName", "系统名称"], ["systemCategory", "系统类别"], ["pressureTestCount", "本年压力测试次数"], ["latestTestTime", "最近一次测试时间"], ["latestReviewTime", "最近一次测试评审结果"], ["problemItems", "评审结果如有问题，列出问题事项", 280]]), rows: importantSystems }] : [] },
    ];
  });

  const loadDetail = async () => {
    if (!row.reportYear || !row.orgCode) {
      ElMessage.warning("缺少报送年度或机构代码，无法查询详情");
      return;
    }
    detailLoading.value = true;
    try {
      detail.value = unwrap(await queryRiskManagementDetail({ reportYear: String(row.reportYear), orgCode: String(row.orgCode) }));
    } finally {
      detailLoading.value = false;
    }
  };
  const goBack = async () => {
    const currentTab = getCurrentTab();
    await router.push("/information-technology-ledger/views/institution-risk-management-ledger/index");
    if (currentTab) await close(currentTab);
  };
  const exportDetail = async () => {
    if (!row.orgCode || !row.reportYear) { ElMessage.warning("缺少机构代码或报送年度，无法导出详情"); return; }
    await exportRiskManagementDetail({ orgCode: String(row.orgCode), reportYear: String(row.reportYear) });
    ElMessage.success("导出成功");
  };
  onMounted(loadDetail);
</script>

<style lang="scss" scoped>
  .risk-detail-page { display: flex; flex-direction: column; width: 100%; height: 100%; min-height: 0; overflow: hidden; background: #eff3fa; color: #263c57; }
  .detail-head { display: flex; flex: none; align-items: center; justify-content: space-between; min-height: 56px; margin-bottom: 10px; padding: 0 20px; background: #fff; }
  .detail-head h1 { margin: 0; color: #303133; font-size: 20px; font-weight: 600; }
  .head-actions { display: flex; gap: 8px; }
  .button-icon { width: 14px; height: 14px; margin-right: 4px; }
  :deep(.back-button) { border-color: #eef1f5; background: #f3f5f8; color: #7b8491; }
  .detail-card { flex: 1; min-height: 0; overflow-x: hidden; overflow-y: auto; }
  .detail-section { margin-bottom: 10px; overflow: hidden; background: #fff; }
  .section-head { display: flex; align-items: center; width: 100%; min-height: 48px; padding: 0 14px; border: 0; background: #fff; color: #263c57; font: inherit; text-align: left; cursor: default; }
  .section-head.is-expandable { cursor: pointer; }
  .section-head span { display: flex; flex: 1; min-width: 0; align-items: center; font-weight: 600; white-space: nowrap; }
  .section-head i { width: 3px; height: 16px; margin-right: 9px; border-radius: 2px; background: #3573f3; }
  .section-head b { min-width: 0; margin-left: 8px; overflow: hidden; color: #3573f3; text-overflow: ellipsis; white-space: nowrap; }
  .section-head small { flex: none; margin-left: 14px; color: #91a0b2; }
  .section-head strong { flex: none; margin-left: 14px; color: #3573f3; font-weight: 500; }
  .section-content { padding: 12px 14px 14px; border-top: 1px solid #e6edf6; }
  .table-group + .table-group { margin-top: 16px; padding-top: 14px; border-top: 1px solid #e6edf6; }
  .sub-title { margin-bottom: 10px; color: #263c57; font-weight: 600; }
  .sub-title span { margin-right: 8px; padding: 3px 9px; border-radius: 12px; background: #eaf3ff; color: #3573f3; font-size: 12px; }
  .detail-table-scroll { width: 100%; overflow-x: auto; }
  .detail-table { min-width: 100%; }
  :deep(.detail-table th.el-table__cell) { padding: 8px 0; background: #f3f6fa; color: #50647d; }
  :deep(.detail-table td.el-table__cell) { padding: 8px 0; color: #51657e; }
  :deep(.detail-table .cell) { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
