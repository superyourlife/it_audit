### 多个layout

```vue
<template>
  <div class="layout-demo">
    <kui-layout height="300" is-block aside-width="300px" aside-not-block is-reverse >
      <template #aside>
        <div>左侧菜单树</div>
      </template>
      <div>主体内容区域相反方向</div>
    </kui-layout>
    <br />
    <kui-layout height="300" is-block main-not-block footer-not-block header-not-block >
      <template #header>
        <div>集群名称：XXX</div>
      </template>
      <kui-field title="集群概况" is-block height="100%"></kui-field>
      <template #footer>
        <div>分页栏</div>
      </template>
    </kui-layout>
  </div>
</template>
<style>
.layout-demo {
  background-color: #f1f5f8;
  padding: 16px 20px;
}
</style>

```
