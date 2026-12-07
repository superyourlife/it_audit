<template>
  <input-button
    icon="kui-icon-group"
    class="mt-8px"
    :mold-props="{
      modelValue: displayValue,
      showTooltip: true,
      variant: 'fill',
    }"
    @btnClick="openDialog"
  />
  <kui-dialog
    v-model="dialogVisible"
    title="选择处理人"
    :width="1302"
    :ok-callback="okCallback"
  >
    <div class="function-wrap">
      <kui-list
        value-key="key"
        label-key="name"
        :width="282"
        :max-height="720"
        :row-height="48"
        :icon="MemberFilled"
        :data="functionList"
        @node-click="nodeClick"
      />
      <div class="condition-wrap">
        <kui-row class="condition-title" :gutter="20">
          <kui-col :span="6"> 处理人类型 </kui-col>
          <kui-col :span="16"> </kui-col>
          <kui-col :span="2"> 操作 </kui-col>
        </kui-row>
        <kui-scrollbar height="500px">
          <kui-row v-for="item in conditionsList" :key="item.id" :gutter="20">
            <kui-col :span="6">
              <!-- 处理人类型 -->
              <kui-select
                v-model="item.key"
                style="width: 100%"
                :options="functionList"
                value-key="key"
                label-key="name"
                @change="handleChange(item)"
              />
            </kui-col>
            <kui-col :span="16">
              <!-- 选择处理人 -->
              <kui-row v-for="i in item.args" :key="i.key" :gutter="20">
                <kui-col v-if="!!i.internal" :span="12">
                  <kui-input :model-value="i.hint" width="100%" disabled />
                </kui-col>

                <kui-col v-else :span="12">
                  <!-- 固定存在的参数选项 -->
                  <kui-select
                    v-model="i.type"
                    width="100%"
                    :options="functionTypeList"
                  />
                </kui-col>

                <!-- 根据 '固定存在的参数选项' 选中的值联动展示 -->
                <kui-col
                  v-if="!i.internal && i.type === 'CUSTOMVAR'"
                  :span="12"
                >
                  <kui-select
                    v-model="i.value"
                    width="100%"
                    placeholder="CUSTOMVAR"
                    :options="customVarsList"
                    value-key="key"
                    label-key="name"
                  />
                </kui-col>
                <kui-col
                  v-if="!i.internal && formId && i.type === 'VAR'"
                  :span="12"
                >
                  <kui-tree-select
                    v-model="i.value"
                    placeholder="VAR"
                    width="100%"
                    :data="formItemsList"
                    node-key="id"
                    :props="treeDefaultProps"
                  />
                </kui-col>
                <kui-col
                  v-if="
                    !i.internal && i.type === 'FIXED' && i.returnType === 'int'
                  "
                  :span="12"
                >
                  <!-- 数字 -->
                  <kui-number v-model="i.value" width="100%" />
                </kui-col>
                <kui-col
                  v-if="
                    !i.internal &&
                    i.type === 'FIXED' &&
                    i.returnType === 'com.szkingdom.workflow.model.IGroup'
                  "
                  :span="12"
                  style="display: flex"
                >
                  <!-- 选人 -->
                  <user-selector
                    :modelValue="i.value ? [i.value] : []"
                    :max="1"
                    @update:modelValue="(value) => handleUpdteUser(i, value)"
                  ></user-selector>
                </kui-col>
                <kui-col
                  v-if="
                    !i.internal &&
                    i.type === 'FIXED' &&
                    i.returnType === 'boolean'
                  "
                  :span="12"
                >
                  <!-- 是否 -->
                  <kui-select v-model="i.value" width="100%">
                    <kui-option label="是" :value="true" />
                    <kui-option label="否" :value="false" />
                  </kui-select>
                </kui-col>
                <kui-col
                  v-if="
                    !i.internal &&
                    i.type === 'FIXED' &&
                    i.returnType === 'java.lang.String'
                  "
                  :span="12"
                >
                  <!-- 字符串 -->
                  <kui-input v-model="i.value" width="100%" />
                </kui-col>
              </kui-row>
            </kui-col>
            <kui-col :span="2" class="condition-oper">
              <kui-button
                type="warning"
                size="small"
                :icon="Minus"
                @click="deleteItem(item)"
              />
            </kui-col>
          </kui-row>
        </kui-scrollbar>
      </div>
    </div>
  </kui-dialog>
