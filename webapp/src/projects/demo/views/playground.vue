<template>
  <kui-table-edit :data="data.value" :items="items" @afterDelete="remove" />
</template>
<script lang="ts" setup>
  import { reactive, watch } from "vue";
  const data = reactive({
    value: [
      { key: "key1", value: "0" },
      { key: "key2", value: "0" },
      { key: "key3", value: "1" },
    ],
  });
  watch(data.value, (newValue) => {
    console.log(newValue);
  });
  const items = [
    {
      prop: "key",
      label: "键",
    },
    {
      prop: "value",
      label: "值",
      dict: "SEX",
    },
    {
      type: "button",
      label: "操作",
      width: "200",
    },
  ];

  function remove(item) {
    console.log("remove:", item);
  }
</script>
