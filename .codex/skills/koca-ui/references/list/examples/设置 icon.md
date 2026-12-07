### 设置 icon

可以传入指定图标，也可以通过函数形式，根据数据的特定标识来设置不同的图标。

```vue
<template>
  <kui-list ref="listRef" :data="list" :height="260" :icon="Star"></kui-list>
  <kui-divider>icon是函数</kui-divider>
  <kui-list ref="listRef" :data="list" :height="260" :icon="setIcon"></kui-list>
</template>
<script lang="ts" setup>
import { ref, h, resolveComponent } from 'vue'
import { Star, Delete } from '@szkingdom.koca/icons-vue'
const listRef = ref()

const temp: { label: string; value: number }[] = []

for (let i = 0; i < 10; i++) {
  temp.push({ label: `信息-----${i}`, value: i })
}
const list = temp

function setIcon(data) {
  return h(
    resolveComponent('kui-icon'),
    null,
    h(data.value % 2 === 0 ? Star : Delete)
  )
}
</script>

```
