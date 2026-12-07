<template>
  <kui-table
    class="data-authority-table"
    :data="tableData"
    :items="items"
    row-key="id"
    style="width: 100%"
    size="small"
  >
    <template #display="{ row, column, $index }">
      <kui-checkbox
        v-model="row.configEnable.display"
        :indeterminate="row.displayIsIndeter"
        @change="(val) => change(val, row, column, $index)"
      />
    </template>
    <template #editable="{ row, column, $index }">
      <kui-checkbox
        v-model="row.configEnable.editable"
        :indeterminate="row.editableIsIndeter"
        @change="(val) => change(val, row, column, $index)"
      />
    </template>
    <template #required="{ row, column, $index }">
      <kui-checkbox
        v-model="row.configEnable.required"
        :indeterminate="row.requiredIsIndeter"
        @change="(val) => change(val, row, column, $index)"
      />
    </template>
  </kui-table>
</template>

<script lang="ts" setup>
  import { ref, watch, getCurrentInstance, onMounted } from "vue";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  const emit = defineEmits(["set-condition", "update:modelValue"]);

  const props = defineProps({
    modelValue: {
      type: Array,
      default: () => [],
    },
    formId: {
      type: Array,
      default: () => [],
    },
  });

  const items = [
    {
      prop: "compName",
      label: "数据项",
    },
    {
      prop: "display",
      label: "查看",
      width: 55,
    },
    {
      prop: "editable",
      label: "编辑",
      width: 55,
    },
    {
      prop: "required",
      label: "必填",
      width: 55,
    },
  ];

  const { $http } = getCurrentInstance()?.proxy!;
  const tableData = ref([]);

  watch(
    () => tableData.value,
    (val) => {
      const permissions = val.filter((item) => item.id !== "_ALL_ROW_");
      emit("update:modelValue", permissions);
    },
  );

  const change = (val, row, column, $index) => {
    emit("update:modelValue", tableData.value);
  };

  // 请求model.form_permissions权限list的值
  const getAuthorityData = async () => {
    let { data } = await $http.get(apiList.getForms, { formId: props.formId });
    data = JSON.parse(data);
    const nodeMap = new Map();
    props.modelValue?.forEach((item) => {
      buildNodeMap(item, nodeMap);
    });
    // 键来自list，值来自props.modelValue，若props.modelValue不存在，则使用list的值
    data?.forEach((item) => {
      mergeAttributes(nodeMap, item);
    });
    tableData.value = data;
  };

  function buildNodeMap(item, map) {
    map.set(item.id, item);
    for (const child of item.children || []) {
      buildNodeMap(child, map);
    }
  }

  function mergeAttributes(fromMap, toNode) {
    const fromNode = fromMap.get(toNode.id);
    if (fromNode) {
      toNode.configEnable = {
        ...(fromNode.configEnable ?? {}),
      };
    }

    // 继续处理子节点
    for (const child of toNode.children) {
      if (child) {
        mergeAttributes(fromMap, child);
      }
    }
  }

  onMounted(() => {
    getAuthorityData();
  });
</script>

<style lang="scss">
  .data-authority-table {
    .el-table__placeholder{
      width: 0!important;
    }
  }
</style>
