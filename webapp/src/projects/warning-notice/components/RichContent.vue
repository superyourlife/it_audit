<template>
  <!-- 正文保存时已由后端按白名单过滤，只留排版用的标签和样式 -->
  <!-- eslint-disable-next-line vue/no-v-html -->
  <div v-if="content" class="rich-text" v-html="content"></div>
  <div v-else>--</div>
</template>

<script lang="ts" setup>
  defineProps<{ content?: string }>();
</script>

<style lang="scss" scoped>
  @import "../styles/rich-text.scss";
</style>
