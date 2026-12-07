<template>
  <input-button
    icon="kui-icon-plus"
    class="mt-8px"
    :mold-props="{
      modelValue: model?.length ? '已设置' : '',
      showTooltip: true,
      variant: 'fill',
    }"
    @btnClick="openDialog"
  />
  <kui-dialog
    v-model="dialogVisible"
    title="推送内容设置"
    width="950px"
    :ok-callback="dialogClosed"
  >
    <div style="display: flex; justify-content: end; margin-bottom: 8px">
      <kui-button icon="kui-icon-plus" @click="addRow">添加设置</kui-button>
    </div>
    <kui-table width="100%" :data="model" border>
      <kui-table-column type="index" fixed />
      <kui-table-column label="消息类型" prop="operationType" width="110px">
        <template #default="{ $index }">
          <kui-select
            :options="notifyBizTypeList"
            v-model="model[$index].operationType"
            labelKey="desc"
            valueKey="code"
          ></kui-select>
        </template>
      </kui-table-column>
      <kui-table-column label="消息设置" prop="detail">
        <template #default="{ $index }">
          <kui-form :inline="false">
            <kui-form-item label="消息内容" required>
              <kui-radio-group
                v-model="model[$index].templateType"
                :options="notifySettingTypeOptions"
                border
              />
            </kui-form-item>
            <kui-form-item label="消息模板" required>
              <kui-select
                v-if="model[$index].templateType === 'custom'"
                v-model="model[$index].code"
                :options="notifyTemplates"
                width="400px"
                fitInputWidth
              />
              <input-button
                v-else
                icon="kui-icon-plus"
                class="mt-8px"
                :mold-props="{
                  modelValue:
                    model[$index].privateCode || model[$index].notifyContentList ? '已设置' : '',
                  showTooltip: true,
                  width: '400px',
                }"
                @btnClick="() => openTabsDialog($index)"
              />
            </kui-form-item>
          </kui-form>
        </template>
      </kui-table-column>
      <kui-table-column label="通知对象" prop="operationType" width="160px">
        <template #default="{ $index }">
          <UserSelector v-model="model[$index].receiveGroups" />
        </template>
      </kui-table-column>
      <kui-table-column label="是否推送" prop="valid" width="90px">
        <template #default="{ $index }">
          <kui-switch v-model="model[$index].valid" :active-value="1" :inactive-value="0" />
        </template>
      </kui-table-column>
      <kui-table-column label="操作" width="90px">
        <template #default="{ $index }">
          <kui-button is-text @click="() => deleteRow($index)">删除</kui-button>
        </template>
      </kui-table-column>
    </kui-table>
  </kui-dialog>
  <kui-dialog
    v-model="tabsDialogVisible"
    title="消息模板内容配置"
    width="700px"
    :ok-callback="okTabsDialog"
  >
    <notifyTemplateTabs v-model="notifyContentList" :data="data" />
  </kui-dialog>
</template>

