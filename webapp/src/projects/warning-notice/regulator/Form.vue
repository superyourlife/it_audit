<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="warning-form" v-loading="pageLoading" element-loading-text="页面加载中...">
      <div class="wn-form-head">
        <h1>{{ formModel.noticeId ? "编辑通报" : "新建通报" }}</h1>
        <div class="page-actions">
          <kui-button @click="goBack" type="default">返回列表</kui-button>
          <kui-button type="primary" :loading="publishLoading" @click="openPublish">发送通报</kui-button>
        </div>
      </div>

      <div class="form-layout">
        <main class="form-main">
          <section class="form-card notice-info-card">
            <div class="card-title"><span class="title-mark"></span>通报信息</div>
            <div class="form-grid">
              <div class="form-item">
                <label><span class="required">*</span>通报标题</label>
                <kui-input v-model="formModel.title" placeholder="请输入通报标题" maxlength="200" show-word-limit />
              </div>

              <div class="form-item">
                <label><span class="required">*</span>通报类型</label>
                <kui-select v-model="formModel.noticeType" :options="noticeTypeOptions" placeholder="请选择通报类型" />
              </div>

              <div class="form-item">
                <label><span class="required">*</span>紧急程度</label>
                <kui-select v-model="formModel.urgencyLevel" :options="urgencyOptions" placeholder="请选择紧急程度" />
              </div>

              <div v-if="formModel.noticeType !== 'OTHER'" class="form-item">
                <label><span class="required">*</span>是否要求机构反馈</label>
                <kui-select v-model="formModel.feedbackRequired" :options="feedbackRequiredOptions" placeholder="请选择反馈要求" />
              </div>

              <div class="form-item deadline-item">
                <label>反馈截止时间</label>
                <div class="deadline-control">
                  <kui-date
                    v-model="formModel.deadlineTime"
                    type="date"
                    value-format="YYYY-MM-DD"
                    placeholder="请选择反馈截止时间"
                    :disabled="isLongTerm"
                  />
                  <kui-checkbox v-model="isLongTerm" label="不设置截止日期（长期有效）" class="deadline-checkbox" />
                </div>
              </div>

              <div class="form-item">
                <label>是否需要科技司审核</label>
                <kui-select
                  v-model="specialNoticeSelection"
                  :options="specialNoticeOptions"
                  placeholder="请选择"
                  clearable
                />
              </div>

              <div class="form-item">
                <label>一键抄送</label>
                <kui-select
                  v-model="formModel.ccTargets"
                  :options="ccTargetOptions"
                  placeholder="请选择抄送机构"
                  multiple
                  filterable
                  clearable
                />
              </div>

              <div class="form-item reminder-combined">
                <label>自定义提醒</label>
                <div class="reminder-controls">
                  <div class="custom-remind-row">
                    <kui-select v-model="formModel.customRemindType" :options="customRemindTypeOptions" placeholder="请选择" />
                    <kui-input v-model="formModel.customRemindValue" type="number" placeholder="数值" />
                    <kui-select v-model="formModel.customRemindUnit" :options="customRemindUnitOptions" placeholder="单位" />
                  </div>
                  <label v-for="node in remindNodeOptions" :key="node.value" class="remind-node-option">
                    <input type="checkbox" :checked="selectedRemindNodes.includes(node.value)" @change="toggleRemindNode(node.value)" />
                    <span>{{ node.label }}</span>
                  </label>
                </div>
              </div>
            </div>
          </section>

          <section class="form-card">
            <div class="card-title"><span class="title-mark"></span>通报正文</div>
            <kui-input
              v-model="formModel.content"
              class="notice-content-editor"
              type="textarea"
              :rows="8"
              maxlength="5000"
              show-word-limit
              placeholder="请输入通报正文"
            />
          </section>

          <section v-if="formModel.noticeType === 'OTHER'" class="form-card">
            <div class="card-title"><span class="title-mark"></span>自定义表单</div>
            <form-designer v-model="customForm" @loading="formLoading = $event"/>
          </section>

          <section class="form-card attachment-card">
            <div class="card-title"><span class="title-mark"></span>附件</div>
            <attachment-list v-model="formModel.attachments" />
          </section>
        </main>

        <aside class="form-side">
          <section class="form-card side-card target-section">
            <div class="target-top">
              <div class="card-title"><span class="title-mark"></span>下发对象</div>
              <div class="target-tabs">
              <button v-for="tab in targetTabs" :key="tab.value" type="button" :class="['target-tab', { active: targetTab === tab.value }]" @click="targetTab = tab.value">
                {{ tab.label }}
              </button>
              </div>
            </div>

            <div class="target-body">
              <div class="target-main">
                <div v-show="targetTab === 'group'" class="tab-panel">
                  <el-table v-loading="groupLoading" :data="groupList" class="plain-table" height="510" row-key="groupId">
                    <el-table-column width="56">
                      <template #header>
                        <el-checkbox
                          :model-value="allPageGroupsSelected"
                          :indeterminate="somePageGroupsSelected && !allPageGroupsSelected"
                          @change="toggleAllGroups"
                        />
                      </template>
                      <template #default="{ row }">
                        <el-checkbox :model-value="selectedGroupIds.includes(row.groupId)" @change="(checked) => toggleGroup(row, checked)" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="groupName" label="分组名称" min-width="220" />
                    <el-table-column label="机构数量" min-width="160">
                      <template #default="{ row }">{{ Number(row.orgCount || 0).toLocaleString() }}家</template>
                    </el-table-column>
                    <el-table-column label="分组标签" min-width="160">
                      <template #default="{ row }">{{ groupTagLabel(row.groupTag) }}</template>
                    </el-table-column>
                    <el-table-column label="更新时间" min-width="180">
                      <template #default="{ row }">{{ formatDateTimeText(row.updateTime || row.createTime) }}</template>
                    </el-table-column>
                  </el-table>
                  <el-pagination
                    v-model:current-page="groupCurrentPage"
                    v-model:page-size="groupPageSize"
                    class="pagination-bar"
                    layout="total, sizes, prev, pager, next, jumper"
                    :page-sizes="pageSizes"
                    :total="groupTotal"
                    @size-change="handleGroupPageSizeChange"
                    @current-change="loadGroups"
                  />
                </div>

                <div v-show="targetTab === 'search'" class="tab-panel">
                  <div class="search-row target-search-row">
                    <span>机构名称</span>
                    <kui-input v-model="orgKeyword" placeholder="请输入" @keyup.enter="queryOrgResults" />
                    <kui-button type="primary" @click="queryOrgResults">查询</kui-button>
                  </div>
                  <el-table :data="orgSearchResults" class="plain-table org-search-table" height="510" row-key="orgCode" empty-text="请输入关键词搜索机构">
                    <el-table-column width="56">
                      <template #header>
                        <el-checkbox
                          :model-value="allSearchOrgsSelected"
                          :indeterminate="someSearchOrgsSelected && !allSearchOrgsSelected"
                          @change="toggleAllSearchOrgs"
                        />
                      </template>
                      <template #default="{ row }">
                        <el-checkbox :model-value="isTargetSelected(row.orgCode)" @change="(checked) => toggleSearchOrg(row, checked)" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="orgName" label="机构名称" min-width="280" />
                    <el-table-column label="机构类型" min-width="180">
                      <template #default="{ row }">{{ row.orgType || "机构" }}</template>
                    </el-table-column>
                    <el-table-column prop="orgCode" label="统一编码" min-width="200" />
                  </el-table>
                </div>

                <div v-show="targetTab === 'import'" class="tab-panel">
                  <div class="import-paste-grid">
                    <button type="button" class="upload-panel" @click="chooseOrgImportFile">
                      <img class="upload-image" :src="uploadIcon" alt="" />
                      <span>点击或拖拽上传机构名单 Excel</span>
                      <small>需包含“机构名称”或“机构代码”列；当前可导入 csv/txt，Excel 可复制后粘贴解析</small>
                    </button>
                    <kui-input v-model="pasteText" class="paste-box" type="textarea" :rows="8" placeholder="请粘贴机构名称" />
                  </div>
                  <input ref="importInputRef" class="file-input" type="file" accept=".csv,.txt" @change="handleOrgFileChange" />
                  <div class="import-actions">
                    <kui-button type="primary" @click="parsePasteOrgs"><img class="button-icon" :src="parseIcon" alt="" />解析名单</kui-button>
                    <kui-button @click="downloadOrgTemplate" plain><img class="button-icon" :src="downloadIcon" alt="" />下载模板</kui-button>
                  </div>
                  <el-table :data="importOrgResults" class="plain-table import-org-table" height="390" row-key="orgCode" empty-text="请上传或粘贴机构名单后解析">
                    <el-table-column width="56">
                      <template #header>
                        <el-checkbox
                          :model-value="allImportOrgsSelected"
                          :indeterminate="someImportOrgsSelected && !allImportOrgsSelected"
                          @change="toggleAllImportOrgs"
                        />
                      </template>
                      <template #default="{ row }">
                        <el-checkbox :model-value="isTargetSelected(row.orgCode)" @change="(checked) => toggleImportOrg(row, checked)" />
                      </template>
                    </el-table-column>
                    <el-table-column prop="orgName" label="机构名称" min-width="280" />
                    <el-table-column label="机构类型" min-width="180">
                      <template #default="{ row }">{{ row.orgType || "机构" }}</template>
                    </el-table-column>
                    <el-table-column prop="orgCode" label="统一编码" min-width="200" />
                  </el-table>
                </div>
              </div>

              <aside class="selected-summary">
                <div class="selected-head">
                  <span>已选汇总</span>
                  <button type="button" @click="clearTargets">清空</button>
                </div>
                <div class="selected-tags">
                  <span v-for="org in formModel.targetOrgs" :key="org.orgCode" class="selected-tag green">{{ org.orgName }}<button type="button" @click="removeTargetOrg(org)">×</button></span>
                </div>
              </aside>
            </div>
          </section>
        </aside>
      </div>
    </div>

    <kui-dialog v-model="publishVisible" title="发布确认" width="560px" :loading="publishLoading" :ok-callback="handlePublish">
      <kui-sform :model="publishPreview" :items="publishPreviewItems" />
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorForm">
  import { computed, onMounted, reactive, ref, watch } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { useTabs } from "@szkingdom.koca/template/hooks";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { formatDateTimeText, getGroupDetail, getRegulatorDetail, normalizePageResult, publishNotice, queryGroupPage, searchOrg, searchRegulatorCcInfo, unwrapResponseData } from "../services/api";
  import AttachmentList from "../components/AttachmentList.vue";
  import FormDesigner from "../custom-form/FormDesigner.vue";
  import { emptyNoticeForm } from "../custom-form/types";
  const customForm = ref(emptyNoticeForm());
  const formLoading = ref(false);
  import { noticeTypeOptions, urgencyOptions } from "../constants/options";
  import { currentOrgCode, currentOrgName, currentRoleType } from "../services/user";
  import uploadIcon from "../images/Upload.svg";
  import parseIcon from "../images/Parse.svg";
  import downloadIcon from "../images/Download.svg";

  const route = useRoute();
  const router = useRouter();
  const { getCurrentTab, close } = useTabs(router);
  const importInputRef = ref<HTMLInputElement>();
  const pageLoading = ref(false);
  const publishVisible = ref(false);
  const publishLoading = ref(false);
  const pasteText = ref("");
  const targetTableKey = ref(0);
  const targetTab = ref("group");
  const orgKeyword = ref("");
  const orgSearchResults = ref<any[]>([]);
  const importOrgResults = ref<any[]>([]);
  const groupList = ref<any[]>([]);
  const selectedGroupRows = ref<any[]>([]);
  const selectedGroupOrgCodes = new Map<string, Set<string>>();
  const groupLoading = ref(false);
  const groupCurrentPage = ref(1);
  const groupPageSize = ref(10);
  const groupTotal = ref(0);
  const pageSizes = [10, 20, 50, 100];
  const selectedGroupIds = ref<string[]>([]);
  const selectedRemindNodes = ref<string[]>(["D7", "D3", "D1"]);
  const ccTargetOptions = ref<{ label: string; value: string }[]>([]);

  const formModel = reactive({
    noticeId: "",
    title: "",
    noticeType: "NETWORK_RISK",
    urgencyLevel: "NORMAL",
    feedbackRequired: "REQUIRED",
    longTermFlag: "0",
    deadlineTime: "",
    techAuditRequired: "0",
    ccTargets: [] as string[],
    importantFlag: "0",
    remindNodes: "D7,D3,D1",
    customRemindType: "BEFORE_DEADLINE",
    customRemindValue: "",
    customRemindUnit: "HOUR",
    customRemindContent: "",
    content: "",
    targetScopeDesc: "",
    publisherRoleType: currentRoleType(),
    publisherAgencyCode: currentOrgCode(),
    publisherAgencyName: currentOrgName(),
    targetOrgs: [] as any[],
    attachments: [] as any[],
  });

  const initialFormModel = {
    noticeId: "",
    title: "",
    noticeType: "NETWORK_RISK",
    urgencyLevel: "NORMAL",
    feedbackRequired: "REQUIRED",
    longTermFlag: "0",
    deadlineTime: "",
    techAuditRequired: "0",
    ccTargets: [] as string[],
    importantFlag: "0",
    remindNodes: "D7,D3,D1",
    customRemindType: "BEFORE_DEADLINE",
    customRemindValue: "",
    customRemindUnit: "HOUR",
    customRemindContent: "",
    content: "",
    targetScopeDesc: "",
    publisherRoleType: currentRoleType(),
    publisherAgencyCode: currentOrgCode(),
    publisherAgencyName: currentOrgName(),
    targetOrgs: [] as any[],
    attachments: [] as any[],
  };


  const feedbackRequiredOptions = [
    { label: "必须反馈", value: "REQUIRED" },
    { label: "可选反馈", value: "OPTIONAL" },
  ];

  const remindNodeOptions = [
    { label: "截止前 7 天", value: "D7", tag: "自动提醒", tagType: "" },
    { label: "截止前 3 天", value: "D3", tag: "自动提醒", tagType: "" },
    { label: "截止前 24 小时", value: "D1", tag: "重点提醒", tagType: "orange" },
    { label: "截止前 2 小时", value: "H2", tag: "可选", tagType: "gray" },
  ];

  const customRemindTypeOptions = [
    { label: "截止前", value: "BEFORE_DEADLINE" },
    { label: "下发后", value: "AFTER_PUBLISH" },
  ];

  const customRemindUnitOptions = [
    { label: "小时", value: "HOUR" },
    { label: "天", value: "DAY" },
  ];

  const targetTabs = [
    { label: "选择分组", value: "group" },
    { label: "搜索机构", value: "search" },
    { label: "导入/粘贴", value: "import" },
  ];

  const isLongTerm = computed({
    get: () => formModel.longTermFlag === "1",
    set: (checked: boolean) => {
      formModel.longTermFlag = checked ? "1" : "0";
      if (checked) {
        formModel.deadlineTime = "";
      }
    },
  });

  const specialNoticeOptions = [
    { label: "发送后先提交科技司审核", value: "TECH_AUDIT" },
  ];

  const specialNoticeSelection = computed({
    get: () => (formModel.techAuditRequired === "1" ? "TECH_AUDIT" : ""),
    set: (value: string) => {
      formModel.techAuditRequired = value === "TECH_AUDIT" ? "1" : "0";
    },
  });

  const optionLabel = (options: any[], value: string) => options.find((item) => item.value === value)?.label || value || "-";
  const urgencyLabel = computed(() => optionLabel(urgencyOptions, formModel.urgencyLevel));
  const feedbackRequiredLabel = computed(() => optionLabel(feedbackRequiredOptions, formModel.feedbackRequired));
  const deadlinePreview = computed(() => (isLongTerm.value ? "长期有效" : formModel.deadlineTime || "未设置"));

  const publishPreview = computed(() => ({
    orgCount: formModel.targetOrgs.length,
    feedbackRequired: formModel.noticeType === "OTHER" ? "在线填报" : feedbackRequiredLabel.value,
    deadlineTime: deadlinePreview.value,
    urgencyLevel: urgencyLabel.value,
    attachmentCount: formModel.attachments.length,
  }));

  const publishPreviewItems = [
    { prop: "orgCount", label: "下发机构数" },
    { prop: "feedbackRequired", label: "反馈要求" },
    { prop: "deadlineTime", label: "反馈截止" },
    { prop: "urgencyLevel", label: "紧急程度" },
    { prop: "attachmentCount", label: "附件数量" },
  ];

  const normalizeList = (res: any) => {
    const payload = unwrapResponseData(res);
    if (Array.isArray(payload)) {
      return payload;
    }
    const rows = payload.data || payload.list || payload.records || payload.rows || [];
    return Array.isArray(rows) ? rows : [];
  };

  const groupTagLabels: Record<string, string> = { SYSTEM: "系统", CUSTOM: "自定义", SPECIAL: "专项" };
  const groupTagLabel = (value = "") => groupTagLabels[value] || value || "-";
  const allPageGroupsSelected = computed(() => groupList.value.length > 0 && groupList.value.every((group) => selectedGroupIds.value.includes(group.groupId)));
  const somePageGroupsSelected = computed(() => groupList.value.some((group) => selectedGroupIds.value.includes(group.groupId)));

  const loadGroups = async (pageNum = groupCurrentPage.value, size = groupPageSize.value) => {
    groupLoading.value = true;
    try {
      const res = await queryGroupPage({ pageNum, pageSize: size });
      const pageResult = normalizePageResult(res);
      groupList.value = pageResult.rows;
      groupTotal.value = pageResult.total;
      groupCurrentPage.value = pageNum;
      groupPageSize.value = size;
    } finally {
      groupLoading.value = false;
    }
  };

  const handleGroupPageSizeChange = (size: number) => loadGroups(1, size);

  const queryOrgResults = async () => {
    if (!orgKeyword.value) {
      ElMessage.warning("请输入机构名称或机构编码");
      return;
    }
    const res = await searchOrg({ keyword: orgKeyword.value, roleType: currentRoleType() });
    orgSearchResults.value = normalizeList(res);
  };

  const isTargetSelected = (orgCode: string) => formModel.targetOrgs.some((item) => item.orgCode === orgCode);
  const allSearchOrgsSelected = computed(() => orgSearchResults.value.length > 0 && orgSearchResults.value.every((org) => isTargetSelected(org.orgCode)));
  const someSearchOrgsSelected = computed(() => orgSearchResults.value.some((org) => isTargetSelected(org.orgCode)));
  const allImportOrgsSelected = computed(() => importOrgResults.value.length > 0 && importOrgResults.value.every((org) => isTargetSelected(org.orgCode)));
  const someImportOrgsSelected = computed(() => importOrgResults.value.some((org) => isTargetSelected(org.orgCode)));


  const appendTargetOrg = (org) => {
    if (!org.orgCode) {
      return false;
    }
    const exists = isTargetSelected(org.orgCode);
    if (!exists) {
      formModel.targetOrgs.push({
        orgCode: org.orgCode,
        orgName: org.orgName,
        orgType: org.orgType || "",
        csrcRegionName: org.csrcRegionName || "",
      });
      refreshTargetTable();
      return true;
    }
    return false;
  };

  const appendGroupOrgs = async (group, showMessage = true) => {
    if (!group.groupId) {
      return;
    }
    const res = await getGroupDetail(group.groupId);
    const detail = unwrapResponseData(res);
    const orgs = detail.orgs || [];
    selectedGroupOrgCodes.set(group.groupId, new Set(orgs.map((org) => org.orgCode).filter(Boolean)));
    let added = 0;
    orgs.forEach((org) => {
      if (appendTargetOrg(org)) {
        added += 1;
      }
    });
    if (!selectedGroupIds.value.includes(group.groupId)) {
      selectedGroupIds.value.push(group.groupId);
      selectedGroupRows.value.push(group);
    }
    if (showMessage) {
      ElMessage.success(`已从分组加入 ${added} 个机构`);
    }
  };

  const removeGroupOrgs = async (group) => {
    let orgCodes = selectedGroupOrgCodes.get(group.groupId);
    if (!orgCodes) {
      const res = await getGroupDetail(group.groupId);
      const detail = unwrapResponseData(res);
      orgCodes = new Set((detail.orgs || []).map((org) => org.orgCode).filter(Boolean));
    }
    selectedGroupOrgCodes.delete(group.groupId);
    const retainedOrgCodes = new Set<string>();
    selectedGroupIds.value.forEach((groupId) => {
      selectedGroupOrgCodes.get(groupId)?.forEach((orgCode) => retainedOrgCodes.add(orgCode));
    });
    formModel.targetOrgs = formModel.targetOrgs.filter((org) => !orgCodes?.has(org.orgCode) || retainedOrgCodes.has(org.orgCode));
    refreshTargetTable();
  };

  const toggleGroup = async (group, checked: boolean | string | number) => {
    if (Boolean(checked)) {
      await appendGroupOrgs(group);
      return;
    }
    selectedGroupIds.value = selectedGroupIds.value.filter((groupId) => groupId !== group.groupId);
    selectedGroupRows.value = selectedGroupRows.value.filter((item) => item.groupId !== group.groupId);
    await removeGroupOrgs(group);
  };

  const toggleAllGroups = async (checked: boolean | string | number) => {
    if (Boolean(checked)) {
      const unselectedGroups = groupList.value.filter((group) => !selectedGroupIds.value.includes(group.groupId));
      await Promise.all(unselectedGroups.map((group) => appendGroupOrgs(group, false)));
      ElMessage.success(`已选择当前页 ${unselectedGroups.length} 个分组`);
      return;
    }
    const currentGroups = groupList.value.filter((group) => selectedGroupIds.value.includes(group.groupId));
    const currentGroupIds = new Set(currentGroups.map((group) => group.groupId));
    selectedGroupIds.value = selectedGroupIds.value.filter((groupId) => !currentGroupIds.has(groupId));
    selectedGroupRows.value = selectedGroupRows.value.filter((group) => !currentGroupIds.has(group.groupId));
    await Promise.all(currentGroups.map((group) => removeGroupOrgs(group)));
  };


  const clearTargets = () => {
    selectedGroupIds.value = [];
    selectedGroupRows.value = [];
    selectedGroupOrgCodes.clear();
    formModel.targetOrgs.splice(0);
    refreshTargetTable();
  };

  const removeTargetOrg = (row) => {
    const index = formModel.targetOrgs.findIndex((item) => item.orgCode === row?.orgCode);
    if (index === -1) {
      return;
    }
    formModel.targetOrgs.splice(index, 1);
    refreshTargetTable();
  };

  const toggleSearchOrg = (org, checked: boolean | string | number) => {
    if (Boolean(checked)) {
      appendTargetOrg(org);
      return;
    }
    removeTargetOrg(org);
  };

  const toggleAllSearchOrgs = (checked: boolean | string | number) => {
    if (Boolean(checked)) {
      orgSearchResults.value.forEach((org) => appendTargetOrg(org));
      return;
    }
    orgSearchResults.value.forEach((org) => removeTargetOrg(org));
  };

  const toggleImportOrg = (org, checked: boolean | string | number) => {
    toggleSearchOrg(org, checked);
  };

  const toggleAllImportOrgs = (checked: boolean | string | number) => {
    if (Boolean(checked)) {
      importOrgResults.value.forEach((org) => appendTargetOrg(org));
      return;
    }
    importOrgResults.value.forEach((org) => removeTargetOrg(org));
  };

  const refreshTargetTable = () => {
    targetTableKey.value += 1;
  };

  const toggleRemindNode = (value: string) => {
    if (selectedRemindNodes.value.includes(value)) {
      selectedRemindNodes.value = selectedRemindNodes.value.filter((item) => item !== value);
      return;
    }
    selectedRemindNodes.value = [...selectedRemindNodes.value, value];
  };

  const chooseOrgImportFile = () => {
    importInputRef.value?.click();
  };

  const handleOrgFileChange = async () => {
    const file = importInputRef.value?.files?.[0];
    if (!file) {
      return;
    }
    if (!/\.(csv|txt)$/i.test(file.name)) {
      ElMessage.warning("当前支持 csv/txt 导入，Excel 文件可直接复制后粘贴解析");
      importInputRef.value!.value = "";
      return;
    }
    const text = await file.text();
    await parseOrgText(text);
    importInputRef.value!.value = "";
  };

  const parsePasteOrgs = async () => {
    await parseOrgText(pasteText.value);
    pasteText.value = "";
  };

  const downloadOrgTemplate = () => {
    const template = "机构编码\t机构名称\t机构类型\n100001\t中信证券股份有限公司\t证券公司";
    const blob = new Blob([`\ufeff${template}`], { type: "application/vnd.ms-excel;charset=utf-8" });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = "下发机构名单模板.xls";
    link.click();
    URL.revokeObjectURL(link.href);
  };

  const parseOrgText = async (text: string) => {
    const lines = text
      .split(/\r?\n/)
      .map((line) => line.trim())
      .filter(Boolean);
    const parsedOrgs: any[] = [];
    let skipped = 0;
    for (const line of lines) {
      const org = await parseOrgLine(line);
      if (org?.orgCode) {
        if (!parsedOrgs.some((item) => item.orgCode === org.orgCode)) {
          parsedOrgs.push(org);
        }
      } else {
        skipped += 1;
      }
    }
    importOrgResults.value = parsedOrgs;
    ElMessage.success(`已解析 ${parsedOrgs.length} 个机构${skipped ? `，跳过 ${skipped} 条` : ""}，请勾选后加入汇总`);
  };

  const parseOrgLine = async (line: string) => {
    let cells = line
      .split(/\t|,|，|;|；/)
      .map((item) => item.trim())
      .filter(Boolean);
    if (cells.length === 1) {
      cells = line.split(/\s+/).map((item) => item.trim()).filter(Boolean);
    }
    if (cells.length >= 2) {
      return {
        orgCode: cells[0],
        orgName: cells[1],
        orgType: cells[2] || "",
        csrcRegionName: cells[3] || "",
      };
    }
    const keyword = cells[0] || line;
    const res = await searchOrg({ keyword, roleType: currentRoleType() });
    return normalizeList(res)[0] || null;
  };

  const syncRemindNodes = () => {
    formModel.remindNodes = selectedRemindNodes.value.join(",");
  };

  const openPublish = () => {
    const message = validateNotice(true);
    if (message) {
      ElMessage.warning(message);
      return;
    }
    publishVisible.value = true;
  };

  const handlePublish = async () => {
    if (publishLoading.value) {
      return;
    }
    publishLoading.value = true;
    try {
      const res = await publishNotice(buildNoticePayload());
      const publishResult = unwrapResponseData(res);
      const noticeId = publishResult?.noticeId ?? publishResult;
      formModel.noticeId = typeof noticeId === "string" || typeof noticeId === "number" ? String(noticeId) : formModel.noticeId;
      publishVisible.value = false;
      if (publishResult?.warningMessage) {
        await ElMessageBox.alert(publishResult.warningMessage, "发送提示", { type: "warning" });
      } else {
        ElMessage.success("通报已发布");
      }
      await closeCurrentAndReturn();
    } finally {
      publishLoading.value = false;
    }
  };

  const buildNoticePayload = () => {
    syncRemindNodes();
    const targetOrgs = formModel.targetOrgs.map((org) => ({
      orgCode: org.orgCode,
      orgName: org.orgName,
      orgType: org.orgType || "",
      csrcRegionName: org.csrcRegionName || "",
    }));
    return {
      ...formModel,
      customForm: formModel.noticeType === "OTHER" ? customForm.value : undefined,
      feedbackRequired: formModel.noticeType === "OTHER" ? "REQUIRED" : formModel.feedbackRequired,
      targetOrgs,
      ccTargets: [...formModel.ccTargets],
      targetScopeDesc: resolveTargetScopeDesc(),
      publisherRoleType: currentRoleType(),
      publisherAgencyCode: currentOrgCode(),
      publisherAgencyName: currentOrgName(),
      customRemindValue: formModel.customRemindValue ? Number(formModel.customRemindValue) : undefined,
      deadlineTime: isLongTerm.value ? undefined : formatDeadlineTime(formModel.deadlineTime),
    };
  };

  const resolveTargetScopeDesc = () => {
    const groupNames = Array.from(new Set(selectedGroupRows.value.map((group) => String(group.groupName || "").trim()).filter(Boolean)));
    if (groupNames.length) {
      return groupNames.join("、");
    }
    return formModel.targetOrgs.length ? "自定义" : "";
  };

  const formatDeadlineTime = (value: string) => {
    const deadline = String(value || "").trim();
    if (!deadline) {
      return undefined;
    }
    return deadline.length <= 10 ? `${deadline} 23:59:59` : deadline;
  };

  const normalizeCcTargetNames = (value: any) => {
    const values = Array.isArray(value)
      ? value
      : String(value || "").split(/,|，|;|；|\n/);
    return Array.from(new Set(values
      .map((item: any) => String(item?.ccTargetName ?? item?.orgName ?? item?.institutionName ?? item?.name ?? item?.label ?? item?.value ?? item ?? "").trim())
      .filter(Boolean)));
  };

  const loadCcTargetOptions = async () => {
    try {
      const res = await searchRegulatorCcInfo();
      const payload = unwrapResponseData(res);
      const rows = Array.isArray(payload)
        ? payload
        : payload?.data || payload?.list || payload?.records || payload?.rows || [];
      ccTargetOptions.value = normalizeCcTargetNames(rows).map((name) => ({ label: name, value: name }));
    } catch (error) {
      ccTargetOptions.value = [];
      console.error("获取抄送机构失败:", error);
    }
  };

  const validateNotice = (forPublish: boolean) => {
    if (!String(formModel.title || "").trim()) {
      return "请输入通报标题";
    }
    if (!String(formModel.noticeType || "").trim()) {
      return "请选择通报类型";
    }
    if (!String(formModel.urgencyLevel || "").trim()) {
      return "请选择紧急程度";
    }
    if (formModel.noticeType === "OTHER") {
      if (formLoading.value) return "正在解析填报模板，请稍后再试";
      const fields = customForm.value.fields;
      if (!fields.length || fields.some(f => !f.label.trim())) return "请至少配置一个字段，并填写每个字段的名称";
      if (new Set(fields.map(f => f.label.trim())).size !== fields.length) return "填报项名称不能重复";
    }
    if (formModel.noticeType !== "OTHER" && !String(formModel.feedbackRequired || "").trim()) {
      return "请选择反馈要求";
    }
    if (forPublish && !formModel.targetOrgs.length) {
      return "请至少选择一个下发机构";
    }
    if (!isLongTerm.value) {
      if (forPublish && !formModel.deadlineTime) {
        return "请选择反馈截止时间或勾选长期有效";
      }
      if (formModel.deadlineTime) {
        const deadlineText = String(formModel.deadlineTime);
        const deadline = new Date(`${deadlineText}${deadlineText.length <= 10 ? " 23:59:59" : ""}`.replace(/-/g, "/"));
        if (Number.isNaN(deadline.getTime())) {
          return "反馈截止时间格式不正确";
        }
        if (deadline.getTime() <= Date.now()) {
          return "反馈截止时间必须晚于当前时间";
        }
      }
    }
    return "";
  };

  const loadDetail = async (noticeId: string) => {
    const res = await getRegulatorDetail(noticeId);
    const detail = unwrapResponseData(res);
    if (detail.notice) {
      Object.assign(formModel, detail.notice);
      customForm.value = detail.notice.customFormJson ? JSON.parse(detail.notice.customFormJson) : emptyNoticeForm();
      formModel.ccTargets = normalizeCcTargetNames(formModel.ccTargets);
      formModel.deadlineTime = formModel.deadlineTime ? String(formModel.deadlineTime).slice(0, 10) : "";
      formModel.targetOrgs = (detail.receipts || []).map((item) => ({
        orgCode: item.orgCode,
        orgName: item.orgName,
        orgType: item.orgType,
        csrcRegionName: item.csrcRegionName || "",
      }));
      refreshTargetTable();
      formModel.attachments = detail.noticeAttachments || [];
      selectedRemindNodes.value = formModel.remindNodes ? formModel.remindNodes.split(",").filter(Boolean) : [];
    }
  };

  const restoreCopiedTargetSelection = async () => {
    const scopeDesc = String(formModel.targetScopeDesc || "").trim();
    const groupNames = scopeDesc === "自定义"
      ? []
      : scopeDesc.split(/[、,，;；]/).map((name) => name.trim()).filter(Boolean);

    if (!groupNames.length) {
      targetTab.value = "search";
      orgSearchResults.value = formModel.targetOrgs.map((org) => ({ ...org }));
      return;
    }

    const res = await queryGroupPage({ pageNum: 1, pageSize: 5000 });
    const allGroups = normalizePageResult(res).rows;
    const groupNameSet = new Set(groupNames);
    const matchedGroups = allGroups.filter((group) => groupNameSet.has(String(group.groupName || "").trim()));
    if (!matchedGroups.length) {
      targetTab.value = "search";
      orgSearchResults.value = formModel.targetOrgs.map((org) => ({ ...org }));
      return;
    }

    targetTab.value = "group";
    selectedGroupRows.value = matchedGroups;
    selectedGroupIds.value = matchedGroups.map((group) => group.groupId);
    await Promise.all(matchedGroups.map(async (group) => {
      const detailRes = await getGroupDetail(group.groupId);
      const detail = unwrapResponseData(detailRes);
      selectedGroupOrgCodes.set(group.groupId, new Set((detail.orgs || []).map((org) => org.orgCode).filter(Boolean)));
    }));
  };

  const resetNoticeForm = () => {
    customForm.value = emptyNoticeForm();
    Object.assign(formModel, {
      ...initialFormModel,
      ccTargets: [],
      targetOrgs: [],
      attachments: [],
    });
    refreshTargetTable();
    selectedGroupIds.value = [];
    selectedGroupRows.value = [];
    selectedGroupOrgCodes.clear();
    selectedRemindNodes.value = ["D7", "D3", "D1"];
    orgSearchResults.value = [];
    importOrgResults.value = [];
    orgKeyword.value = "";
    pasteText.value = "";
  };

  const routeQueryText = (key: string) => {
    const value = route.query[key];
    if (Array.isArray(value)) {
      return String(value[0] ?? "");
    }
    return value == null ? "" : String(value);
  };

  /** 从其他模块跳转时，允许通过 query 预填新建通报字段。 */
  const applyRoutePrefill = () => {
    const title = routeQueryText("title");
    if (title) formModel.title = title;
    const noticeType = routeQueryText("noticeType");
    if (noticeType) formModel.noticeType = noticeType;
    const urgencyLevel = routeQueryText("urgencyLevel");
    if (urgencyLevel) formModel.urgencyLevel = urgencyLevel;
    const feedbackRequired = routeQueryText("feedbackRequired");
    if (feedbackRequired) formModel.feedbackRequired = feedbackRequired;
    const longTermFlag = routeQueryText("longTermFlag");
    if (longTermFlag) formModel.longTermFlag = longTermFlag;
    const deadlineTime = routeQueryText("deadlineTime");
    if (deadlineTime) formModel.deadlineTime = deadlineTime;
    const techAuditRequired = routeQueryText("techAuditRequired");
    if (techAuditRequired) formModel.techAuditRequired = techAuditRequired;
    const content = routeQueryText("content");
    if (content) formModel.content = content;
  };

  const closeCurrentAndReturn = async () => {
    const currentTab = getCurrentTab();
    const returnPath = String(route.query.returnPath || "/warning-notice/regulator/List");
    await router.push(returnPath);
    if (currentTab) {
      await close(currentTab);
    }
  };

  const goBack = async () => {
    await closeCurrentAndReturn();
  };

  const loadRouteDetail = async (showLoading = true) => {
    if (showLoading) {
      pageLoading.value = true;
    }
    try {
      resetNoticeForm();
      applyRoutePrefill();
      const noticeId = (route.query.noticeId || route.query.copyId) as string;
      if (noticeId) {
        await loadDetail(noticeId);
        if (route.query.copyId) {
          formModel.noticeId = "";
          formModel.deadlineTime = initialFormModel.deadlineTime;
          formModel.longTermFlag = initialFormModel.longTermFlag;
          await restoreCopiedTargetSelection();
        }
      }
    } finally {
      if (showLoading) {
        pageLoading.value = false;
      }
    }
  };

  onMounted(async () => {
    pageLoading.value = true;
    try {
      await Promise.all([loadGroups(), loadCcTargetOptions(), loadRouteDetail(false)]);
    } finally {
      pageLoading.value = false;
    }
  });

  watch(() => route.fullPath, () => loadRouteDetail());
