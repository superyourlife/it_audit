### 嵌套的 Dialog

如果需要在一个 Dialog 内部嵌套另一个 Dialog，需要使用 `append-to-body` 属性。

正常情况下，我们不建议使用嵌套的 Dialog，如果需要在页面上同时显示多个 Dialog，可以将它们平级放置。对于确实需要嵌套 Dialog 的场景，我们提供了`append-to-body`属性。将内层 Dialog 的该属性设置为 true，它就会插入至 body 元素上，从而保证内外层 Dialog 和遮罩层级关系的正确。

```vue
<template>
  <kui-button @click="outerVisible = true">点击打开外层对话框</kui-button>
  <kui-dialog v-model="outerVisible" title="Outer Dialog">
    <template #default>
      <kui-dialog
        v-model="innerVisible"
        width="30%"
        title="Inner Dialog"
        append-to-body
      />
    </template>
    <template #footer>
      <div class="dialog-footer">
        <kui-button @click="outerVisible = false">取消</kui-button>
        <kui-button type="primary" @click="innerVisible = true"
          >点击打开内层对话框</kui-button
        >
      </div>
    </template>
  </kui-dialog>
</template>

<script lang="ts" setup>
import { ref } from "vue";

const outerVisible = ref(false);
const innerVisible = ref(false);
</script>
<style scoped>
.dialog-footer button:first-child {
  margin-right: 10px;
}
</style>
```