<script lang="tsx" setup>
  import { computed, onMounted, getCurrentInstance, watch } from "vue";
  import { ref } from "vue";
  import InputButton from "../input-button";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import apiList from "/@/projects/admin-workflow-new/url.config.ts";
  import notifyTemplateTabs from "./notify-template-tabs.vue";
  import { pick, omit } from "lodash-es";
  import type { NotifyOperationDetail } from "/@/projects/admin-workflow-new/flow-designer/types.d.ts";
  import { customAlphabet } from "nanoid";
  import UserSelector from "../user-selector";

  const genId = customAlphabet(
    "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz",
    6,
  );

  const dialogVisible = ref(false);

  const props = defineProps({
    notifyTemplateTypes: {
      type: Array,
      default: [],
    },
    data: {
      type: Object,
      default: () => {},
    },
  });
  const openDialog = () => {
    dialogVisible.value = true;
    model.value = model.value.map((item) => {
      if (item.templateType === "private") {
        item.privateCode = item.code;
        item.code = "";
      }
      return item;
    });
  };
  const model = defineModel({
    type: Object as PropType<NotifyOperationDetail[]>,
    default: () => [],
  });

  const currentRowIndex = ref();
  const openTabsDialog = async (index) => {
    tabsDialogVisible.value = true;
    currentRowIndex.value = index;
    const currentRow = model.value[index];
    if (currentRow.notifyContentList?.length) {
      notifyContentList.value = currentRow.notifyContentList;
    } else {
      if (currentRow.privateCode) {
        // 说明当前为编辑私有自定义消息模板，需获取详情
        const { data } = await (proxy as any)?.$http.get(
          apiList.getNotificationDetail + "?code=" + currentRow.privateCode,
        );
        notifyContentList.value = data.details.map((item) => ({
          ...item,
          name: item.notificationType,
          label: props.notifyTemplateTypes.find((tp) => tp.name === item.notificationType)?.label,
        }));
      } else {
        notifyContentList.value = props.notifyTemplateTypes.map((item) => ({
          ...item,
          title: "",
          content: "",
        }));
      }
    }
  };

  const okTabsDialog = async () => {
    tabsDialogVisible.value = false;
    // 暂存自定义notifyContentList
    if (model.value[currentRowIndex.value].privateCode) {
      // 说明当前为编辑私有自定义消息模板
      const params = model.value[currentRowIndex.value];
      params.code = params.privateCode;
      params.details = notifyContentList.value.map((item) => ({
        ...pick(item, ["title", "content"]),
        notificationType: item.name,
      }));
      await updatePrivateNotifyTemplate(omit(params, ["privateCode"]));
    } else {
      model.value[currentRowIndex.value].notifyContentList = notifyContentList.value;
    }
  };
  const { proxy } = getCurrentInstance()!;

  const notifySettingTypeOptions = [
    {
      label: "引用通知模板",
      value: "custom",
    },
    {
      label: "自定义",
      value: "private",
    },
  ];

  const notifyTemplates = ref([]);

  const notifyContentList = ref([]);

  const tabsDialogVisible = ref(false);

  watch(
    () => props.notifyTemplateTypes,
    (val) => {
      notifyContentList.value = val.map((item) => ({
        ...item,
        title: "",
        content: "",
      }));
    },
    {
      immediate: true,
    },
  );

  const flowStore = useAppFlowStoreWithOut();

  // const tableData = ref([] as NotifyOperationDetail[]);

  const addRow = () => {
    model.value.push({
      operationType: "",
      code: "",
      privateCode: "", // 自定义通知模板的code
      templateType: "custom", // custom 引用通知模板  private 自定义
      valid: 1, // 1 启用 0 禁用
    });
  };
  const deleteRow = (index) => {
    model.value.splice(index, 1);
  };

  const dialogClosed = async () => {
    model.value.forEach(async (item) => {
      if (item.templateType === "private" && !item.privateCode) {
        if (!item.privateCode) {
          const code = genId();
          const params = {
            code,
            name: "",
            templateType: "private",
            details: item.notifyContentList.map((item) => ({
              ...pick(item, ["title", "content"]),
              notificationType: item.name,
            })),
          };
          await addPrivateNotifyTemplate(params);
          item.code = code;
        } else {
          item.code = item.privateCode;
        }
        delete item.notifyContentList;
        delete item.privateCode;
      }
    });
    dialogVisible.value = false;
  };

  const getNotifyTemplates = async () => {
    const { data } = await (proxy as any)?.$http.post(apiList.notificationPage, {
      pageNum: 1,
      pageSize: 0,
      templateType: "custom",
      status: 1,
    });
    notifyTemplates.value = data.map((item) => ({
      label: item.name,
      value: item.code,
    }));
  };

  const addPrivateNotifyTemplate = async (params) => {
    const { data } = await (proxy as any)?.$http.post(apiList.addNotification, params);
  };

  const updatePrivateNotifyTemplate = async (params) => {
    const { data } = await (proxy as any)?.$http.post(apiList.updateNotification, params);
  };

  const notifyBizTypeList = computed(() => flowStore.notifyNodeBizTypeList);

  onMounted(async () => {
    await getNotifyTemplates();
  });
</script>
