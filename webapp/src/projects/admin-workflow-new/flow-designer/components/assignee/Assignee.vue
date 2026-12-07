<!--
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-07-23 15:37:10
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-23 16:20:31
 * @Description: 
 * @FilePath: /web/src/projects/admin-workflow-new/flow-designer/components/assignee/Assignee.vue
-->
<template>
  <kui-select v-model="assignType" class="assign-type-select">
    <kui-option
      v-for="item in assignTypeList"
      :key="item.value"
      :label="item.label"
      :value="item.value"
    />
  </kui-select>
  <user-selector
    v-if="assignType === 'org'"
    v-bind="props.extendUserSelectorProps"
    :modelValue="props.assigneeOrg"
    @update:modelValue="(val) => setAssignee(assignType, val)"
  />
  <!-- 公式选择器 -->
  <function-dialog
    v-else
    :assigneeData="props.assigneeFunction"
    :formId="props.formId"
    @set-assignee="setAssignee"
  />
</template>

<script lang="ts" setup>
import { onMounted, ref, watch } from "vue";
import FunctionDialog from "./FunctionDialog.vue";
import UserSelector from "../user-selector";
const emit = defineEmits(["set-assignee"]);
const props = defineProps({
  custom_assign_type: {
    type: String,
    default: "org",
  },
  formId: {
    type: String,
    default: "",
  },
  assigneeOrg: {
    type: Array,
    default: () => [],
  },
  assigneeFunction: {
    type: Array,
    default: () => [],
  },
  extendUserSelectorProps: {
    type: Object,
    default: () => ({}),
  },
});

const assignTypeList = [
  { label: "从组织架构选择", value: "org" },
  { label: "使用公式定义器", value: "function" },
];
const assignType = ref("org");

watch(
  () => props.custom_assign_type,
  (newValue) => {
    if (newValue) {
      assignType.value = newValue;
    } else {
      assignType.value = "org";
    }
  },
  { immediate: true }
);

const setAssignee = (type, value) => {
  emit("set-assignee", type, value);
};

onMounted(() => {});
</script>

<style lang="scss">
.assign-type-select + .el-input {
  margin-top: 8px;
}
</style>
<style scoped lang="scss">
.wrapper {
  display: flex;

  .assign-type-select {
    flex: 1;
  }
}
</style>
