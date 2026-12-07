<template>
  <kui-dialog
    v-model="localVisible"
    :title="isEdit ? '编辑权限规则' : '新增权限规则'"
    width="70%"
    @close="handleClose"
    @cancel="handleClose"
  >
    <kui-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="120px"
      item-width="100%"
      style="width: 98%; margin: 0 auto;"
    >
      <kui-form-item label="权限名称" prop="permName">
        <kui-input v-model="formData.permName" placeholder="请输入权限名称" maxlength="64" />
      </kui-form-item>

      <kui-form-item label="关联流程" prop="solutionKey">
        <kui-select
          v-model="formData.solutionKey"
          placeholder="请选择流程"
          :clearable="false"
          :disabled="true"
        >
          <kui-option
            v-for="item in processList"
            :key="item.solutionKey || item.solutionId"
            :label="item.solutionName"
            :value="item.solutionKey || item.solutionId"
          />
        </kui-select>
      </kui-form-item>

      <kui-divider content-position="left">可见范围配置</kui-divider>

      <kui-form-item label="可见范围">
        <UserSelector
          v-model="selectedUsers"
          storage-key="archive_permission_selector"
          :show-latest="true"
          class="w-full"
        />
        <div class="tip-text mt-8">部门、角色、用户为并集关系，满足任一条件即可见</div>
      </kui-form-item>

      <kui-divider content-position="left">数据筛选条件</kui-divider>

      <kui-form-item label="筛选条件">
        <div class="condition-builder">
          <QueryBuilder
            v-if="formFields.length > 0"
            ref="queryBuilderRef"
            :fields="formFields"
            :max-depth="3"
          />
          <div v-else class="empty-tip">请先选择关联流程，加载对应的表单字段</div>
        </div>
      </kui-form-item>
    </kui-form>

    <template #footer>
      <kui-button @click="handleClose">取消</kui-button>
      <kui-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEdit ? "保存修改" : "立即创建" }}
      </kui-button>
    </template>
  </kui-dialog>
</template>

