<template>
  <kui-dialog v-model="visible" :title="groupModel.groupId ? '编辑机构分组' : '新建机构分组'" width="1080px" :loading="saving" :ok-callback="confirmCallback">
    <div class="group-dialog-layout">
      <div class="group-dialog-main">
        <div class="form-grid">
          <div class="form-item">
            <label>分组名称<span class="required">*</span></label>
            <kui-input v-model="groupModel.groupName" placeholder="如：Q1数据质量问题机构" />
          </div>
          <div class="form-item">
            <label>分组标签<span class="required">*</span></label>
            <kui-select v-model="groupModel.groupTag" :options="groupTagOptions" placeholder="专项、系统、自定义" />
          </div>
          <div class="form-item wide">
            <label>分组说明</label>
            <kui-input v-model="groupModel.groupDesc" placeholder="简要描述此分组的用途" />
          </div>
        </div>

        <div class="tabs">
          <button v-for="tab in addTabs" :key="tab.value" type="button" :class="['tab', { active: addTab === tab.value }]" @click="addTab = tab.value">
            {{ tab.label }}
          </button>
        </div>

        <div v-show="addTab === 'search'" class="tab-panel">
          <div class="panel-note">输入机构名称或机构代码后，从搜索结果中逐个加入分组。</div>
          <div class="search-row">
            <kui-input v-model="orgKeyword" placeholder="机构名称/机构编码，如：证券" @keyup.enter="emit('search')" />
            <kui-button :loading="orgSearching" @click="emit('search')">搜索</kui-button>
          </div>
          <div class="select-list" v-loading="orgSearching" element-loading-text="搜索中...">
            <div v-for="org in orgSearchResults" :key="org.orgCode" :class="['select-item', { active: isOrgAdded(org.orgCode) }]">
              <span>{{ org.orgName }}<small>{{ org.orgType || "机构" }} · 统一编码 {{ org.orgCode }}</small></span>
              <kui-button v-if="!isOrgAdded(org.orgCode)" type="text" @click="emit('append-org', org)">加入</kui-button>
              <span v-else class="tag green">已加入</span>
            </div>
            <div v-if="!orgSearchResults.length" class="empty-box">请输入关键词搜索机构</div>
          </div>
        </div>

        <div v-show="addTab === 'excel'" class="tab-panel">
          <div class="panel-note">上传标准 Excel 名单，系统解析后校验机构合法性并加入预览列表。</div>
          <button type="button" class="upload-panel" @click="fileInputRef?.click()">
            <span class="upload-icon">▣</span>
            <span>{{ importFileName || "点击或拖拽上传 Excel 文件" }}</span>
            <small>需包含“机构名称”或“机构编码”列，支持 .xlsx / .xls / .csv / .txt</small>
          </button>
          <input ref="fileInputRef" class="file-input" type="file" accept=".xlsx,.xls,.csv,.txt" @change="handleFileChange" />
          <div class="btn-row">
            <kui-button @click="emit('download-template')">下载导入模板</kui-button>
            <kui-button @click="emit('parse-file')">解析文件</kui-button>
          </div>
        </div>

        <div v-show="addTab === 'paste'" class="tab-panel">
          <div class="panel-note">直接粘贴机构名称，支持换行、逗号、分号分隔，解析后自动匹配机构档案。</div>
          <kui-input v-model="pasteText" class="paste-box" type="textarea" :rows="8" placeholder="示例：&#10;中信证券股份有限公司&#10;华泰证券股份有限公司&#10;易方达基金管理有限公司" />
          <div class="btn-row">
            <kui-button @click="pasteText = ''">清空</kui-button>
            <kui-button type="primary" @click="emit('parse-paste')">解析名单</kui-button>
          </div>
        </div>
      </div>

      <aside class="group-preview">
        <div class="preview-head">
          <div class="card-title"><span class="title-mark"></span>已添加机构预览</div>
          <span class="tag">{{ groupModel.orgs.length }} 家</span>
        </div>
        <div class="select-list preview-list">
          <div v-for="org in groupModel.orgs" :key="org.orgCode" class="select-item">
            <span>{{ org.orgName }}<small>{{ org.orgType || "机构" }} · {{ org.orgCode }}</small></span>
            <kui-button type="text" class="danger-action" @click="emit('remove-org', org)">移除</kui-button>
          </div>
        </div>
        <div v-if="!groupModel.orgs.length" class="empty-box">从左侧继续添加机构...</div>
      </aside>
    </div>
  </kui-dialog>
