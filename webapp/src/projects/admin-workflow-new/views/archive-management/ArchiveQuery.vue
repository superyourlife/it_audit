<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <kui-layout is-block class="archive-query">
      <!-- 搜索区域 -->
      <div class="search-area">
        <kui-form :model="searchForm" inline label-width="100px" label-position="left">
          <kui-form-item label="选择流程" required>
            <kui-select
              v-model="searchForm.solutionKey"
              placeholder="请选择流程"
              clearable
              @change="handleProcessChange"
              style="width: 220px;"
            >
              <kui-option
                v-for="item in processList"
                :key="item.solutionKey"
                :label="item.solutionName"
                :value="item.solutionKey"
              />
            </kui-select>
          </kui-form-item>
          <kui-form-item label="权限规则" required>
            <kui-select
              v-model="searchForm.permissionRuleId"
              placeholder="请选择权限规则"
              @change="handlePermissionRuleChange"
              style="width: 220px;"
            >
              <kui-option
                v-for="item in permissionRules"
                :key="item.id"
                :label="item.permName"
                :value="item.id"
              />
            </kui-select>
          </kui-form-item>
          <kui-form-item label="发起人">
            <kui-input
              v-model="searchForm.starterName"
              placeholder="请输入发起人"
              clearable
              style="width: 220px;"
            />
          </kui-form-item>
          <kui-form-item>
            <kui-button type="primary" @click="handleQuery" class="ml-8px">
              <template #icon><kui-icon><Search /></kui-icon></template>
              查询
            </kui-button>
            <kui-button @click="handleReset" class="ml-8px">
              <template #icon><kui-icon><RefreshRight /></kui-icon></template>
              重置
            </kui-button>
          </kui-form-item>
        </kui-form>
      </div>

      <!-- 列表区域 -->
      <div class="list-area">
        <kui-layout is-block style="height: 100%; border-radius: 4px; box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.03);">

          <div class="table-wrapper">
            <kui-table
              :columns="tableColumns"
              :data="tableData"
              :loading="loading"
              border
              stripe
              height="100%"
            >
              <template #processInstanceName="{ row }">
                <span class="title-content">{{ row.processInstanceName }}</span>
              </template>

              <!-- 动态显示字段插槽 -->
              <template v-for="field in formFields" :key="field.id" #[field.fieldName]="{ row }">
                <template v-if="field.componentName === 'KuiWfUpload'">
                  <template v-for="file in parseFileList(row.displayFields?.[field.id || field.fieldName])" :key="file.code">
                    <a
                      href="javascript:;"
                      class="file-link"
                      @click="downloadFile(file)"
                    >
                      {{ file.name }}
                    </a>
                  </template>
                </template>
                <template v-else>
                  <span>{{ getFieldDisplayValue(field, row) }}</span>
                </template>
              </template>
            </kui-table>
          </div>

          <template #footer>
            <div class="pagination-wrapper">
              <kui-pagination
                v-model:current-page="pagination.pageNum"
                v-model:page-size="pagination.pageSize"
                :total="pagination.total"
                :page-sizes="[10, 20, 50, 100]"
                layout="prev, pager, next, sizes, total"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </template>
        </kui-layout>
      </div>
    </kui-layout>
  </page-wrapper>
</template>

