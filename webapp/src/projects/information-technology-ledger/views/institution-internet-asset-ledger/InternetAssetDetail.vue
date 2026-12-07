<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="internet-detail-page">
      <header class="detail-head">
        <h1>{{ row?.orgName || "机构互联网资产台账详情" }}</h1>
        <div class="head-actions">
          <kui-button class="back-button" @click="goBack">返回列表</kui-button>
          <kui-button type="primary" :disabled="!row || detailLoading" @click="exportDetail">
            <img class="button-icon" :src="exportIcon" alt="" />导出详情
          </kui-button>
        </div>
      </header>

      <main v-loading="detailLoading" class="detail-card">
        <el-empty
          v-if="!detailLoading && !row"
          :description="detailError || '暂无互联网资产数据'"
        />
        <section v-for="item in row ? detailItems : []" :key="item.label" class="detail-section">
          <div class="section-row">
            <span><i></i>{{ item.label }}：</span>
            <b :title="String(displayValue(item.value))">{{ displayValue(item.value) }}</b>
          </div>
        </section>
      </main>
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="InstitutionInternetAssetLedgerDetail">
  import { computed, onBeforeUnmount, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { ElMessage } from "element-plus";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import exportIcon from "../../images/export.svg";
  import {
    exportInternetAsset,
    queryInternetAssetDetail,
    normalizeInternetAssetDetail,
    type InternetAssetDetailRow,
  } from "../services/ledger-api";

  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const row = ref<InternetAssetDetailRow>();
  const detailLoading = ref(false);
  const detailError = ref("");
  let requestId = 0;
  const detailItems = computed(() => [
    { label: "机构名称", value: row.value?.orgName },
    { label: "互联网出口地址", value: row.value?.internetAddressSegment },
    { label: "互联网主域名", value: row.value?.internetDomain },
  ]);
  const loadDetail = async () => {
    const id = ++requestId;
    row.value = undefined;
    detailError.value = "";
    detailLoading.value = false;
    const { orgCode, reportYear, recordId } = route.query;
    if (
      typeof orgCode !== "string" ||
      !orgCode.trim() ||
      typeof reportYear !== "string" ||
      !reportYear.trim() ||
      typeof recordId !== "string" ||
      !/^[1-9]\d*$/.test(recordId)
    ) {
      detailError.value = "缺少有效的机构代码、填报年度或资源记录标识，请从列表重新打开";
      return;
    }
    detailLoading.value = true;
    try {
      const result = normalizeInternetAssetDetail(
        await queryInternetAssetDetail({ orgCode, reportYear, recordId }),
      );
      if (id === requestId) row.value = result;
    } catch {
      if (id === requestId) detailError.value = "详情加载失败，数据不存在或无权访问";
    } finally {
      if (id === requestId) detailLoading.value = false;
    }
  };
  watch(() => [route.query.orgCode, route.query.reportYear, route.query.recordId], loadDetail, {
    immediate: true,
  });
  onBeforeUnmount(() => {
    ++requestId;
  });
  const displayValue = (value: unknown) =>
    value === undefined || value === null || value === "" ? "" : value;

  const goBack = async () => {
    const currentTab = getCurrentTab();
    await router.push(
      "/information-technology-ledger/views/institution-internet-asset-ledger/index",
    );
    if (currentTab) await close(currentTab);
  };
  const exportDetail = async () => {
    if (!row.value || detailLoading.value) return;
    await exportInternetAsset({
      reportYear: row.value.reportYear,
      orgCode: row.value.orgCode,
      recordId: row.value.recordId,
    });
    ElMessage.success("导出成功");
  };
</script>

<style lang="scss" scoped>
  .internet-detail-page {
    display: flex;
    flex-direction: column;
    width: 100%;
    height: 100%;
    min-height: 0;
    padding: 0;
    box-sizing: border-box;
    overflow: hidden;
    background: #eff3fa;
    color: #263c57;
  }
  .detail-head {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: space-between;
    min-height: 56px;
    margin-bottom: 10px;
    padding: 0 20px;
    box-sizing: border-box;
    background: #fff;
  }
  .detail-head h1 {
    margin: 0;
    color: #303133;
    font-size: 20px;
    font-weight: 600;
  }
  .head-actions {
    display: flex;
    gap: 8px;
  }
  .button-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
  }
  :deep(.back-button) {
    border-color: #eef1f5;
    background: #f3f5f8;
    color: #7b8491;
  }
  .detail-card {
    flex: 1;
    min-height: 0;
    overflow-x: hidden;
    overflow-y: auto;
    background: transparent;
  }
  .detail-section {
    margin-bottom: 10px;
    overflow: hidden;
    border: 0;
    background: #fff;
  }
  .section-row {
    display: flex;
    align-items: center;
    min-height: 48px;
    padding: 0 14px;
    color: #263c57;
  }
  .section-row span {
    display: flex;
    flex: none;
    align-items: center;
    font-weight: 600;
  }
  .section-row i {
    width: 3px;
    height: 16px;
    margin-right: 9px;
    border-radius: 2px;
    background: #3573f3;
  }
  .section-row b {
    min-width: 0;
    margin-left: 8px;
    padding: 12px 0;
    color: #3573f3;
    font-weight: 600;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
  }
</style>