</script>

<style lang="scss" scoped>
  .warning-form {
    height: 100%;
    overflow: auto;
  }

  .wn-form-head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 14px;
  }

  .wn-breadcrumb {
    margin-bottom: 6px;
    color: #6b7280;
    font-size: 13px;
  }

  .wn-form-head h1 {
    margin: 0;
    color: #1f2937;
    font-size: 24px;
    font-weight: 700;
  }

  .wn-form-head p {
    margin: 8px 0 0;
    color: #5b6b7f;
    line-height: 22px;
  }

  .page-actions {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
  }

  .form-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 380px;
    gap: 16px;
    align-items: start;
  }

  .form-main,
  .form-side {
    display: grid;
    gap: 14px;
  }

  .form-side {
    position: sticky;
    top: 0;
  }

  .form-card {
    border: 1px solid #e5e7eb;
    border-radius: 6px;
    background: #fff;
    padding: 16px;
  }

  .side-card {
    padding: 14px;
  }

  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 14px;
    color: #1f2937;
    font-size: 16px;
    font-weight: 700;
  }

  .title-mark {
    width: 4px;
    height: 16px;
    border-radius: 2px;
    background: #2454d6;
  }

  .form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  .form-item {
    display: grid;
    gap: 8px;
    min-width: 0;
  }

  .form-item.wide {
    grid-column: 1 / -1;
  }

  .form-item label,
  .special-top label {
    color: #374151;
    font-weight: 700;
  }

  .required {
    margin-right: 2px;
    color: #e5484d;
  }

  .field-hint,
  .panel-note,
  .empty-note {
    color: #60758f;
    font-size: 12px;
    line-height: 18px;
  }

  .pill-row {
    display: grid;
    gap: 8px;
  }

  .pill-row.two {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .pill-row.four {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  .option-pill,
  .target-tab,
  .group-item {
    border: 1px solid #d7deea;
    border-radius: 6px;
    background: #fff;
    color: #374151;
    cursor: pointer;
    font-weight: 700;
  }

  .option-pill {
    min-height: 38px;
  }

  .option-pill.active,
  .target-tab.active,
  .group-item.active {
    border-color: #2454d6;
    background: #eef4ff;
    color: #2454d6;
  }

  .deadline-checkbox {
    margin-top: 2px;
  }

  .special-top {
    display: grid;
    gap: 6px;
    margin-bottom: 16px;
  }

  .reminder-grid {
    align-items: start;
  }

  .select-list,
  .group-list,
  .org-result-list {
    display: grid;
    gap: 8px;
  }

  .select-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    min-height: 42px;
    padding: 10px 12px;
    border: 1px solid #d7deea;
    border-radius: 6px;
    background: #fff;
    color: #374151;
    cursor: pointer;
  }

  .select-item.active {
    border-color: #2454d6;
    background: #eef4ff;
  }

  .select-item input {
    margin-right: 6px;
  }

  .tag {
    display: inline-flex;
    align-items: center;
    min-height: 22px;
    padding: 0 8px;
    border-radius: 4px;
    background: #eef4ff;
    color: #2454d6;
    font-size: 12px;
    font-weight: 700;
    white-space: nowrap;
  }

  .reminder-combined {
    grid-column: 1 / -1;
    min-width: 0;
  }

  .reminder-controls {
    display: flex;
    align-items: center;
    flex-wrap: nowrap;
    gap: 8px;
    min-width: 0;
  }

  .reminder-controls .custom-remind-row {
    display: grid;
    grid-template-columns: 100px 72px 82px;
    flex: none;
    gap: 8px;
    width: auto;
    margin-bottom: 0;
  }

  .remind-node-option {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    color: #606266 !important;
    cursor: pointer;
    font-weight: 400 !important;
    white-space: nowrap;
  }

  .remind-node-option input {
    width: 14px;
    height: 14px;
    margin: 0;
    accent-color: #3573f3;
  }

  .tag.orange {
    background: #fff5e6;
    color: #d97706;
  }

  .tag.gray {
    background: #f1f5f9;
    color: #64748b;
  }

  .tag.green {
    background: #eaf8ef;
    color: #20945a;
  }

  .custom-remind-row {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 82px 92px;
    gap: 8px;
    width: 100%;
    min-width: 0;
    margin-bottom: 10px;
  }

  .custom-remind-row > *,
  .custom-remind-row :deep(.el-select),
  .custom-remind-row :deep(.el-input),
  .custom-remind-row :deep(.el-input__wrapper) {
    width: 100% !important;
    min-width: 0;
  }

  .custom-remind-content,
  .notice-content-editor {
    display: block;
    width: 100%;
  }

  .custom-remind-content :deep(textarea) {
    width: 100% !important;
    min-height: 112px !important;
  }

  .notice-content-editor :deep(.el-textarea),
  .notice-content-editor :deep(textarea) {
    width: 100% !important;
  }

  .notice-content-editor :deep(textarea) {
    min-height: 210px !important;
    line-height: 22px;
  }

  .target-tabs {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 6px;
    margin-bottom: 12px;
  }

  .target-tab {
    min-height: 34px;
    font-size: 13px;
  }

  .tab-panel {
    display: grid;
    gap: 10px;
    margin-bottom: 14px;
  }

  .group-list {
    max-height: 210px;
    overflow: auto;
  }

  .group-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    min-height: 40px;
    padding: 8px 10px;
    text-align: left;
  }

  .group-item span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .group-item b {
    color: #2454d6;
    font-size: 12px;
    white-space: nowrap;
  }

  .full-btn {
    width: 100%;
  }

  .search-row {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 68px;
    gap: 8px;
  }

  .org-search-list {
    max-height: 230px;
    overflow: auto;
  }

  .org-search-item {
    align-items: center;
  }

  .org-search-item span:first-child {
    min-width: 0;
    color: #1f2937;
    font-weight: 700;
  }

  .org-search-item small {
    display: block;
    margin-top: 4px;
    color: #64748b;
    font-weight: 400;
  }

  .upload-panel {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    min-height: 118px;
    width: 100%;
    padding: 14px;
    border: 1px dashed #b7c6dd;
    border-radius: 6px;
    background: #f8fbff;
    color: #374151;
    cursor: pointer;
    text-align: center;
  }

  .upload-icon {
    color: #2454d6;
    font-size: 24px;
    line-height: 24px;
  }

  .upload-image {
    width: 42px;
    height: 42px;
  }

  .button-icon {
    width: 14px;
    height: 14px;
    margin-right: 4px;
    flex: none;
  }

  .upload-panel small {
    color: #64748b;
    font-size: 12px;
    line-height: 18px;
  }

  .paste-box {
    display: block;
    width: 100%;
    margin-top: 0;
  }

  .paste-box :deep(textarea) {
    width: 100% !important;
    min-height: 92px !important;
  }

  .import-actions {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  .selected-head {
    display: flex;
    justify-content: space-between;
    margin: 12px 0 8px;
    color: #374151;
    font-weight: 700;
  }

  .selected-head b,
  .primary-text {
    color: #2454d6;
  }

  .target-table {
    max-height: 300px;
    overflow: auto;
  }

  .file-input {
    display: none;
  }

  .preview-card {
    margin-bottom: 24px;
  }

  .preview-grid {
    display: grid;
    gap: 8px;
  }

  .preview-grid div {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    min-height: 36px;
    padding: 8px 10px;
    border-radius: 6px;
    background: #f8fafc;
  }

  .preview-grid span {
    color: #60758f;
  }

  .preview-grid b {
    color: #1f2937;
  }

  .preview-grid .danger {
    color: #e5484d;
  }

  @media (max-width: 1180px) {
    .form-layout {
      grid-template-columns: 1fr;
    }

    .form-side {
      position: static;
    }
  }

  @media (max-width: 760px) {

    .wn-form-head {
      flex-direction: column;
    }

    .page-actions {
      justify-content: flex-start;
    }

    .form-grid,
    .pill-row.four,
    .custom-remind-row {
      grid-template-columns: 1fr;
    }
  }

  /* 页面结构与下发对象区域对齐 notice-management/create-notice */

  .wn-form-head {
    align-items: center;
    min-height: 56px;
    margin-bottom: 10px;
    padding: 0 20px;
    background: #fff;
  }

  .wn-form-head h1 {
    font-size: 20px;
    font-weight: 600;
  }

  .form-layout,
  .form-main,
  .form-side {
    display: contents;
  }

  .form-card {
    margin-bottom: 10px;
    padding: 18px 20px 16px;
    border: 0;
    border-radius: 0;
  }

  .card-title {
    position: relative;
    margin-bottom: 14px;
    padding-left: 10px;
    color: #303133;
    font-size: 15px;
    font-weight: 600;
  }

  .title-mark {
    position: absolute;
    left: 0;
    top: 3px;
    width: 3px;
    height: 14px;
    border-radius: 0;
    background: #3573f3;
  }

  .merged-special {
    margin-top: 12px;
    padding-top: 0;
    border-top: 0;
  }

  .notice-info-card > .form-grid,
  .notice-info-card .reminder-grid {
    column-gap: 38px;
    row-gap: 12px;
  }

  .notice-info-card .form-item {
    display: grid;
    grid-template-columns: 118px minmax(0, 1fr);
    align-items: center;
    gap: 8px;
  }

  .notice-info-card .form-item > label {
    justify-self: end;
    color: #606266;
    font-weight: 400;
    white-space: nowrap;
  }

  .notice-info-card .form-item > .field-hint,
  .notice-info-card .form-item > .custom-remind-content {
    grid-column: 2;
  }

  .notice-info-card .field-hint {
    margin-top: -3px;
  }

  .notice-info-card :deep(.el-input),
  .notice-info-card :deep(.el-select),
  .notice-info-card :deep(.el-date-editor),
  .notice-info-card :deep(.kui-select) {
    width: 100%;
  }

  .deadline-control {
    display: flex;
    align-items: center;
    gap: 10px;
    min-width: 0;
  }

  .deadline-control > :first-child {
    flex: 1;
    min-width: 0;
  }

  .deadline-checkbox {
    flex: none;
    margin-top: 0;
    white-space: nowrap;
  }

  .attachment-card {
    position: relative;
  }

  .attachment-card :deep(.attachment-toolbar) {
    position: absolute;
    top: 16px;
    right: 20px;
    z-index: 1;
  }

  .attachment-card :deep(.attachment-grid),
  .attachment-card :deep(.attachment-empty) {
    margin-top: 4px;
  }

  .reminder-grid .select-list {
    display: flex;
    flex-wrap: wrap;
    gap: 18px;
  }

  .reminder-grid .select-item {
    min-height: 32px;
    padding: 0;
    border: 0;
  }

  .target-section {
    margin-bottom: 0;
  }

  .target-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 14px;
  }

  .target-search-row {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: 8px;
  }

  .target-search-row > span {
    flex: none;
  }

  .target-search-row > :deep(.el-input),
  .target-search-row > :deep(.kui-input) {
    flex: none;
    width: 320px;
  }

  .target-top .card-title {
    margin-bottom: 0;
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
    border-color: #dcdfe6;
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
    background: #fff;
  }

  .selected-head {
    align-items: center;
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
    font: inherit;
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
    font-size: 13px;
  }

  .selected-tag.blue {
    background: #eaf2ff;
    color: #3573f3;
  }

  .selected-tag.green {
    background: #e7f7ef;
    color: #24a260;
  }

  .search-row {
    grid-template-columns: auto minmax(240px, 420px) 68px;
    align-items: center;
    justify-content: start;
    margin-bottom: 14px;
  }

  .org-search-list {
    min-height: 460px;
    max-height: 510px;
    padding: 8px;
    border: 1px solid #ebeef5;
  }

  .import-paste-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  .import-paste-grid .upload-panel,
  .import-paste-grid .paste-box :deep(textarea) {
    min-height: 220px !important;
  }

  .import-actions {
    display: flex;
    gap: 8px;
    margin-top: 12px;
  }

  .import-org-table {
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

    .notice-info-card .form-item {
      grid-template-columns: 100px minmax(0, 1fr);
    }
  }
</style>
