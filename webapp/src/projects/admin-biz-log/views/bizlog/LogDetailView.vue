<template>
  <kui-dialog
    :model-value="visible"
    title="流水明细"
    :show-footer="false"
    :loading="loading"
    @close="handleCancel"
  >
    <kui-field title="旧值">
      <kui-json-editor :model-value="compareValue.oldValue" mode="read" />
    </kui-field>
    <kui-field title="新值">
      <kui-json-editor :model-value="compareValue.newValue" mode="read" />
    </kui-field>
    <kui-field title="返回值">
      <kui-json-editor :model-value="compareValue.responseValue" mode="read" />
    </kui-field>
  </kui-dialog>
</template>
<script setup>
  import { defineProps, defineEmits, getCurrentInstance, watch, ref } from "vue";
  import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
  import { getApiList } from "./url.config";
  import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
  const ApiList = getApiList();
  const emit = defineEmits(["update:visible"]);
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
  const compareValue = ref({
    newValue: "",
    oldValue: "",
    responseValue: "",
  });

  watch(
    () => props.visible,
    async (value) => {
      if (value) {
        const { data } = await proxy.$http.post(ApiList.queryLogDetail, {
          logSerialNo: props.model.logSerialNo,
        });
        compareValue.value = data;
      }
    },
  );

  function handleCancel() {
    emit("update:visible", false);
  }
</script>
