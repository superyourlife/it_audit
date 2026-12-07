<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <kui-tabs v-model="activeName" type="card" :panes="panes" @tab-click="handleClick">
      <template v-for="pane in panes" #[pane.name] :key="pane.name">
        <kui-button @click="btnClick">click</kui-button>
        <div style="background: red; height: 2000px">{{ pane.label }}</div>
      </template>
    </kui-tabs>
  </page-wrapper>
</template>

<script lang="ts" setup>
  import { useGo } from "@szkingdom.koca/template/hooks";
  import type { TabsPaneContext } from "element-plus";
  import { ref } from "vue";
  const activeName = ref("second");
  const panes = [
    {
      name: "first",
      label: "用户管理",
    },
    {
      name: "second",
      label: "配置管理",
    },
    {
      name: "third",
      label: "角色管理",
    },
    {
      name: "fourth",
      label: "定时任务补偿",
    },
  ];
  const handleClick = (tab: TabsPaneContext, event: Event) => {
    console.log(tab, event);
  };
  const go = useGo();

  const btnClick = () => {
    go("/admin-basic/views/user/UserInfoManager?a=1");
  };
</script>
