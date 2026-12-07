<template>
  <contentWrapper page-title="我的收藏" :tabData="tabData" />
</template>
<script lang="ts" setup>
  import contentWrapper from "/@/projects/admin-file-manage-new/layouts/contentWrapper.vue";

  const tabData = [
    {
      label: "个人空间",
    },
    {
      label: "团队空间",
    },
  ];
</script>
<style lang="scss" scoped></style>
