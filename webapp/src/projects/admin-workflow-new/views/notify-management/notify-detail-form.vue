<template>
  <kui-form v-model="model" :inline="false">
    <kui-form-item v-bind="formProps" label="消息标题" prop="enable" label-width="160px">
      <kui-radio-group :options="radioOptions" v-model="model.enable" />
    </kui-form-item>
    <kui-form-item label="消息正文" prop="notificationType" label-width="160px">
      <kui-checkbox-group :options="checkOptions" v-model="model.notificationType" />
    </kui-form-item>
  </kui-form>
</template>

<script setup lang="ts">
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  const emit = defineEmits(["update:modelValue"]);

  const props = defineProps({
    formProps: {
      type: Object,
      default: () => ({}),
    },
    modelValue: {
      type: Object,
      default: () => ({
        enable: false,
        notificationType: [],
      }),
    },
  });

  const flowStore = useAppFlowStoreWithOut();

  const model = computed({
    get() {
      return props.modelValue;
    },
    set(value) {
      emit("update:modelValue", value);
    },
  });

  const radioOptions = [
    { value: true, label: "是" },
    { value: false, label: "否" },
  ];

  const checkOptions = computed(() => flowStore.getNotifyChannelList);
</script>
