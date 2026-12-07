<template>
  <div class="wrapper">
    <kui-input v-model="inputText" disabled class="assign-type" />
    <org-dialog :assigneeData="modelValue" @set-assignee="setAssignee" />
  </div>
</template>

<script lang="ts" setup>
  import { onMounted, ref, watch } from "vue";
  import OrgDialog from "./OrgDialog.vue";

  const emit = defineEmits(["update:modelValue"]);
  const props = defineProps({
    modelValue: {
      type: Array,
      default: () => [],
    },
  });
  const inputText = ref("");

  watch(
    () => props.modelValue,
    (newValue: any) => {
      inputText.value = `已选中${newValue.length}项`;
    },
    { immediate: true, deep: true },
  );

  const setAssignee = (type, value) => {
    emit("update:modelValue", value);
  };

  onMounted(() => {});
</script>

<style scoped lang="scss">
  .wrapper {
    display: flex;
    .assign-type {
      flex: 1;
    }
  }
</style>
