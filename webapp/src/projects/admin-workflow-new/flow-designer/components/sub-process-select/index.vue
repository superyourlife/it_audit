<template>
  <kui-select
    v-model="model"
    value-key="processDefinitionId"
    label-key="solutionName"
    style="width: 100%"
    :options="options"
    filterable
  />
</template>
<script lang="ts" setup>
  import { getCurrentInstance, onMounted, ref, computed } from "vue";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  const emit = defineEmits(["set-sub-process", "update:modelValue"]);
  const props = defineProps({
    modelValue: {
      type: String,
      default: "",
    },
  });

  const { proxy } = getCurrentInstance()!;
  const options = ref<any[]>([]);

  const model = computed({
    get() {
      return props.modelValue;
    },
    set(value) {
      emit("update:modelValue", value);
      emit("set-sub-process");
    },
  });

  // 获取全部已经发布的配置方案
  const queryList = async () => {
    const res: any = await (proxy as any)?.$http.post(ApiList.proSolutionPage, {
      status: 1, // 已经发布
      pageSize: 0, // 获取全部
      pageNum: 1,
    });
    options.value = res.data;
  };

  onMounted(() => {
    queryList();
  });
</script>

<style lang="scss" scoped></style>
