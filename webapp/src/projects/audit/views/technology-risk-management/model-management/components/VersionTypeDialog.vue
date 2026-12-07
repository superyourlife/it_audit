<template>
  <kui-dialog :model-value="visible" title="选择版本升级方式" width="520px" :close-on-click-modal="false" append-to-body @close="emit('cancel')">
    <p class="tip">{{ description }}</p>
    <div class="choices">
      <button type="button" class="choice" @click="emit('select', 'MINOR')">
        <strong>小版本升级</strong>
        <span>主版本号不变，次版本号加一，例如 v2.2 → v2.3</span>
      </button>
      <button type="button" class="choice" @click="emit('select', 'MAJOR')">
        <strong>大版本升级</strong>
        <span>主版本号加一，次版本归零，例如 v2.2 → v3.0</span>
      </button>
    </div>
    <template #footer><kui-button @click="emit('cancel')">取消</kui-button></template>
  </kui-dialog>
</template>

<script setup lang="ts">
withDefaults(defineProps<{ visible: boolean; description?: string }>(), { description: '请选择新草稿的版本迭代方式。' });
const emit = defineEmits<{ cancel: []; select: [type: 'MAJOR' | 'MINOR'] }>();
</script>

<style scoped>
.tip{margin:0 0 14px;color:#667589}.choices{display:grid;grid-template-columns:1fr 1fr;gap:12px}.choice{display:flex;flex-direction:column;gap:8px;min-height:100px;padding:16px;border:1px solid #cbd7e5;border-radius:4px;background:#fff;text-align:left;cursor:pointer}.choice:hover{border-color:#2a60a2;background:#f3f8fe;box-shadow:0 0 0 1px #2a60a2}.choice strong{color:#244f7c;font-size:15px}.choice span{color:#718095;line-height:1.6}
</style>