</template>

<script lang="ts" setup>
  import { ref, watch } from "vue";

  defineProps<{
    groupModel: Record<string, any>;
    groupTagOptions: any[];
    orgSearching: boolean;
    orgSearchResults: any[];
    importFileName: string;
    saving: boolean;
    isOrgAdded: (orgCode: string) => boolean;
    confirmCallback: () => Promise<void>;
  }>();

  const emit = defineEmits(["search", "append-org", "remove-org", "file-change", "download-template", "parse-file", "parse-paste"]);
  const visible = defineModel<boolean>("visible", { required: true });
  const addTab = defineModel<string>("addTab", { required: true });
  const orgKeyword = defineModel<string>("orgKeyword", { required: true });
  const pasteText = defineModel<string>("pasteText", { required: true });
  const fileInputRef = ref<HTMLInputElement>();
  const addTabs = [
    { label: "手动搜索", value: "search" },
    { label: "导入 Excel", value: "excel" },
    { label: "粘贴名单", value: "paste" },
  ];

  const handleFileChange = () => emit("file-change", fileInputRef.value?.files?.[0]);
  watch(() => visible.value, (value) => {
    if (value && fileInputRef.value) {
      fileInputRef.value.value = "";
    }
  });
</script>

<style lang="scss" scoped>
  .group-dialog-layout { display: grid; grid-template-columns: minmax(0, 1fr) 420px; gap: 16px; }
  .group-dialog-main, .group-preview { padding: 14px; border: 1px solid #e5e7eb; border-radius: 6px; background: #fff; }
  .form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; }
  .form-item { display: grid; gap: 8px; min-width: 0; }
  .form-item.wide { grid-column: 1 / -1; }
  .form-item label { color: #374151; font-weight: 700; }
  .required, .danger-action { color: #e5484d !important; }
  .required { margin-left: 2px; }
  .tabs { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; margin: 16px 0 12px; }
  .tab { min-height: 34px; border: 1px solid #d7deea; border-radius: 6px; background: #fff; color: #374151; cursor: pointer; font-weight: 700; }
  .tab.active { border-color: #2454d6; background: #eef4ff; color: #2454d6; }
  .tab-panel, .select-list { display: grid; gap: 10px; }
  .panel-note { color: #5b6b7f; line-height: 22px; }
  .search-row { display: grid; grid-template-columns: minmax(0, 1fr) 72px; gap: 8px; }
  .select-item { display: flex; align-items: center; justify-content: space-between; gap: 8px; min-height: 42px; padding: 10px 12px; border: 1px solid #d7deea; border-radius: 6px; color: #374151; }
  .select-item.active { border-color: #2454d6; background: #eef4ff; }
  .select-item span:first-child { min-width: 0; font-weight: 700; }
  .select-item small { display: block; margin-top: 4px; color: #64748b; font-weight: 400; }
  .tag { display: inline-flex; align-items: center; min-height: 22px; padding: 0 8px; border-radius: 4px; background: #eef4ff; color: #2454d6; font-size: 12px; font-weight: 700; white-space: nowrap; }
  .tag.green { background: #eaf8ef; color: #20945a; }
  .upload-panel, .empty-box { display: flex; align-items: center; justify-content: center; border-radius: 6px; color: #64748b; text-align: center; }
  .upload-panel { flex-direction: column; gap: 6px; min-height: 142px; width: 100%; padding: 14px; border: 1px dashed #b7c6dd; background: #f8fbff; cursor: pointer; }
  .upload-icon { color: #2454d6; font-size: 28px; line-height: 28px; }
  .upload-panel small { font-size: 12px; line-height: 18px; }
  .file-input { display: none; }
  .paste-box { display: block; width: 100%; }
  .paste-box :deep(textarea) { width: 100% !important; min-height: 178px !important; }
  .btn-row { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 8px; }
  .preview-head { display: flex; justify-content: space-between; gap: 8px; align-items: center; margin-bottom: 12px; }
  .card-title { display: flex; align-items: center; gap: 8px; color: #1f2937; font-size: 16px; font-weight: 700; }
  .title-mark { width: 4px; height: 16px; border-radius: 2px; background: #2454d6; }
  .preview-list { max-height: 330px; overflow: auto; }
  .empty-box { min-height: 46px; margin-top: 10px; border: 1px dashed #d7deea; background: #f8fafc; }
</style>