<script name="PermissionRuleDialog" lang="ts" setup>
  import { ref, reactive, computed, watch, getCurrentInstance, nextTick } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
  import QueryBuilder from "/@/projects/admin-workflow-new/components/query-builder";
  import type { UserSelectorValueItem } from "/@/projects/admin-workflow-new/flow-designer/components/user-selector/type";

  const { $http, $message } = getCurrentInstance()?.proxy!;
  const apiList = ApiList;

  const props = defineProps<{
    visible: boolean;
    editData?: any;
    processList: any[];
    readonlyProcess?: boolean;
  }>();

  const emit = defineEmits<{
    (e: "update:visible", value: boolean): void;
    (e: "close"): void;
    (e: "success"): void;
  }>();

  const formRef = ref();
  const submitting = ref(false);
  const queryBuilderRef = ref<any>(null);
  const formFields = ref<any[]>([]);

  const localVisible = computed({
    get() { return props.visible; },
    set(val: boolean) { emit("update:visible", val); },
  });

  const isEdit = computed(() => !!props.editData?.id);

  const formData = reactive({
    id: null as number | null,
    permName: "",
    solutionKey: "",
    conditionJson: null as any,
  });

  const selectedUsers = ref<UserSelectorValueItem[]>([]);

  const rules = {
    permName: [{ required: true, message: "请输入权限名称", trigger: "blur" }],
    solutionId: [{ required: true, message: "请选择流程", trigger: "change" }],
  };

  // 监听流程变化，加载表单字段
  watch(
    () => formData.solutionKey,
    async (solutionKey) => {
      if (!solutionKey) {
        formFields.value = [];
        return;
      }
      try {
        const process = props.processList.find((p: any) => p.solutionKey === solutionKey);
        if (!process) return;
        const res = await $http.post(apiList.archiveConfigFields, { solutionKey: process.solutionKey });
        const processFields = (res.data || []).map((field: any) => ({
          label: field.fieldDesc || field.fieldName,
          value: field.fieldName,
          component: field.componentType || "input",
          dataDictCode: field.dictCode,
        }));
        const systemFields = [
          { label: "发起人", value: "starterName", component: "input" },
          { label: "最后审批人", value: "lastApproverName", component: "input" },
          { label: "开始时间", value: "startTime", component: "date-picker" },
          { label: "结束时间", value: "endTime", component: "date-picker" },
        ];
        formFields.value = [...systemFields, ...processFields];
        nextTick(() => {
          if (formData.conditionJson && queryBuilderRef.value && formFields.value.length > 0) {
            queryBuilderRef.value.setRules(formData.conditionJson);
          }
        });
      } catch (e) {
        console.error("加载表单字段失败:", e);
        formFields.value = [];
      }
    },
  );

  // 加载流程字段（编辑时回填）
  async function loadFieldsAndFill(solutionKey: string, conditionJson: any) {
    try {
      const process = props.processList.find((p: any) => p.solutionKey === solutionKey);
      if (!process) return;
      const res = await $http.post(apiList.archiveConfigFields, { solutionKey: process.solutionKey });
      const processFields = (res.data || []).map((field: any) => ({
        label: field.fieldDesc || field.fieldName,
        value: field.fieldName,
        component: field.componentType || "input",
        dataDictCode: field.dictCode,
      }));
      const systemFields = [
        { label: "发起人", value: "starterName", component: "input" },
        { label: "最后审批人", value: "lastApproverName", component: "input" },
        { label: "开始时间", value: "startTime", component: "date-picker" },
        { label: "结束时间", value: "endTime", component: "date-picker" },
      ];
      formFields.value = [...systemFields, ...processFields];
      if (conditionJson) {
        nextTick(() => {
          if (queryBuilderRef.value && formFields.value.length > 0) {
            queryBuilderRef.value.setRules(conditionJson);
          }
        });
      }
    } catch (e) {
      console.error("加载表单字段失败:", e);
      formFields.value = [];
    }
  }

  // 监听编辑数据
  watch(
    () => props.editData,
    (data) => {
      if (!data) {
        resetForm();
        return;
      }
      formData.id = data.id;
      formData.permName = data.permName;
      formData.solutionKey = data.solutionKey;
      formData.conditionJson = data.conditionJson
        ? typeof data.conditionJson === "string"
          ? JSON.parse(data.conditionJson)
          : data.conditionJson
        : null;

      // 回填可见范围
      const selected: UserSelectorValueItem[] = [];
      const parseJsonList = (jsonData: any, groupType: string) => {
        try {
          const list = typeof jsonData === "string" ? JSON.parse(jsonData) : jsonData;
          if (Array.isArray(list)) {
            list.forEach((item: any) => selected.push({ id: item.id, name: item.name || "", groupType }));
          }
        } catch (e) {
          console.error(`解析 ${groupType} 失败:`, e);
        }
      };
      if (data.orgJson) parseJsonList(data.orgJson, "o");
      if (data.roleJson) parseJsonList(data.roleJson, "r");
      if (data.userJson) parseJsonList(data.userJson, "u");
      selectedUsers.value = selected;

      if (data.solutionKey) {
        loadFieldsAndFill(data.solutionKey, formData.conditionJson);
      }
    },
    { immediate: true },
  );

  function resetForm() {
    formData.id = null;
    formData.permName = "";
    formData.solutionKey = "";
    formData.conditionJson = null;
    selectedUsers.value = [];
    formFields.value = [];
    try {
      formRef.value?.resetFields();
      queryBuilderRef.value?.reset();
    } catch (e) {
      console.warn("表单重置失败:", e);
    }
  }

  function handleClose() {
    resetForm();
    localVisible.value = false;
    emit("close");
  }

  async function handleSubmit() {
    try {
      await formRef.value?.validate();
    } catch {
      return;
    }

    let conditionJson = null;
    if (queryBuilderRef.value) {
      conditionJson = queryBuilderRef.value.getRules();
    }

    const orgJson = selectedUsers.value
      .filter((item: UserSelectorValueItem) => item.groupType === "organization" || item.groupType === "o")
      .map((item: UserSelectorValueItem) => ({ id: item.id, name: item.name || "" }));
    const roleJson = selectedUsers.value
      .filter((item: UserSelectorValueItem) => item.groupType === "role" || item.groupType === "r")
      .map((item: UserSelectorValueItem) => ({ id: item.id, name: item.name || "" }));
    const userJson = selectedUsers.value
      .filter((item: UserSelectorValueItem) => item.groupType === "user" || item.groupType === "u")
      .map((item: UserSelectorValueItem) => ({ id: item.id, name: item.name || "" }));

    const process = props.processList.find((p: any) => p.solutionKey === formData.solutionKey);
    if (!process) {
      $message.error("未找到对应的流程信息");
      return;
    }

    submitting.value = true;
    try {
      const submitData = {
        id: formData.id,
        permName: formData.permName,
        solutionKey: formData.solutionKey,
        orgJson,
        roleJson,
        userJson,
        conditionJson,
      };
      const url = isEdit.value ? apiList.archivePermUpdate : apiList.archivePermAdd;
      await $http.post(url, submitData);
      $message.success(isEdit.value ? "编辑成功" : "新增成功");
      emit("success");
      handleClose();
    } catch (error) {
      console.error("提交失败", error);
    } finally {
      submitting.value = false;
    }
  }
</script>

<style scoped lang="scss">
  .mt-8 {
    margin-top: 8px;
  }

  .w-full {
    width: 100%;
  }

  .tip-text {
    color: #909399;
    font-size: 12px;
  }

  .condition-builder {
    width: 100%;
    min-height: 200px;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    padding: 12px;
  }

  .empty-tip {
    color: #909399;
    text-align: center;
    padding: 40px 0;
  }
</style>
