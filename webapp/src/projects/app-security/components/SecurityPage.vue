<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="app-security-page">
      <section class="query-panel">
        <kui-form
          :model="filters"
          :label-width="0"
          :col-num="-1"
          class="query-form"
          @submit.prevent="search"
        >
          <kui-row :gutter="24" class="query-grid">
            <kui-col
              v-for="field in config.filters"
              :key="field.key"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              :xl="4"
            >
              <kui-form-item :prop="field.key">
                <span class="field-label">{{ field.label }}</span>
                <kui-select
                  v-if="field.control === 'select'"
                  v-model="filters[field.key]"
                  class="query-control"
                  :options="
                    (dict[field.options || ''] || []).map((value) => ({ label: value, value }))
                  "
                  placeholder="全部"
                  :filterable="field.key === 'bureau'"
                  clearable
                />
                <kui-input
                  v-else
                  v-model="filters[field.key]"
                  class="query-control"
                  :placeholder="`请输入${field.label}关键词`"
                  clearable
                  @keyup.enter="search"
                />
              </kui-form-item>
            </kui-col>
            <kui-col v-if="kind === 'news'" :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
              <kui-form-item>
                <span class="field-label">发布日期</span>
                <kui-date
                  v-model="dates"
                  type="daterange"
                  value-format="YYYY-MM-DD"
                  class="query-control"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  clearable
                />
              </kui-form-item>
            </kui-col>
            <kui-col :span="24" class="query-actions-col">
              <div class="query-actions">
                <kui-button type="primary" :loading="loading" @click="search">查询</kui-button>
                <kui-button type="default" @click="reset">重置</kui-button>
              </div>
            </kui-col>
          </kui-row>
        </kui-form>
      </section>

      <section class="table-panel" :aria-label="config.title">
        <div class="toolbar">
          <kui-button v-if="kind === 'news' && canWrite" type="primary" @click="openCreate"
            ><img :src="addIcon" class="btn-icon" alt="" />新增发布</kui-button
          >
          <kui-button v-if="canWrite" class="light-action" plain @click="importVisible = true"
            >批量导入</kui-button
          >
          <kui-button class="light-action" plain :loading="exporting" @click="exportRows"
            ><img :src="downloadIcon" class="btn-icon" alt="" />导出</kui-button
          >
          <kui-button class="light-action" plain :loading="downloading" @click="getTemplate"
            ><img :src="downloadIcon" class="btn-icon" alt="" />下载模板</kui-button
          >
          <div v-if="kind !== 'news'" class="dataset-summary">
            <template v-if="summary && !summaryError"
              >数据总量 {{ summary.total }} 条<span class="summary-divider">|</span>最近导入：{{
                summary.lastImportAt || "暂无"
              }}</template
            >
            <el-button v-else-if="summaryError" link type="primary" @click="refresh()"
              >统计加载失败，点击重试</el-button
            >
          </div>
        </div>
        <el-alert
          v-if="permissionError"
          title="维护权限加载失败，当前按只读模式展示"
          type="warning"
          :closable="false"
          class="table-error"
        >
          <el-button link type="primary" @click="reloadPermissions">重新加载权限</el-button>
        </el-alert>
        <el-alert
          v-if="tableError"
          :title="tableError"
          type="error"
          :closable="false"
          show-icon
          class="table-error"
        >
          <el-button link type="primary" @click="loadPage()">重新加载</el-button>
        </el-alert>
        <div class="table-scroll">
          <el-table
            v-loading="loading || detailLoading"
            :data="rows"
            row-key="id"
            class="security-table"
            height="100%"
            empty-text="暂无数据"
          >
            <el-table-column
              type="index"
              label="序号"
              width="70"
              fixed="left"
              :index="(index: number) => (pageNum - 1) * pageSize + index + 1"
            />
            <el-table-column
              v-for="(field, index) in config.columns"
              :key="field.key"
              :label="field.label"
              :prop="field.key"
              :min-width="field.width || 150"
              :fixed="index === 0 ? 'left' : undefined"
              show-overflow-tooltip
            >
              <template #default="{ row }">
                <button
                  v-if="index === 0"
                  type="button"
                  class="text-action record-title"
                  @click="openRecord(row, 'view')"
                  >{{ row[field.key] || "-" }}</button
                >
                <el-tag
                  v-else-if="
                    ['type', 'status', 'certified', 'publicStatus'].includes(field.key) &&
                    row[field.key]
                  "
                  :type="tagType(row[field.key])"
                  effect="light"
                  >{{ row[field.key] }}</el-tag
                >
                <template v-else>{{ displayValue(row, field.key) }}</template>
              </template>
            </el-table-column>
            <el-table-column label="操作" :width="canWrite ? 245 : 115" fixed="right">
              <template #default="{ row }">
                <div class="row-actions">
                  <button type="button" class="text-action" @click="openRecord(row, 'view')"
                    ><img :src="detailsIcon" class="action-icon" alt="" />查看详情</button
                  >
                  <button
                    v-if="canWrite"
                    type="button"
                    class="text-action"
                    @click="openRecord(row, 'edit')"
                    ><img :src="editIcon" class="action-icon" alt="" />编辑</button
                  >
                  <button
                    v-if="canWrite"
                    type="button"
                    class="text-action danger"
                    :disabled="deleting === row.id"
                    @click="remove(row)"
                    ><img :src="deleteIcon" class="action-icon" alt="" />删除</button
                  >
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          class="pagination-bar"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          @size-change="loadPage(1)"
          @current-change="loadPage"
        />
      </section>
      <RecordDialog
        v-model="recordVisible"
        :kind="kind"
        :mode="mode"
        :record="record"
        :dict="dict"
        :can-write="canWrite"
        @saved="(create) => refresh(create ? 1 : pageNum)"
      />
      <ImportDialog
        v-model="importVisible"
        :kind="kind"
        :can-write="canWrite"
        @imported="refresh(1)"
      />
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
  import { computed, ref } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { useSecurityList } from "../composables/useSecurityList";
  import { useAppSecurityPermissions } from "../composables/useAppSecurityPermissions";
  import { pageConfig, displayValue } from "../config";
  import { queryDetail, deleteRecord, exportRecords, downloadTemplate } from "../services/api";
  import { errorText } from "../services/response";
  import type { AppSecurityKind, DialogMode, SecurityRecord } from "../types";
  import RecordDialog from "./RecordDialog.vue";
  import ImportDialog from "./ImportDialog.vue";
  import addIcon from "/@/projects/information-technology-ledger/images/add.svg";
  import deleteIcon from "/@/projects/information-technology-ledger/images/detele.svg";
  import detailsIcon from "/@/projects/information-technology-ledger/images/details.svg";
  import editIcon from "/@/projects/information-technology-ledger/images/edit.svg";
  import downloadIcon from "/@/projects/information-technology-ledger/images/Download.svg";

  const props = defineProps<{ kind: AppSecurityKind }>();
  const { canWrite, permissionError, reloadPermissions } = useAppSecurityPermissions();
  const config = computed(() => pageConfig[props.kind]);
  const {
    filters,
    dates,
    appliedFilters,
    rows,
    total,
    pageNum,
    pageSize,
    loading,
    tableError,
    dict,
    summary,
    summaryError,
    search,
    reset,
    refresh,
    loadPage,
  } = useSecurityList(props.kind);
  const recordVisible = ref(false);
  const importVisible = ref(false);
  const detailLoading = ref(false);
  const exporting = ref(false);
  const downloading = ref(false);
  const deleting = ref("");
  const mode = ref<DialogMode>("view");
  const record = ref<SecurityRecord | null>(null);

  function openCreate() {
    if (!canWrite.value) return;
    mode.value = "create";
    record.value = null;
    recordVisible.value = true;
  }
  async function openRecord(row: SecurityRecord, dialogMode: DialogMode) {
    if (dialogMode !== "view" && !canWrite.value) return;
    if (detailLoading.value) return;
    detailLoading.value = true;
    try {
      record.value = await queryDetail(props.kind, row.id);
      mode.value = dialogMode;
      recordVisible.value = true;
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      detailLoading.value = false;
    }
  }

  async function remove(row: SecurityRecord) {
    if (!canWrite.value) return;
    if (deleting.value) return;
    try {
      await ElMessageBox.confirm(
        `确定删除“${row.title || row.appName || row.id}”吗？`,
        "删除确认",
        {
          type: "warning",
          confirmButtonText: "确定删除",
          cancelButtonText: "取消",
        },
      );
    } catch {
      return;
    }
    deleting.value = row.id;
    try {
      await deleteRecord(props.kind, row.id);
      ElMessage.success("删除成功");
      await refresh(
        rows.value.length === 1 && pageNum.value > 1 ? pageNum.value - 1 : pageNum.value,
      );
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      deleting.value = "";
    }
  }

  async function exportRows() {
    if (exporting.value) return;
    exporting.value = true;
    try {
      await exportRecords(props.kind, appliedFilters.value);
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      exporting.value = false;
    }
  }

  async function getTemplate() {
    if (downloading.value) return;
    downloading.value = true;
    try {
      await downloadTemplate(props.kind);
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      downloading.value = false;
    }
  }

  function tagType(value: string): "success" | "danger" | "warning" | "info" | "" {
    if (value === "资讯") return "";
    if (["有效", "是", "已公示"].includes(value)) return "success";
    if (["漏洞", "撤销", "失效"].includes(value)) return "danger";
    if (["风险", "暂停"].includes(value)) return "warning";
    return "info";
  }
</script>

<style lang="scss" src="../styles.scss" />
