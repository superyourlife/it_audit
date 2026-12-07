<template>
  <div class="target-selector">
    <div class="target-top">
      <div class="target-title"><span></span>下发对象</div>
      <div class="target-tabs">
        <button
          v-for="tab in targetTabs"
          :key="tab.value"
          type="button"
          :class="['target-tab', { active: targetTab === tab.value }]"
          @click="targetTab = tab.value"
          >{{ tab.label }}</button
        >
      </div>
    </div>
    <div class="target-body">
      <div class="target-main">
        <div v-show="targetTab === 'group'" class="tab-panel">
          <el-table
            v-loading="groupLoading"
            :data="groupList"
            class="plain-table"
            height="510"
            row-key="groupId"
          >
            <el-table-column width="56">
              <template #header><el-checkbox :model-value="allPageGroupsSelected" :indeterminate="somePageGroupsSelected && !allPageGroupsSelected" @change="toggleAllGroups" /></template>
              <template #default="{ row }"
                ><el-checkbox
                  :model-value="selectedGroupIds.includes(row.groupId)"
                  @change="(checked) => toggleGroup(row, checked)"
              /></template>
            </el-table-column>
            <el-table-column prop="groupName" label="分组名称" min-width="180" />
            <el-table-column label="机构数量" min-width="100"
              ><template #default="{ row }"
                >{{ Number(row.orgCount || 0).toLocaleString() }}家</template
              ></el-table-column
            >
            <el-table-column label="分组标签" min-width="100"
              ><template #default="{ row }">{{
                groupTagLabel(row.groupTag)
              }}</template></el-table-column
            >
            <el-table-column label="更新时间" min-width="180">
              <template #default="{ row }">{{ formatDateTime(row.updateTime || row.createTime) }}</template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="groupCurrentPage"
            v-model:page-size="groupPageSize"
            class="pagination-bar"
            layout="total, sizes, prev, pager, next, jumper"
            :page-sizes="[10, 20, 50, 100]"
            :total="groupTotal"
            @size-change="(size) => loadGroups(1, size)"
            @current-change="loadGroups"
          />
        </div>
        <div v-show="targetTab === 'search'" class="tab-panel">
          <div class="target-search-row"
            ><span>机构名称</span
            ><kui-input
              v-model="orgKeyword"
              placeholder="请输入"
              @keyup.enter="queryOrgResults"
            /><kui-button type="primary" @click="queryOrgResults">查询</kui-button></div
          >
          <el-table
            :data="orgSearchResults"
            class="plain-table"
            height="510"
            row-key="orgCode"
            empty-text="请输入关键词搜索机构"
          >
            <el-table-column width="56">
              <template #header><el-checkbox :model-value="allSearchSelected" :indeterminate="someSearchSelected && !allSearchSelected" @change="toggleAllSearch" /></template>
              <template #default="{ row }"
                ><el-checkbox
                  :model-value="isSelected(row.orgCode)"
                  @change="(checked) => toggleOrg(row, checked)" /></template
            ></el-table-column>
            <el-table-column prop="orgName" label="机构名称" min-width="220" />
            <el-table-column label="机构类型" min-width="130"
              ><template #default="{ row }">{{ row.orgType || "机构" }}</template></el-table-column
            >
            <el-table-column prop="orgCode" label="统一编码" min-width="160" />
          </el-table>
        </div>
        <div v-show="targetTab === 'import'" class="tab-panel import-tab-panel">
          <div class="import-paste-grid">
            <button type="button" class="upload-panel" @click="importInputRef?.click()"
              ><img class="upload-image" :src="uploadIcon" alt="" /><span>点击或拖拽上传机构名单 Excel</span
              ><small>需包含“机构名称”或“机构代码”列；当前可导入 csv/txt，Excel 可复制后粘贴解析</small></button
            >
            <kui-input
              v-model="pasteText"
              class="paste-box"
              type="textarea"
              :rows="8"
              placeholder="请粘贴机构名称"
            />
          </div>
          <input
            ref="importInputRef"
            class="file-input"
            type="file"
            accept=".csv,.txt"
            @change="handleFileChange"
          />
          <div class="import-actions"
            ><kui-button type="primary" @click="parsePasteOrgs"><img class="button-icon" :src="parseIcon" alt="" />解析名单</kui-button>
            <kui-button class="template-download-button" plain @click="downloadOrgTemplate"><img class="button-icon" :src="downloadIcon" alt="" />下载模板</kui-button>
            </div
          >
          <el-table
            :data="importResults"
            class="plain-table import-table"
            height="390"
            row-key="orgCode"
            empty-text="请上传或粘贴机构名单后解析"
          >
            <el-table-column width="56">
              <template #header><el-checkbox :model-value="allImportSelected" :indeterminate="someImportSelected && !allImportSelected" @change="toggleAllImport" /></template>
              <template #default="{ row }"
                ><el-checkbox
                  :model-value="isSelected(row.orgCode)"
                  @change="(checked) => toggleOrg(row, checked)" /></template
            ></el-table-column>
            <el-table-column prop="orgName" label="机构名称" min-width="220" />
            <el-table-column prop="orgType" label="机构类型" min-width="130" />
            <el-table-column prop="orgCode" label="统一编码" min-width="160" />
          </el-table>
        </div>
      </div>
      <aside class="selected-summary">
        <div class="selected-head"
          ><span>已选汇总</span><button type="button" @click="clearTargets">清空</button></div
        >
        <div class="selected-tags"
          ><span v-for="org in modelValue" :key="org.orgCode" class="selected-tag"
            >{{ org.orgName }}<button type="button" @click="removeOrg(org.orgCode)">×</button></span
          ></div
        >
      </aside>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { computed, onMounted, ref } from "vue";
  import { ElMessage } from "element-plus";
  import {
    getGroupDetail,
    normalizePageResult,
    queryGroupPage,
    searchOrg,
    unwrapResponseData,
  } from "../services/api";
  import { currentRoleType } from "../services/user";
  import uploadIcon from "../images/Upload.svg";
  import parseIcon from "../images/Parse.svg";
  import downloadIcon from "../images/Download.svg";

  const props = defineProps<{ modelValue: any[] }>();
  const emit = defineEmits<{ (event: "update:modelValue", value: any[]): void }>();
  const targetTabs = [
    { label: "选择分组", value: "group" },
    { label: "搜索机构", value: "search" },
    { label: "导入/粘贴", value: "import" },
  ];
  const targetTab = ref("group");
  const groupLoading = ref(false);
  const groupList = ref<any[]>([]);
  const groupCurrentPage = ref(1);
  const groupPageSize = ref(10);
  const groupTotal = ref(0);
  const selectedGroupIds = ref<string[]>([]);
  const selectedGroupOrgCodes = new Map<string, Set<string>>();
  const orgKeyword = ref("");
  const orgSearchResults = ref<any[]>([]);
  const pasteText = ref("");
  const importResults = ref<any[]>([]);
  const importInputRef = ref<HTMLInputElement>();
  const modelValue = computed(() => props.modelValue || []);
  const allPageGroupsSelected = computed(() => groupList.value.length > 0 && groupList.value.every((group) => selectedGroupIds.value.includes(group.groupId)));
  const somePageGroupsSelected = computed(() => groupList.value.some((group) => selectedGroupIds.value.includes(group.groupId)));
  const allSearchSelected = computed(() => orgSearchResults.value.length > 0 && orgSearchResults.value.every((org) => isSelected(org.orgCode)));
  const someSearchSelected = computed(() => orgSearchResults.value.some((org) => isSelected(org.orgCode)));
  const allImportSelected = computed(() => importResults.value.length > 0 && importResults.value.every((org) => isSelected(org.orgCode)));
  const someImportSelected = computed(() => importResults.value.some((org) => isSelected(org.orgCode)));
  const updateTargets = (value: any[]) => emit("update:modelValue", value);
  const normalizeOrg = (org: any) => ({
    orgCode: org.orgCode,
    orgName: org.orgName,
    orgType: org.orgType || "",
    csrcRegionName: org.csrcRegionName || "",
  });
  const isSelected = (code: string) => modelValue.value.some((item) => item.orgCode === code);
  const addOrg = (org: any) =>
    !isSelected(org.orgCode) && updateTargets([...modelValue.value, normalizeOrg(org)]);
  const addOrgs = (orgs: any[]) => {
    const merged = new Map(modelValue.value.map((org) => [org.orgCode, org]));
    orgs.forEach((org) => { if (org?.orgCode) merged.set(org.orgCode, normalizeOrg(org)); });
    updateTargets(Array.from(merged.values()));
  };
  const removeOrgs = (orgs: any[]) => {
    const codes = new Set(orgs.map((org) => org.orgCode));
    updateTargets(modelValue.value.filter((org) => !codes.has(org.orgCode)));
  };
  const removeOrg = (code: string) =>
    updateTargets(modelValue.value.filter((item) => item.orgCode !== code));
  const clearTargets = () => {
    selectedGroupIds.value = [];
    selectedGroupOrgCodes.clear();
    updateTargets([]);
  };
  const toggleOrg = (org: any, checked: any) => (checked ? addOrg(org) : removeOrg(org.orgCode));
  const toggleAllSearch = (checked: any) => checked ? addOrgs(orgSearchResults.value) : removeOrgs(orgSearchResults.value);
  const toggleAllImport = (checked: any) => checked ? addOrgs(importResults.value) : removeOrgs(importResults.value);
  const loadGroups = async (pageNum = groupCurrentPage.value, pageSize = groupPageSize.value) => {
    groupLoading.value = true;
    try {
      const { rows, total } = normalizePageResult(await queryGroupPage({ pageNum, pageSize }));
      groupList.value = rows;
      groupTotal.value = total;
      groupCurrentPage.value = pageNum;
      groupPageSize.value = pageSize;
    } finally {
      groupLoading.value = false;
    }
  };
  const toggleGroup = async (group: any, checked: any) => {
    const orgs = unwrapResponseData(await getGroupDetail(group.groupId)).orgs || [];
    selectedGroupOrgCodes.set(group.groupId, new Set(orgs.map((org) => org.orgCode).filter(Boolean)));
    if (checked) {
      selectedGroupIds.value = Array.from(new Set([...selectedGroupIds.value, group.groupId]));
      addOrgs(orgs);
    } else {
      selectedGroupIds.value = selectedGroupIds.value.filter((id) => id !== group.groupId);
      selectedGroupOrgCodes.delete(group.groupId);
      const codes = new Set(orgs.map((org) => org.orgCode));
      const retainedCodes = new Set<string>();
      selectedGroupIds.value.forEach((id) => selectedGroupOrgCodes.get(id)?.forEach((code) => retainedCodes.add(code)));
      updateTargets(modelValue.value.filter((org) => !codes.has(org.orgCode) || retainedCodes.has(org.orgCode)));
    }
  };
  const toggleAllGroups = async (checked: any) => {
    const groups = groupList.value;
    const details = await Promise.all(groups.map((group) => getGroupDetail(group.groupId)));
    const orgs = details.flatMap((res) => unwrapResponseData(res).orgs || []);
    if (checked) {
      groups.forEach((group, index) => {
        const groupOrgs = unwrapResponseData(details[index]).orgs || [];
        selectedGroupOrgCodes.set(group.groupId, new Set(groupOrgs.map((org) => org.orgCode).filter(Boolean)));
      });
      selectedGroupIds.value = Array.from(new Set([...selectedGroupIds.value, ...groups.map((group) => group.groupId)]));
      addOrgs(orgs);
    } else {
      const currentIds = new Set(groups.map((group) => group.groupId));
      selectedGroupIds.value = selectedGroupIds.value.filter((id) => !currentIds.has(id));
      groups.forEach((group) => selectedGroupOrgCodes.delete(group.groupId));
      const retainedCodes = new Set<string>();
      selectedGroupIds.value.forEach((id) => selectedGroupOrgCodes.get(id)?.forEach((code) => retainedCodes.add(code)));
      const removableOrgs = orgs.filter((org) => !retainedCodes.has(org.orgCode));
      removeOrgs(removableOrgs);
    }
  };
  const queryOrgResults = async () => {
    if (!orgKeyword.value.trim()) {
      ElMessage.warning("请输入机构名称或机构编码");
      return;
    }
    const payload = unwrapResponseData(
      await searchOrg({ keyword: orgKeyword.value.trim(), roleType: currentRoleType() }),
    );
    orgSearchResults.value = Array.isArray(payload)
      ? payload
      : payload.rows || payload.data || payload.list || [];
  };
  const parseText = async (text: string) => {
    const parsedOrgs: any[] = [];
    const lines = text
      .split(/\r?\n/)
      .map((line) => line.trim())
      .filter(Boolean);
    for (const line of lines) {
      let cells = line.split(/\t|,|，|;|；/).map((item) => item.trim()).filter(Boolean);
      if (cells.length === 1) cells = line.split(/\s+/).map((item) => item.trim()).filter(Boolean);
      let org: any;
      if (cells.length >= 2) {
        org = {
          orgCode: cells[0],
          orgName: cells[1],
          orgType: cells[2] || "",
          csrcRegionName: cells[3] || "",
        };
      } else {
        const payload = unwrapResponseData(await searchOrg({ keyword: cells[0] || line, roleType: currentRoleType() }));
        const rows = Array.isArray(payload) ? payload : payload.rows || payload.data || payload.list || [];
        org = rows[0];
      }
      if (org?.orgCode && !parsedOrgs.some((item) => item.orgCode === org.orgCode)) parsedOrgs.push(org);
    }
    importResults.value = parsedOrgs;
    ElMessage.success(`已解析 ${parsedOrgs.length} 个机构，请勾选后加入汇总`);
  };
  const handleFileChange = async () => {
    const file = importInputRef.value?.files?.[0];
    if (!file) return;
    if (!/\.(csv|txt)$/i.test(file.name)) {
      ElMessage.warning("当前支持 csv/txt 导入，Excel 文件可直接复制后粘贴解析");
      importInputRef.value!.value = "";
      return;
    }
    await parseText(await file.text());
    importInputRef.value!.value = "";
  };
  const parsePasteOrgs = async () => { await parseText(pasteText.value); pasteText.value = ""; };
  const downloadOrgTemplate = () => {
    const blob = new Blob(["\ufeff机构编码\t机构名称\t机构类型\n100001\t中信证券股份有限公司\t证券公司"], { type: "application/vnd.ms-excel;charset=utf-8" });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob); link.download = "下发机构名单模板.xls"; link.click(); URL.revokeObjectURL(link.href);
  };
  const groupTagLabels: Record<string, string> = {
    SYSTEM: "系统",
    CUSTOM: "自定义",
    SPECIAL: "专项",
  };
  const groupTagLabel = (value = "") => groupTagLabels[value] || value || "-";
  const formatDateTime = (value: any) => {
    if (!value) return "-";
    return String(value).replace("T", " ").slice(0, 19);
  };
  const reset = () => {
    targetTab.value = "group";
    selectedGroupIds.value = [];
    selectedGroupOrgCodes.clear();
    orgKeyword.value = "";
    orgSearchResults.value = [];
    pasteText.value = "";
    importResults.value = [];
    if (importInputRef.value) importInputRef.value.value = "";
    updateTargets([]);
    loadGroups(1, 10);
  };
  defineExpose({ reset });
  onMounted(() => loadGroups());
