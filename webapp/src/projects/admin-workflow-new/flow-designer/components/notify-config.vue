<template>
  <kui-form v-model="model" :inline="false">
    <kui-form-item v-bind="formProps" label="是否通知" prop="enabled" label-width="160px">
      <kui-radio-group :options="radioOptions" v-model="model.enabled" border />
    </kui-form-item>
    <kui-form-item
      v-if="model.enabled"
      label="通知方式"
      prop="notificationTypes"
      label-width="160px"
    >
      <kui-checkbox-group :options="checkOptions" v-model="model.notificationTypes" />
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
        enabled: false,
        notificationTypes: [],
      }),
    },
  });

  const flowStore = useAppFlowStoreWithOut();

  const model = computed({
    get() {
      return props.modelValue
        ? props.modelValue
        : {
            enabled: false,
            notificationTypes: [],
          };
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
