<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="notice-page-shell">
      <header class="notice-page-header">
        <h2>{{ title }}</h2>
        <div class="notice-page-actions">
          <kui-button type="default" @click="$emit('back')">返回列表</kui-button>
          <kui-button v-if="primaryText" type="primary" :disabled="primaryDisabled" @click="$emit('primary')">{{ primaryText }}</kui-button>
        </div>
      </header>
      <slot />
    </div>
  </page-wrapper>
</template>

<script lang="ts" setup name="NoticePageShell">
  defineProps<{
    title: string;
    primaryText?: string;
    primaryDisabled?: boolean;
  }>();

  defineEmits<{
    (event: "back"): void;
    (event: "primary"): void;
  }>();
</script>

<style lang="scss" scoped>
  .notice-page-shell {
    height: 100%;
    overflow: auto;
    background: #eff3fa;
    color: #606266;
    font-size: 14px;
  }

  .notice-page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 66px;
    padding: 0 30px;
    background: #fff;
  }

  .notice-page-header h2 {
    margin: 0;
    color: #303133;
    font-size: 16px;
    font-weight: 600;
  }

  .notice-page-actions {
    display: flex;
  }

  :deep(.el-button--primary) {
    border-color: #3573f3;
    background: #3573f3;
  }
</style>
