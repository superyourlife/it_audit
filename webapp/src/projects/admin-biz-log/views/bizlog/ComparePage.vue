<template>
  <kui-dialog
    :model-value="visible"
    title="查看页面"
    :show-footer="false"
    :loading="loading"
    @close="handleCancel"
  >
    <component :is="comp" ref="componentRef" :model="modelValue" />
  </kui-dialog>
</template>

<script setup>
  import {
    defineProps,
    defineEmits,
    getCurrentInstance,
    watch,
    ref,
    defineAsyncComponent,
  } from "vue";
  import { getApiList } from "./url.config";
  // const aaa = defineAsyncComponent(() => import("/@/projects/admin-biz-log/views/bizlog/demo.vue"));
  const emit = defineEmits(["update:visible"]);
  const componentRef = ref();

  const props = defineProps({
    visible: {
      type: Boolean,
      default: false,
    },
    model: {
      type: Object,
      default: () => ({}),
    },
    loading: {
      type: Boolean,
      default: false,
    },
  });
  const { proxy } = getCurrentInstance();
  const modelValue = ref();
  const comp = ref("");
  const ApiList = getApiList();
  watch(
    () => props.visible,
    async (value) => {
      if (value) {
        const { data } = await proxy.$http.post(ApiList.queryLogDetail, {
          logSerialNo: props.model.logSerialNo,
        });
        modelValue.value = data;
        try {
          modelValue.value.newValue = JSON.parse(data.newValue);
          modelValue.value.oldValue = JSON.parse(data.oldValue);
        } catch {}
        comp.value = defineAsyncComponent(() => import("/@/projects" + data.detailPagePath));
        console.log(modelValue.value, "modelValue");
      }
    },
  );
  function handleCancel() {
    emit("update:visible", false);
  }
</script>
