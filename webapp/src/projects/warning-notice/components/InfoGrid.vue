<template>
  <dl class="info-grid">
    <div v-for="item in items" :key="item.label" :class="{ wide: item.wide }">
      <dt>{{ item.label }}</dt>
      <dd>
        <notice-tag v-if="item.tag" :kind="item.tag" :value="item.value" />
        <template v-else>{{ item.value || "--" }}</template>
      </dd>
    </div>
  </dl>
</template>

<script lang="ts" setup>
  import NoticeTag from "./NoticeTag.vue";

  export interface InfoItem {
    label: string;
    value?: string;
    /** 按状态标签显示。 */
    tag?: "type" | "level" | "notice" | "receipt" | "read" | "schedule";
    /** 占整行。 */
    wide?: boolean;
  }

  defineProps<{ items: InfoItem[] }>();
</script>

<style lang="scss" scoped>
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px 24px;
    margin: 0;

    > div {
      display: grid;
      grid-template-columns: 126px minmax(0, 1fr);
      gap: 10px;
      line-height: 24px;
    }

    .wide {
      grid-column: 1 / -1;
    }

    dt {
      color: #7b8794;
    }

    dd {
      margin: 0;
      color: #303133;
      overflow-wrap: anywhere;
      white-space: pre-wrap;
    }
  }

  @media (max-width: 900px) {
    .info-grid {
      grid-template-columns: minmax(0, 1fr);
    }
  }
</style>
