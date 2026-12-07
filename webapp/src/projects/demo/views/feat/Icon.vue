<script lang="ts" setup name="IconPicker">
  import { ref } from "vue";
  import { MemberSet, Broom, Message } from "@szkingdom.koca/icons-vue";

  const iconName = ref("kui-icon-access");
  const icons = [
    "kui-icon-member",
    "kui-icon-excel",
    "kui-icon-videocall",
    "kui-icon-monitorpoint",
    "kui-icon-apply",
    "kui-icon-operation",
    "kui-icon-review",
    "kui-icon-data",
    "kui-icon-run",
    "kui-icon-attemper",
    "kui-icon-database",
    "kui-icon-tools-operation",
    "kui-icon-indicator",
    "kui-icon-fullview",
    "kui-icon-monitor",
    "kui-icon-alarm",
    "kui-icon-gateway",
    "kui-icon-access",
    "kui-icon-flow",
    "kui-icon-alarm-clock",
    "kui-icon-vision",
    "kui-icon-register",
    "kui-icon-tools",
    "kui-icon-batch",
    "kui-icon-glide",
    "kui-icon-menu",
    "kui-icon-routine",
    "kui-icon-files",
    "kui-icon-reports",
    "kui-icon-engine",
    "kui-icon-designer",
    "kui-icon-setting",
    "kui-icon-API",
    "kui-icon-code",
  ];
  function onChange(val) {
    console.log(val);
  }
</script>
<template>
  <page-wrapper fixedHeight contentFullHeight title="图标使用示例">
    <kui-card header="KOCA Icons使用" shadow="never">
      <span>Component形式: </span>
      <kui-space>
        <kui-icon>
          <MemberSet />
        </kui-icon>
        <kui-icon>
          <Broom />
        </kui-icon>
        <kui-icon>
          <Message />
        </kui-icon>
      </kui-space>
      <br />
      <span>class形式: </span>
      <kui-space>
        <kui-icon class="kui-icon-search" />
        <kui-icon class="kui-icon-member-set" />
        <i class="kui-icon-message"></i>
      </kui-space>
    </kui-card>
    <kui-card header="图标选择器" class="mt-20px" shadow="never">
      <kui-icon-picker
        v-model="iconName"
        :icons="icons"
        placeholder="请选择图标"
        @select="onChange"
      />
    </kui-card>
  </page-wrapper>
</template>
