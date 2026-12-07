<template>
  <page-wrapper contentBackground>
    <kui-scrollbar>
      <kui-table :items="tableItems" :data="tableData" height="100%">
        <template #expand="{ row }">
          <kui-table :items="childItems" :data="row.dictItemList" border> </kui-table>
        </template>
      </kui-table>
    </kui-scrollbar>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { ref, onMounted } from "vue";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  const tableItems = [
    { type: "expand" },
    { prop: "dictCode", label: "字典编码" },
    { prop: "dictName", label: "字典名称" },
  ];

  const childItems = [
    { prop: "dictItem", label: "字典项编码" },
    { prop: "dictItemName", label: "字典项名称" },
  ];

  const tableData = ref([]);
  const flowStore = useAppFlowStoreWithOut();
  onMounted(async () => {
    tableData.value = flowStore.flowDict;
  });
</script>