</template>

<script lang="ts" setup>
import { getCurrentInstance, ref, watch, inject } from "vue";
import { MemberFilled, Minus } from "@szkingdom.koca/icons-vue";
import { FLOW_GLOBAL_PROPS_KEY } from "../../consts";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import InputButton from "../input-button";
import UserSelector from "../user-selector";
const emit = defineEmits(["set-assignee"]);
const props = defineProps({
  formId: {
    type: String,
    default: "",
  },
  assigneeData: {
    type: Array,
    default: () => [],
  },
});
const { proxy } = getCurrentInstance()!;

const functionTypeList = [
  { label: "起草人身份", value: "CUSTOMVAR" },
  { label: "流程数据项", value: "VAR" },
  { label: "固定值", value: "FIXED" },
];
const dialogVisible = ref(false);

const treeDefaultProps = { children: "children", label: "itemName" };
const formItemsList = ref<any>([]);
const displayValue = ref("");

// 完成人-函数
const functionList = ref<any>([]);
const customVarsList = ref<any>([]);

// 完成人-函数-储存右边的条件描述list
const conditionsList = ref<any>([]);

// 回填数据
watch(
  () => props.assigneeData,
  (newValue: any) => {
    if (newValue) {
      conditionsList.value = newValue;
      displayValue.value = newValue.map((item) => item.name).join(",");
    } else {
      conditionsList.value = [];
      displayValue.value = "";
    }
  },
  { immediate: true, deep: true }
);

function handleUpdteUser(data, value) {
  data.value = value[0];
}

const deleteItem = (row) => {
  const newList = conditionsList.value.filter((item) => item.id !== row.id);
  conditionsList.value = newList;
};

const nodeClick = (row: any) => {
  const newItem = {
    ...row,
    id: new Date().getTime().toString(),
    args: row.args.map((item) => {
      return { ...item, value: null };
    }),
  };
  conditionsList.value = [...conditionsList.value, newItem];
};

// 切换处理人类型
const handleChange = (item) => {
  // 获取新切换的原始对象
  const getNewItem = functionList.value.filter(
    (item1) => item1.key === item.key
  );
  // 赋值原始对象并加id
  conditionsList.value = conditionsList.value.map((item1) => {
    if (item.id === item1.id) {
      return { ...getNewItem[0], id: new Date().getTime().toString() };
    }
    return item1;
  });
};


const okCallback = () => {
  displayValue.value = conditionsList.value
    .map((item: any) => item.name)
    .join(",");
  emit("set-assignee", "function", conditionsList.value);
  closeDialog();
};

const closeDialog = () => {
  dialogVisible.value = false;
  conditionsList.value = [];
};
const openDialog = () => {
  dialogOpen();
  conditionsList.value = props.assigneeData;
  dialogVisible.value = true;
};

// 获取完成人数据-从函数选择
const getFunctionList = async () => {
  const res: any = await (proxy as any)?.$http.get(ApiList.assignFunctions);
  functionList.value = res.data;
};

const getCustomVarsList = async () => {
  const res: any = await (proxy as any)?.$http.get(ApiList.customVars);
  customVarsList.value = res.data;
};

const getFormItemsList = async () => {
  const res: any = await (proxy as any)?.$http.get(ApiList.getFormItems, {
    formId: formId.value,
  });
  formItemsList.value = res.data;
};

const FLOW_GLOBAL_PROPS = inject(FLOW_GLOBAL_PROPS_KEY);

const formId = computed(() => {
  return props.formId || FLOW_GLOBAL_PROPS?.properties?.defaultFormId;
});
// formId存在（有选择表单）时候再去请求
watch(
  () => formId.value,
  (newValue: any) => {
    if (newValue) {
      getFormItemsList();
    }
  },
  { immediate: true }
);

function dialogOpen() {
  getFunctionList();
  getCustomVarsList();
}
</script>

<style scoped lang="scss">
.function-wrap {
  display: flex;

  .kui-list {
    background: #f7f9fb;
    border-radius: 3px;
    padding: 16px;

    ::v-deep(.kui-list-node) {
      border-radius: 2px;
      background: #edf0f6;
      padding: 0 16px;
    }
  }

  .condition-wrap {
    flex: 1;
    margin-left: 20px;

    .kui-row {
      margin-bottom: 14px;
    }

    .condition-title {
      background: #f4f4f4;
    }
  }
}
</style>
