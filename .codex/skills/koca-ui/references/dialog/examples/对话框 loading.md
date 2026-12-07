### 对话框 loading

```vue
<template>
  <kui-button @click="dialogVisible = true">点击打开对话框</kui-button>
  <kui-dialog
    ref="kDialog"
    title="我是对话框标题"
    v-model="dialogVisible"
    :loading="true"
  >
    <template #default> 我是对话框内容 </template>
    <template #footer>
      <kui-button @click="showLoading">开启loading</kui-button>
      <kui-button @click="hideLoading">关闭loading</kui-button>
    </template>
  </kui-dialog>
</template>

<script lang="ts" setup>
import { ref } from "vue";
const dialogVisible = ref(false);
const kDialog = ref(null);
function showLoading() {
  kDialog.value?.showLoading();
}

function hideLoading() {
  kDialog.value?.hideLoading();
}
</script>
```
