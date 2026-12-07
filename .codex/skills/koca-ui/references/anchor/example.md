### 基础用法

通过传入一个 `anchor-list` ，通过 `container` 指定滚动的区域，点击锚点后，会将对应 `id` 的区域滚动到可视范围

```vue
<template>
  <div class="wrap">
    <div class="scroll-wrap">
      <kui-scrollbar height="300px" wrap-class="list">
        <div v-for="(item, ind) in anchorList" :key="ind" class="scroll-item" :id="item.groupName">
          <h1>{{ item.groupName }}</h1>
        </div>
      </kui-scrollbar>
    </div>
    <kui-anchor :anchor-list="anchorList" container=".list" @onChange="change"></kui-anchor>
  </div>
</template>
<script lang="ts" setup>
const anchorList = [
  {
    groupName: '测试11',
  },
  {
    groupName: '测试22',
  },
  {
    groupName: '测试33',
  },
  {
    groupName: '测试44',
  },
  {
    groupName: '测试55',
  },
];

function change(newVal, oldVal) {
  console.log('newVal================', newVal);
  console.log('oldVal================', oldVal);
}
</script>
<style lang="scss">
.wrap {
  display: flex;
  .scroll-wrap {
    flex: 1;
  }
  .kui-anchor {
    width: 120px;
  }
}
.scroll-item {
  height: 200px;
}
</style>

```