<script name="ArchiveQuery" lang="ts" setup>
  import { ref, reactive, computed, onMounted, getCurrentInstance } from "vue";
  import { Search, RefreshRight } from "@szkingdom.koca/icons-vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { useArchiveQuery } from "./hooks/useArchiveQuery";
  import { useDictStoreWithOut } from "/@/projects/workflow-card/store/modules/Dict";

  const { $message, $http } = getCurrentInstance()?.proxy!;
  const apiList = ApiList;
  const dictStore = useDictStoreWithOut();

  // 使用 archive query hook
  const {
    processList,
    permissionRules,
    formFields,
    loadProcessList,
    onProcessChange,
  } = useArchiveQuery();

  // 搜索表单
  const searchForm = reactive({
    solutionKey: "",
    permissionRuleId: null as number | null,
    starterName: "",
  });

  // 表格数据
  const tableData = ref<any[]>([]);
  const loading = ref(false);

  // 分页配置
  const pagination = reactive({
    pageNum: 1,
    pageSize: 10,
    total: 0,
  });

  // 是否可以查询
  const canQuery = computed(() => {
    return searchForm.solutionKey && searchForm.permissionRuleId;
  });

  // 表格列配置
  const tableColumns = computed(() => {
    const baseColumns: any[] = [
      {
        prop: "processInstanceName",
        label: "流程标题",
        minWidth: 200,
        fixed: "left",
        slot: "processInstanceName",
      },
      {
        prop: "starterName",
        label: "发起人",
        width: 120,
      },
      {
        prop: "lastApproverName",
        label: "最后审批人",
        width: 120,
      },
      {
        prop: "startTime",
        label: "开始时间",
        width: 160,
      },
      {
        prop: "endTime",
        label: "结束时间",
        width: 160,
      },
    ];

    // 动态添加表单字段列
    formFields.value.forEach((field: any) => {
      baseColumns.push({
        prop: field.fieldName,
        label: field.fieldDesc,
        width: 150,
        slot: field.fieldName,
      });
    });

    return baseColumns;
  });

  // 流程选择变化
  async function handleProcessChange(solutionKey: string) {
    searchForm.permissionRuleId = null;
    await onProcessChange(solutionKey);
    // 默认选中第一个权限规则
    searchForm.permissionRuleId = permissionRules.value.length > 0 ? permissionRules.value[0].id : null;
    // 重置分页
    pagination.pageNum = 1;
    // 自动查询
    if (canQuery.value) {
      handleQuery();
    }
  }

  // 权限规则选择变化
  function handlePermissionRuleChange(_ruleId: number) {
    pagination.pageNum = 1;
    if (_ruleId) {
      handleQuery();
    }
  }

  // 查询
  async function handleQuery() {
    if (!searchForm.solutionKey) {
      $message.warning("请先选择流程");
      return;
    }
    if (!searchForm.permissionRuleId) {
      $message.warning("请先选择权限规则");
      return;
    }

    loading.value = true;
    try {
      const params = {
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize,
        solutionKey: searchForm.solutionKey,
        permissionRuleId: searchForm.permissionRuleId,
        starterName: searchForm.starterName,
      };

      const res = await $http.post(apiList.archiveList, params);

      tableData.value = (res.data || []).map((item: any) => {
        try {
          const processInstanceName = item.displayFields?.searchKey;
          return {
            ...item,
            processInstanceName: processInstanceName || "未命名流程",
          };
        } catch (e) {
          return {
            ...item,
            processInstanceName: "未命名流程",
          };
        }
      });

      pagination.total = res.total || 0;
    } catch (error) {
      console.error("查询归档数据失败:", error);
      $message.error("查询失败");
    } finally {
      loading.value = false;
    }
  }

  // 重置
  function handleReset() {
    searchForm.solutionKey = "";
    searchForm.permissionRuleId = null;
    searchForm.starterName = "";
    tableData.value = [];
    pagination.total = 0;
    pagination.pageNum = 1;
  }

  // 分页大小变化
  function handleSizeChange(size: number) {
    pagination.pageSize = size;
    handleQuery();
  }

  // 页码变化
  function handleCurrentChange(page: number) {
    pagination.pageNum = page;
    handleQuery();
  }

  // 根据字典编码和值获取显示标签
  function getDictLabel(dataDictCode: string, value: any): string {
    if (!dataDictCode || value === undefined || value === null || value === "") {
      return String(value);
    }
    const label = dictStore.translate(dataDictCode, String(value));
    return label || String(value);
  }

  // 处理文件数据，返回文件列表
  function parseFileList(value: any): Array<{ code: string; name: string }> {
    if (!value) {
      return [];
    }
    try {
      let fileList: any[] = [];
      if (typeof value === "string" && value.startsWith("[")) {
        fileList = JSON.parse(value);
      } else if (Array.isArray(value)) {
        fileList = value;
      } else if (typeof value === "string") {
        try {
          const fileObj = JSON.parse(value);
          fileList = [fileObj];
        } catch {
          fileList = [{ code: value, name: value }];
        }
      } else if (typeof value === "object") {
        fileList = [value];
      }
      return Array.isArray(fileList)
        ? fileList
            .filter((file: any) => file.code)
            .map((file: any) => ({
              code: file.code,
              name: file.name || file.code,
            }))
        : [];
    } catch (e) {
      return [];
    }
  }

  // 文件下载
  async function downloadFile(file: { code: string; name: string }) {
    const url = `${apiList.fileDownload}/${file.code}`;
    await $http.get(url, {}, { downloadFile: true });
  }

  // 获取字段显示值（非文件组件使用）
  function getFieldDisplayValue(field: any, row: any): string {
    const rawValue = row.displayFields?.[field.id || field.fieldName];
    if (rawValue === undefined || rawValue === null) {
      return "";
    }
    // 如果有字典，使用字典渲染
    if (field.dataDictCode) {
      return getDictLabel(field.dataDictCode, rawValue);
    }
    // 如果有选项（如单选框、复选框），使用选项查找标签
    if (Array.isArray(field.options) && field.options.length > 0) {
      if (Array.isArray(rawValue)) {
        return rawValue
          .map((val: any) => {
            if (val === undefined || val === null) return "";
            const option = field.options.find((opt: any) => opt.value === val);
            return option ? option.label : String(val);
          })
          .filter(Boolean)
          .join(", ");
      }
      const option = field.options.find((opt: any) => opt.value === rawValue);
      return option ? option.label : String(rawValue);
    }
    return String(rawValue);
  }

  onMounted(async () => {
    const list = await loadProcessList();
    if (list.length > 0) {
      const firstProcess = list[0];
      searchForm.solutionKey = firstProcess.solutionKey;
      await handleProcessChange(firstProcess.solutionKey);
    }
  });
</script>

<style scoped lang="scss">
  .archive-query {
    height: 100%;
    display: flex;
    flex-direction: column;

    .search-area {
      padding: 12px 16px;
      background: #fff;
      border-radius: 4px;
      margin-bottom: 16px;
      box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.03);
    }

    .list-area {
      flex: 1;
      overflow: hidden;
      display: flex;
      flex-direction: column;

      :deep(.kui-layout) {
        height: 100%;
        display: flex;
        flex-direction: column;

        .kui-layout-content {
          flex: 1;
          overflow: hidden;
          display: flex;
          flex-direction: column;
        }
      }

      .table-wrapper {
        flex: 1;
        overflow: auto;
        padding: 0 16px;
      }

      .pagination-wrapper {
        padding: 12px 16px;
        text-align: right;
        border-top: 1px solid #e8e8e8;
      }
    }

    .title-content {
      color: var(--kui-color-primary);
    }

    .file-link {
      color: var(--kui-color-primary);
      cursor: pointer;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }
</style>
