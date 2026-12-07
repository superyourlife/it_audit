<template>
  <kui-tabs :panes="model">
    <template v-for="pane in model" #[pane.name] :key="pane.name">
      <kui-form-item v-if="model.title !== 'undefined'" label="标题" required>
        <var-ref-input v-model="pane.title" inputWidth="500px" v-bind="data" />
      </kui-form-item>
      <kui-form-item v-if="model.content !== 'undefined'" label="正文" required>
        <var-ref-input
          v-model="pane.content"
          inputType="textarea"
          inputWidth="500px"
          v-bind="data"
        />
      </kui-form-item>
    </template>
  </kui-tabs>
</template>

<script setup lang="ts" name="NotifyTemplateTabs">
  import VarRefInput from "../var-ref-input/index.vue";
  // 保留原有模块初始化和样式副作用。
  import "/@/projects/admin-workflow-new/store/flow";


  defineProps({
    data: {
      type: Object,
      default: () => ({
        processSysVars: [],
        processFormVars: [],
      }),
    },
  });

  const model = defineModel();
</script>