</script>

<style lang="scss" scoped>
  .target-top,
  .selected-head,
  .target-search-row,
  .import-actions {
    display: flex;
    align-items: center;
  }
  .target-top {
    justify-content: space-between;
    margin-bottom: 14px;
  }
  .target-title {
    font-size: 16px;
    font-weight: 700;
  }
  .target-title span {
    display: inline-block;
    width: 4px;
    height: 16px;
    margin-right: 8px;
    background: #3573f3;
    vertical-align: -2px;
  }
  .target-tabs {
    display: flex;
    gap: 0;
    margin-bottom: 0;
    overflow: hidden;
    border-radius: 4px;
  }
  .target-tab {
    position: relative;
    min-height: 28px;
    padding: 0 16px;
    margin-left: -1px;
    border: 1px solid #dcdfe6;
    border-radius: 0;
    background: #fff;
    color: #909399;
    font-size: 14px;
    font-weight: 400;
  }
  .target-tab:first-child {
    margin-left: 0;
    border-radius: 4px 0 0 4px;
  }
  .target-tab:last-child {
    border-radius: 0 4px 4px 0;
  }
  .target-tab.active {
    z-index: 1;
    border-color: #3573f3;
    background: #fff;
    color: #3573f3;
  }
  .target-body {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 378px;
    gap: 22px;
  }
  .target-main {
    min-width: 0;
  }
  .tab-panel {
    margin-bottom: 0;
  }
  .pagination-bar {
    justify-content: flex-end;
    height: 50px;
  }
  .selected-summary {
    min-height: 558px;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
  }
  .selected-head {
    justify-content: space-between;
    min-height: 42px;
    margin: 0;
    padding: 0 16px;
    border-bottom: 1px solid #ebeef5;
    font-weight: 500;
  }
  .selected-head button,
  .selected-tag button {
    padding: 0;
    border: 0;
    background: transparent;
    color: inherit;
    cursor: pointer;
  }
  .selected-head button {
    color: #3573f3;
  }
  .selected-tags {
    display: flex;
    flex-wrap: wrap;
    align-content: flex-start;
    gap: 8px;
    padding: 16px;
  }
  .selected-tag {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    min-height: 26px;
    padding: 0 8px;
    border-radius: 2px;
    background: #e7f7ef;
    color: #24a260;
    font-size: 13px;
  }
  .target-search-row {
    gap: 8px;
    margin-bottom: 14px;
  }
  .target-search-row :deep(.el-input) {
    flex: none;
    width: 320px;
  }
  .import-paste-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 16px;
  }
  .import-paste-grid .upload-panel,
  .import-paste-grid .paste-box :deep(textarea) {
    min-height: 220px !important;
  }
  .upload-panel {
    display: flex;
    width: 100%;
    min-height: 220px;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    gap: 6px;
    padding: 14px;
    border: 1px dashed #b7c6dd;
    border-radius: 6px;
    background: #f8fbff;
    color: #374151;
    box-sizing: border-box;
  }
  .paste-box,
  .paste-box :deep(.el-textarea),
  .paste-box :deep(textarea) {
    width: 100%;
    box-sizing: border-box;
  }
  .upload-panel img {
    width: 42px;
    height: 42px;
  }
  .upload-panel small {
    margin-top: 8px;
    padding: 0 14px;
    text-align: center;
  }
  .file-input {
    display: none;
  }
  .import-actions {
    gap: 8px;
    margin-top: 12px;
  }
  .button-icon {
    width: 12px;
    height: 12px;
    margin-right: 4px;
  }
  .template-download-button {
    border-color: #3573f3 !important;
    background: #fff !important;
    color: #3573f3 !important;
  }
  .import-table {
    width: 100%;
    margin-top: 14px;
  }
  :deep(.plain-table th.el-table__cell) {
    height: 38px;
    padding: 0;
    background: #f7f7f8;
    color: #303133;
    font-weight: 600;
  }
  :deep(.plain-table .el-table__cell) {
    padding: 6px 0;
    border-bottom-color: #e8edf5;
  }
  @media (max-width: 1100px) {
    .target-body {
      grid-template-columns: 1fr;
    }
    .selected-summary {
      min-height: 180px;
    }
  }
</style>
