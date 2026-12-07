### drawer的其它事件方法和属性

设置 `partial` 属性后，遮罩层的 `position` 为 `absolute`

```vue
<template>
   <div class="container">
    <kui-button @click="visible = true">是否可以点击modal和esc控制关闭抽屉</kui-button>
    <kui-button @click="visible1 = true">延时关闭和打开抽屉,没有遮罩层</kui-button>
    <kui-button @click="visible2 = true">drawer的事件</kui-button>
    <kui-drawer
    v-model="visible"
    title="我是标题"
    :direction="direction"
    :before-close="handleClose"
    :close-on-click-modal="false"
    :close-on-press-escape ="false"
  >
    <span>我是不可以点击modal和esc控制关闭的抽屉</span>
  </kui-drawer>

    <kui-drawer
    v-model="visible1"
    title="我是标题"
    :direction="direction"
    :open-delay="1000"
    :close-delay="1000"
    :modal="false"
    :destroy-on-close="true"
    :show-close="false"
  >
    <span>我是延时关闭和打开抽屉,并在关闭时销毁内容</span>
  </kui-drawer>
    <kui-drawer
    v-model="visible2"
    title="我是标题"
    :direction="direction"
    :destroy-on-close="true"
    modalClass="modal-class"
    :z-index="2000"
    @open="open"
    @opened="opened"
    @close="close"
    @closed="closed"
  >
    <span>我是延时关闭和打开抽屉,并在关闭时销毁内容</span>
  </kui-drawer>
    </div>
</template>

<script></script>
<script lang="ts" setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const drawer = ref()
const visible = ref(false)
const visible1 = ref(false)
const visible2 = ref(false)
const direction = ref('rtl')
const open = () => {
  ElMessage.info("Drawer 打开的回调")
}
const opened = () => {
   ElMessage.info("Drawer 打开动画结束时的回调")
}
const close = () => {
   ElMessage.info("Drawer 关闭的回调")
}
const closed = () => {
  ElMessage.info("Drawer 关闭动画结束时的回调")
}
const handleClose = () => {
  visible.value = false;
}
</script>
<style scoped>
.container {
  width: 100%;
  height: 20px;
  position: relative;
}
</style>
```

:::tip

Drawer 内的内容是懒加载的，也就是说在第一次打开 Drawer 之前，你传入的插槽内容是不会被渲染到 DOM 上的，这个功能可以用来优化页面性能。但因此带来的后果是如果你想要对 Drawer 中间的内容进行 DOM API 操纵，例如使用 `ref` 来控制，你应当在 Drawer 的 `open` 事件触发之后来做。

:::

:::tip

Drawer 还提供一个 `destroy-on-close` 的 API，用来控制是否在 Drawer 隐藏之后把 Drawer 的默认插槽内的内容销毁。 当你需要你的 `挂载的` 生命周期每次打开时你可以使用此 API。

:::
