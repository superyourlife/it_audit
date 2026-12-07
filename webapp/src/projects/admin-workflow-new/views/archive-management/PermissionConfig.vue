<template>
  <page-wrapper fixedHeight contentFullHeight>
    <!-- 搜索区域 -->
    <div class="search-form-wrap">
      <kui-form :model="searchForm" inline label-width="80px" label-position="left">
        <kui-form-item label="关联流程" required>
          <kui-select
            v-model="searchForm.solutionKey"
            placeholder="请选择流程"
            :clearable="false"
            style="width: 220px;"
          >
            <kui-option
              v-for="item in processList"
              :key="item.solutionKey || item.solutionId"
              :label="item.solutionName"
              :value="item.solutionKey || item.solutionId"
            />
          </kui-select>
        </kui-form-item>
        <kui-form-item label="权限名称">
          <kui-input
            v-model="searchForm.permName"
            placeholder="请输入权限名称"
            clearable
            style="width: 220px;"
          />
        </kui-form-item>
        <kui-form-item label="状态">
          <kui-select
            v-model="searchForm.enabled"
            placeholder="请选择状态"
            clearable
            style="width: 220px;"
          >
            <kui-option label="已启用" value="ENABLE" />
            <kui-option label="已禁用" value="DISABLE" />
          </kui-select>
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
    <div class="table-content-wrap">
      <div class="table-header">
        <div class="header-right">
          <kui-button type="primary" @click="handleAdd">
            <template #icon><kui-icon><Plus /></kui-icon></template>
            新增权限
          </kui-button>
        </div>
      </div>

      <div class="table-body">
        <kui-table
          :columns="tableColumns"
          :data="tableData"
          :loading="loading"
          border
          stripe
          height="calc(100% - 56px)"
        />
      </div>

      <div class="pagination-wrap">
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
    </div>

    <!-- 编辑弹窗 -->
    <PermissionRuleDialog
      v-model:visible="dialogVisible"
      :edit-data="editData"
      :process-list="processList"
      :readonly-process="!!editData?.id"
      @success="handleSuccess"
    />
  </page-wrapper>
</template>

<script name="PermissionConfig" lang="ts" setup>
  import { ref, reactive, watch, onMounted, getCurrentInstance } from "vue";
  import { Plus, Search, RefreshRight } from "@szkingdom.koca/icons-vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import PermissionRuleDialog from "./components/PermissionRuleDialog.vue";
  import { usePermissionConfig } from "./hooks/usePermissionConfig";

  const { $message, $http } = getCurrentInstance()?.proxy!;
  const apiList = ApiList;

  const {
    searchForm,
    processList,
    loadProcessList,
    handleDelete: doDelete,
    handleToggle: doToggle,
  } = usePermissionConfig();

  const tableData = ref<any[]>([]);
  const loading = ref(false);

  const pagination = reactive({
    pageNum: 1,
    pageSize: 10,
    total: 0,
  });

  const dialogVisible = ref(false);
  const editData = ref<any>(null);

  const tableColumns = [
    {
      prop: "permName",
      label: "权限名称",
      minWidth: 200,
      fixed: "left",
    },
    {
      prop: "solutionKey",
      label: "关联流程",
      width: 200,
      formatter: (row: any) => {
        return processList.value.find((p) => p.solutionKey === row.solutionKey)?.solutionName || row.solutionKey;
      },
    },
    {
      prop: "enabled",
      label: "状态",
      width: 100,
      formatter: (row: any) => {
        return row.enabled === "ENABLE" ? "已启用" : "已禁用";
      },
    },
    {
      prop: "createdBy",
      label: "创建人",
      width: 120,
    },
    {
      prop: "createdAt",
      label: "创建时间",
      width: 180,
    },
    {
      type: "button",
      fixed: "right",
      width: 250,
      align: "center",
      btnFilter: handleBtnFilter,
      btns: [
        { key: "edit", text: "编辑", click: handleEdit },
        { key: "enable", text: "启用", click: (row: any) => handleEnable(row) },
        { key: "disable", text: "禁用", click: (row: any) => handleDisable(row) },
        { key: "delete", text: "删除", click: handleDelete },
      ],
    },
  ];

  function handleBtnFilter(row: any, btn: any) {
    if (btn.key === "enable") return row.enabled !== "ENABLE";
    if (btn.key === "disable") return row.enabled === "ENABLE";
    return true;
  }

  watch(
    () => searchForm.solutionKey,
    (val) => {
      if (val) {
        pagination.pageNum = 1;
        handleQuery();
      }
    },
  );

  async function handleQuery() {
    if (!searchForm.solutionKey) {
      $message.warning("请先选择流程");
      return;
    }
    loading.value = true;
    try {
      const res = await $http.post(apiList.archivePermList, {
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize,
        solutionKey: searchForm.solutionKey,
        permName: searchForm.permName,
        enabled: searchForm.enabled,
      });
      tableData.value = res.data || [];
      pagination.total = res.total || 0;
    } catch (error) {
      console.error("查询权限规则失败:", error);
      $message.error("查询失败");
    } finally {
      loading.value = false;
    }
  }

  function handleReset() {
    searchForm.solutionKey = "";
    searchForm.permName = "";
    searchForm.enabled = "";
    pagination.pageNum = 1;
    handleQuery();
  }

  function handleSizeChange(size: number) {
    pagination.pageSize = size;
    handleQuery();
  }

  function handleCurrentChange(page: number) {
    pagination.pageNum = page;
    handleQuery();
  }

  function handleAdd() {
    editData.value = { solutionKey: searchForm.solutionKey };
    dialogVisible.value = true;
  }

  async function handleEnable(row: any) {
    await doToggle(row, "ENABLE");
    handleQuery();
  }

  async function handleDisable(row: any) {
    await doToggle(row, "DISABLE");
    handleQuery();
  }

  function handleEdit(row: any) {
    editData.value = { ...row };
    dialogVisible.value = true;
  }

  async function handleDelete(row: any) {
    await doDelete(row);
    handleQuery();
  }

  function handleSuccess() {
    handleQuery();
    dialogVisible.value = false;
  }

  onMounted(async () => {
    await loadProcessList();
    if (processList.value.length > 0) {
      const first = processList.value[0];
      searchForm.solutionKey = first.solutionKey || first.solutionId;
      handleQuery();
    }
  });
</script>

<style scoped lang="scss">
  .search-form-wrap {
    padding: 16px;
    background: #fff;
    border-radius: 4px;
    margin-bottom: 16px;
  }

  .table-content-wrap {
    height: calc(100% - 104px);
    background: #fff;
    border-radius: 4px;
    display: flex;
    flex-direction: column;

    .table-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16px;
      border-bottom: 1px solid #e8e8e8;
    }

    .table-body {
      flex: 1;
      padding: 0 16px;
      overflow: hidden;
    }

    .pagination-wrap {
      padding: 12px 16px;
      text-align: right;
      border-top: 1px solid #e8e8e8;
    }
  }
</style>
