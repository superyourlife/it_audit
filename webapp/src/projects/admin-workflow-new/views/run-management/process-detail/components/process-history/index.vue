<template>
  <kui-table :items="processStepsItems" :data="taskHistory"></kui-table>
</template>

<script lang="ts" setup>
  const props = defineProps({
    processInstanceId: {
      type: String,
      default: "",
    },
    url: {
      type: String,
      default: "",
    },
  });
  const { $http } = getCurrentInstance()?.proxy!;

  const taskHistory = ref([]);

  async function getTaskHistory() {
    const { data } = await $http.get(props.url, {
      processInstanceId: props.processInstanceId,
    });
    taskHistory.value = data;
    console.log(props.url, data, "--------");
  }
  const processStepsItems = [
    {
      type: "index",
    },
    {
      prop: "name",
      label: "节点名称",
    },
    {
      prop: "assigneeName",
      label: "经办人",
    },
    // {
    //   prop: "commentMessage",
    //   label: "处理意见",
    // },
    {
      prop: "startTime",
      label: "接收时间",
    },
    {
      prop: "endTime",
      label: "处理时间",
    },
    {
      prop: "durationTime",
      label: "耗时",
    },
  ];

  onMounted(() => {
    getTaskHistory();
  });
</script>
