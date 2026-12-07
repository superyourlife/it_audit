<!--
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-06-24 17:28:38
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-08-02 17:46:15
 * @Description: 
 * @FilePath: /web/src/projects/admin-workflow-new/workflow-base/components/FlowForm.vue
-->
<template>
  <form-detail ref="formDetailRef" v-bind="formProps" />
</template>

<script lang="ts" setup>
import { FormDetail } from "/@/projects/admin-workflow-new/form-designer";
import { useQueryData } from "../../views/run-management/hooks/useQueryData";
import ApiList from "/@/projects/admin-workflow-new/url.config";

const props = defineProps<{
  isMobile: boolean;
  formReadOnly: boolean;
}>();
const { formId, solutionKey, activityId, processInstanceId, id, draftId } =
  useQueryData();
const { $http } = getCurrentInstance()?.proxy!;

const formDetailRef = ref(null);

const formProps: any = reactive({
  isMobile: props.isMobile,
  formReadOnly: props.formReadOnly,
});

async function getFormInfo() {
  let url = "",
    params: any = {};
  if (id.value) {
    // 我的待办里的表单详情
    url = ApiList.taskFormDetail;
    params = {
      taskId: id.value,
    };
    formProps.formReadOnly = false;

    // 待办的附件查询 TODO
  } else if (processInstanceId.value) {
    // 我的发起/抄送里的表单详情
    url = ApiList.processInstanceDetail;
    params = {
      processInstanceId: processInstanceId.value,
    };
    formProps.formReadOnly = false;
    if (activityId.value) {
      // 已办里的表单详情
      params.activityId = activityId.value;
      formProps.formReadOnly = true;
    }
  } else {
    // 发起流程的表单详情
    url = ApiList.processFormDetail;
    params = {
      processDefinitionKey: solutionKey.value,
    };
    formProps.formReadOnly = false;
  }
  const { data } = await $http.get(url, params);
  formProps.formInfo = data;
  formProps.formDatas = data.formDatas;
  formProps.formId = data.formId;
  if (draftId.value) {
    // 草稿箱的表单详情
    const draftUrl = ApiList.draftDetail;
    const { data } = await $http.get(draftUrl, { draftId: draftId.value });
    formProps.formDatas = data.formDatas;
  }
}

onMounted(async () => {
  if (!formId.value) {
    await getFormInfo();
  } else {
    formProps.formId = formId.value;
    formProps.readonly = true;
    formProps.readonly = false;
    formProps.formReadOnly = false;
  }
});

async function getData() {
  return await formDetailRef.value?.getData();
}

defineExpose({
  getData,
});
</script>
