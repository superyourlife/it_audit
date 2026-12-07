<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="app-security-page">
      <el-alert v-if="permissionError" title="权限加载失败" type="error" :closable="false">
        <el-button link type="primary" @click="reloadPermissions">重新加载权限</el-button>
      </el-alert>
      <el-empty
        v-else-if="!permissionLoading && !canManageDepartments"
        description="仅系统管理员可维护用户部门关联"
      />
      <template v-if="canManageDepartments">
        <section class="query-panel">
          <el-form inline @submit.prevent="search">
            <el-form-item label="用户">
              <el-input
                v-model="filters.keyword"
                placeholder="用户编号、账号或姓名"
                clearable
                @keyup.enter="search"
              />
            </el-form-item>
            <el-form-item label="部门">
              <el-select
                v-model="filters.departmentCode"
                placeholder="全部"
                clearable
                style="width: 180px"
              >
                <el-option
                  v-for="item in departments"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
                <el-option label="未关联" value="UNASSIGNED" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <kui-button type="primary" :loading="loading" @click="search">查询</kui-button>
              <kui-button @click="reset">重置</kui-button>
            </el-form-item>
          </el-form>
        </section>
        <section class="table-panel" aria-label="用户部门关联">
          <el-alert
            v-if="failure"
            :title="failure"
            type="error"
            :closable="false"
            class="table-error"
          >
            <el-button link type="primary" @click="loadPage()">重新加载</el-button>
          </el-alert>
          <div class="table-scroll">
            <el-table v-loading="loading" :data="rows" row-key="userNo" height="100%">
              <el-table-column prop="userNo" label="用户编号" min-width="130" />
              <el-table-column prop="userCode" label="账号" min-width="150" />
              <el-table-column prop="userName" label="姓名" min-width="130" />
              <el-table-column label="部门" min-width="120">
                <template #default="{ row }">{{ departmentName(row.departmentCode) }}</template>
              </el-table-column>
              <el-table-column prop="updatedBy" label="维护人" min-width="130" />
              <el-table-column prop="updatedAt" label="维护时间" min-width="180" />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" @click="edit(row)">{{
                    row.departmentCode ? "修改部门" : "设置部门"
                  }}</el-button>
                  <el-button
                    v-if="row.departmentCode"
                    link
                    type="danger"
                    :disabled="removing === row.userNo"
                    @click="remove(row)"
                    >取消关联</el-button
                  >
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            class="pagination-bar"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            @current-change="loadPage"
            @size-change="loadPage(1)"
          />
        </section>
      </template>
      <el-dialog
        v-model="dialogVisible"
        title="设置用户部门"
        width="480px"
        class="app-security-dialog"
        :close-on-click-modal="false"
        :show-close="!saving"
        :close-on-press-escape="!saving"
      >
        <el-form label-width="80px" :disabled="saving">
          <el-form-item label="用户">{{
            selected?.userName || selected?.userCode || selected?.userNo
          }}</el-form-item>
          <el-form-item label="部门" required>
            <el-select v-model="department" placeholder="请选择部门" class="field-control">
              <el-option
                v-for="item in departments"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <el-alert v-if="saveFailure" :title="saveFailure" type="error" :closable="false" />
        <template #footer>
          <kui-button :disabled="saving" @click="dialogVisible = false">取消</kui-button>
          <kui-button v-if="canManageDepartments" type="primary" :loading="saving" @click="save"
            >保存</kui-button
          >
        </template>
      </el-dialog>
    </div>
  </page-wrapper>
</template>

<script setup lang="ts">
  import { reactive, ref, watch } from "vue";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { useAppSecurityPermissions } from "../../composables/useAppSecurityPermissions";
  import { queryDepartments, saveDepartment, removeDepartment } from "../../services/api";
  import { errorText } from "../../services/response";
  import type { UserDepartment } from "../../types";

  defineOptions({ name: "AppSecurityDepartments" });
  const { canManageDepartments, permissionLoading, permissionError, reloadPermissions } =
    useAppSecurityPermissions();
  const departments = [
    { label: "安全部", value: "SECURITY" },
    { label: "科标部", value: "STANDARD" },
  ];
  const filters = reactive({ keyword: "", departmentCode: "" });
  let applied = { ...filters };
  const rows = ref<UserDepartment[]>([]);
  const total = ref(0);
  const pageNum = ref(1);
  const pageSize = ref(10);
  const loading = ref(false);
  const failure = ref("");
  const selected = ref<UserDepartment>();
  const department = ref("");
  const dialogVisible = ref(false);
  const saving = ref(false);
  const removing = ref("");
  const saveFailure = ref("");
  let sequence = 0;

  function departmentName(code?: string) {
    return departments.find((item) => item.value === code)?.label || "未关联";
  }
  async function loadPage(page = pageNum.value) {
    if (!canManageDepartments.value) return;
    const current = ++sequence;
    loading.value = true;
    failure.value = "";
    try {
      const result = await queryDepartments({
        ...applied,
        pageNum: page,
        pageSize: pageSize.value,
        pageCount: true,
      });
      if (current !== sequence || !canManageDepartments.value) return;
      rows.value = result.rows;
      total.value = result.total;
      pageNum.value = page;
    } catch (error) {
      if (current === sequence) failure.value = errorText(error);
    } finally {
      if (current === sequence) loading.value = false;
    }
  }
  function search() {
    applied = { ...filters };
    return loadPage(1);
  }
  function reset() {
    filters.keyword = "";
    filters.departmentCode = "";
    return search();
  }
  function edit(row: UserDepartment) {
    if (!canManageDepartments.value) return;
    selected.value = row;
    department.value = row.departmentCode || "";
    saveFailure.value = "";
    dialogVisible.value = true;
  }
  async function save() {
    if (!canManageDepartments.value || !selected.value || saving.value) return;
    if (!department.value) {
      ElMessage.warning("请选择部门");
      return;
    }
    saving.value = true;
    saveFailure.value = "";
    try {
      await saveDepartment(selected.value.userNo, department.value);
      dialogVisible.value = false;
      ElMessage.success("部门关联已保存");
      await loadPage();
    } catch (error) {
      saveFailure.value = errorText(error);
    } finally {
      saving.value = false;
    }
  }
  async function remove(row: UserDepartment) {
    if (!canManageDepartments.value || removing.value) return;
    try {
      await ElMessageBox.confirm(
        `确定取消“${row.userName || row.userNo}”的部门关联吗？`,
        "取消关联",
        { type: "warning", confirmButtonText: "确定取消关联", cancelButtonText: "返回" },
      );
    } catch {
      return;
    }
    removing.value = row.userNo;
    try {
      await removeDepartment(row.userNo);
      ElMessage.success("已取消关联");
      await loadPage();
    } catch (error) {
      ElMessage.error(errorText(error));
    } finally {
      removing.value = "";
    }
  }
  watch(canManageDepartments, (allowed) => {
    if (allowed) void loadPage();
    else {
      ++sequence;
      rows.value = [];
      total.value = 0;
      dialogVisible.value = false;
    }
  });
</script>

<style lang="scss" src="../../styles.scss" />
