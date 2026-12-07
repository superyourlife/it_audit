<template>
  <kui-form :inline="false" label-position="top">
    <kui-form-item label="推送方式">
      <kui-radio-group :options="options" v-model="notifyType"></kui-radio-group>
    </kui-form-item>
    <kui-form-item v-if="notifyType === 1">
      <kui-select
        :options="selectOptions"
        v-model="model.notificationTypes"
        multiple
        :checkAllThreshold="5"
      />
    </kui-form-item>
    <kui-form-item label="推送内容">
      <kui-radio-group
        :options="options"
        v-model="notifyContent"
        @change="notifyContentTypeChange"
      ></kui-radio-group>
    </kui-form-item>
    <kui-form-item>
      <ConfigDetail
        v-if="notifyContent === 1"
        :notifyTemplateTypes="nodeNotifyMethods"
        :data="configDetailData"
        v-model="model.operationDetails"
      />
    </kui-form-item>
  </kui-form>
</template>

<script lang="tsx" setup name="NotifactionDetail">
  import { computed, ref } from "vue";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import ConfigDetail from "./config-detail.vue";
  import { getCurrentInstance } from "vue";
  import type { NotifyModelType } from "/@/projects/admin-workflow-new/flow-designer/types.d.ts";

  const flowStore = useAppFlowStoreWithOut();

  const notifyType = ref(0);
  const notifyContent = ref(0);

  const notificationTypes = ref([]);

  const instance = getCurrentInstance()!;

  const model = defineModel({
    type: Object as PropType<NotifyModelType>,
    default: () => ({}) as NotifyModelType,
  });

  watch(
    () => notifyType.value,
    (val1) => {
      // 系统默认
      if (val1 === 0) {
        delete model.value.notificationTypes;
      }
    },
  );

  const notifyContentTypeChange = (val1) => {
    // 系统默认
    if (val1 === 0) {
      delete model.value.operationDetails;
    } else {
      if (!model.value.operationDetails) {
        model.value.operationDetails = [];
      }
    }
  };

  // watch(
  //   () => model.value,
  //   (val) => {
  //     // 系统默认
  //     if (val.notificationTypes && val.notificationTypes.length > 0) {
  //       notifyType.value = 1;
  //     }
  //     if (val.operationDetails && val.operationDetails.length > 0) {
  //       notifyContent.value = 1;
  //     }
  //   }
  // );

  onMounted(() => {
    notifyType.value =
      model.value.notificationTypes && model.value.notificationTypes.length > 0 ? 1 : 0;
    notifyContent.value =
      model.value.operationDetails && model.value.operationDetails.length > 0 ? 1 : 0;
  });

  const owner = computed(() => {
    let parent = instance.parent as any;
    while (parent && !parent.PROCESS_DESIGNER_INSTANCE_ID) {
      parent = parent.parent;
    }
    return parent;
  });

  // 当前流程选中
  defineProps({
    // 当前流程的推送方式
    processNotifyMethods: {
      type: Array,
      default: () => [],
    },
    formId: {
      type: String,
      default: "",
    },
  });

  const selectOptions = computed(() => flowStore.getNotifyChannelList);

  const configDetailData = computed(() => ({
    processSysVars: owner.value?.store?.states?.processSysVars,
    processFormVars: owner.value?.store?.states?.processFormVars,
  }));
  // 当前节点的消息推送推送方式
  const nodeNotifyMethods = computed(() =>
    notifyType.value === 0
      ? selectOptions.value.map((item) => ({
          label: item.label,
          name: item.value,
        }))
      : selectOptions.value
          .filter((item) => model.value?.notificationTypes?.includes(item.value))
          .map((item) => ({ label: item.label, name: item.value })),
  );
  const options = [
    {
      label: "系统默认",
      value: 0,
    },
    {
      label: "自定义",
      value: 1,
    },
  ];

  // 当前节点的推送方式
  // const processNotifyMethods =
</script>
