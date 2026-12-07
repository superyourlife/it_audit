<template>
  <div class="w-80% h-full bg-white process-properties">
    <kui-form
      label-position="left"
      :field-arr="fieldArr"
      label-width="160px"
      :input-width="700"
      :model="model"
      :inline="false"
      :items="items"
      show-anchor
      :form-height="formHeight"
    >
      <!-- 标识 -->
      <template #process_id>
        <label>{{ model.process_id }}</label>
      </template>
      <!-- 可发起人 -->
      <template #processSolutionUserLinkValue>
        <user-selector
          v-model="model.processSolutionUserLinkValue"
          v-bind="getConfigByProp('global.processSolutionUserLinkValue')"
        ></user-selector>
      </template>
      <!-- 启动时回调接口 -->
      <template #bizProcessStartCallback>
        <callback-item
          v-bind="getConfigByProp('global.bizProcessStartCallback')"
          v-model="model.bizProcessStartCallback"
          v-model:type="model.bizProcessStartCallbackType"
          title="启动回调接口设置"
          variant="default"
          :get-bean-list-param="{ type: 4 }"
        ></callback-item>
      </template>
      <!-- 结束时回调接口 -->
      <template #bizProcessEndCallback>
        <callback-item
          v-bind="getConfigByProp('global.bizProcessEndCallback')"
          v-model="model.bizProcessEndCallback"
          v-model:type="model.bizProcessEndCallbackType"
          variant="default"
          title="结束回调接口设置"
          :get-bean-list-param="{ type: 5 }"
        ></callback-item>
      </template>
      <!-- 运行时回调接口 -->
      <template #biz_node_run_callback>
        <callback-item
          v-bind="getConfigByProp('global.biz_node_run_callback')"
          v-model="model.biz_node_run_callback"
          v-model:type="model.biz_node_run_callback_type"
          variant="default"
          title="运行时回调接口设置"
          :get-bean-list-param="{ type: 6 }"
        ></callback-item>
      </template>
      <!-- 默认运行时回调接口 -->
      <template #bizNodeRunDefaultCallback>
        <callback-item
          v-bind="getConfigByProp('global.bizNodeRunDefaultCallback')"
          v-model="model.bizNodeRunDefaultCallback"
          v-model:type="model.bizNodeRunDefaultCallbackType"
          title="默认运行时回调接口设置"
          variant="default"
          :get-bean-list-param="{ type: 6 }"
        ></callback-item>
      </template>
      <!-- 草稿操作相关回调配置 -->
      <template #draftSaveCallbackConfig>
        <callback-item
          v-bind="getConfigByProp('global.draftSaveCallbackConfig')"
          v-model="model.draftSaveCallbackConfig"
          v-model:type="model.draftSaveCallbackConfigType"
          title="草稿暂存时回调接口设置"
          variant="default"
          :get-bean-list-param="{ type: 7 }"
        ></callback-item>
      </template>
      <template #draftDelCallbackConfig>
        <callback-item
          v-bind="getConfigByProp('global.draftDelCallbackConfig')"
          v-model="model.draftDelCallbackConfig"
          v-model:type="model.draftDelCallbackConfigType"
          title="删除草稿时回调接口设置"
          variant="default"
          :get-bean-list-param="{ type: 7 }"
        ></callback-item>
      </template>
      <!-- 全局表单 -->
      <template #defaultFormId>
        <form-select v-model="model.defaultFormId" v-model:form-name="model.form_name" />
      </template>
      <!-- 流程实例名称规则 -->
      <template #proc_inst_name_settings>
        <process-name-generate-rule
          v-model="model.proc_inst_name_settings"
          :process-variables="processVariables"
          variant="default"
        ></process-name-generate-rule>
      </template>
      <!-- 流水号生成策略 -->
      <template #processInstanceIdGenerateStragy>
        <div style="margin-left: -160px">
          <process-id-generate-rule
            v-model="model.processInstanceIdGenerateStragy"
            :form-props="{ labelWidth: '160px', inputWidth: '476px' }"
          ></process-id-generate-rule>
        </div>
      </template>
      <!-- 选择特权人 -->
      <template #privilegeUser>
        <user-selector v-model="model.privilegeUser"></user-selector>
      </template>
      <!-- 通知配置 -->
      <template #notificationConfig_label></template>
      <template #notificationConfig>
        <div style="margin-left: -160px">
          <notify-config
            v-model="model.notificationConfig"
            :form-props="{ labelWidth: '160px' }"
          ></notify-config>
        </div>
      </template>
      <!-- 扩展属性 -->
      <template #messagedefinitions>
        <message-definition
          v-model="model.messagedefinitions"
          :form-props="{ labelWidth: '160px' }"
        ></message-definition>
      </template>
    </kui-form>
    <!-- <kui-scrollbar>
      
    </kui-scrollbar> -->
  </div>
</template>

<script lang="ts" setup>
  import { reactive } from "vue";
  import { cloneDeep } from "lodash-es";
  import { getItems } from "../propertyItems";
  import {
    FormSelect,
    CallbackItem,
    ProcessIdGenerateRule,
    ProcessNameGenerateRule,
    NotifyConfig,
    MessageDefinition,
  } from "./index.ts";

  import UserSelector from "./user-selector";
  import { useFlowDesignerConfig } from "../../config/FlowDesignerConfig";
  import { useProcessVariables } from "../hooks/useProcessVariables";
  const { getConfigByProp } = useFlowDesignerConfig();

  const defaultModel = {
    bizProcessStartCallback: "",
    bizProcessStartCallbackType: "",
    bizProcessEndCallback: "",
    bizProcessEndCallbackType: "",
    bizNodeRunDefaultCallback: "",
    bizNodeRunDefaultCallbackType: "",
    draftSaveCallbackConfig: "",
    draftSaveCallbackConfigType: "",
    draftDelCallbackConfig: "",
    draftDelCallbackConfigType: "",
    processSolutionUserLinkValue: [],
    completeFirstUserTask: true,
    notificationConfig: {
      enabled: false,
      notificationTypes: [],
    },
    repeatSkipStrategy: "after",
  };

  const model = reactive<any>(cloneDeep(defaultModel));

  const formId = computed(() => model.defaultFormId);
  const { processVariables } = useProcessVariables(formId);

  const props = defineProps({
    properties: {
      type: Object,
      default: () => ({}),
    },
    visible: {
      type: Boolean,
      default: false,
    },
    process_id: {
      type: String,
      default: "",
    },
  });
  const fieldArr = [
    {
      title: "基础信息",
      propArr: ["process_id", "name", "processSolutionUserLinkValue"],
    },
    {
      title: "推送设置",
      propArr: ["notificationConfig"],
    },
    {
      title: "流水号策略",
      propArr: ["processInstanceIdGenerateStragy"],
    },
    {
      title: "流程处理",
      propArr: [
        "repeatSkipStrategy",
        "completeFirstUserTask",
        "defaultFormId",
        "customizeHandler",
        "proc_inst_name_settings",
        "bizProcessStartCallback",
        "bizProcessEndCallback",
        "bizNodeRunDefaultCallback",
        "draftSaveCallbackConfig",
        "draftDelCallbackConfig",
      ],
    },
    {
      title: "节点操作别名设置",
      propArr: [
        "completeAlias",
        "vetoAlias",
        "ccAlias",
        "assistAlias",
        "rejectAlias",
        "handoverAlias",
        "rollbackAlias",
        "revokeAlias",
        "beforeAddSignAlias",
        "freeFlowAlias",
      ],
    },
    {
      title: "流程特权人",
      propArr: ["privilegeUser"],
    },
    {
      title: "扩展属性",
      propArr: ["messagedefinitions"],
    },
  ];

  const formHeight = document.documentElement.clientHeight - 170;

  const emit = defineEmits(["update-by-props"]);

  const items = getItems();
  watch(
    () => props.properties,
    () => {
      Object.keys(props.properties).forEach((item) => {
        if (item === "callbackConfig") {
          const value = props.properties[item];
          if (value && value.length > 0) {
            const draftSaveCallbackConfig = value.find((item) => item.operation === "saveDraft");
            if (draftSaveCallbackConfig) {
              model.draftSaveCallbackConfig = draftSaveCallbackConfig.config;
              model.draftSaveCallbackConfigType = draftSaveCallbackConfig.type;
            }
            const draftDelCallbackConfig = value.find((item) => item.operation === "deleteDraft");
            if (draftDelCallbackConfig) {
              model.draftDelCallbackConfig = draftDelCallbackConfig.config;
              model.draftDelCallbackConfigType = draftDelCallbackConfig.type;
            }
          }
        } else {
          model[item] = props.properties[item];
        }
      });
    },
  );

  watch(
    () => model.defaultFormId,
    () => {
      // 更新默认表单， 流程节点需要使用改值
      emit("update-by-props", "defaultFormId", model.defaultFormId);
    },
  );

  watch(
    () => model.messagedefinitions,
    (val) => {
      emit("update-by-props", "messagedefinitions", val || []);
    },
  );

  defineExpose({
    model,
  });
</script>

<style lang="scss" scoped>
  .process-properties {
    height: calc(100vh - 90px);
    max-width: 1200px;
    margin: 20px auto auto auto;
    background: #fff;
    padding: 40px;
    overflow: hidden;
    :deep(.kui-field .field-body) {
      padding-left: 16px;
    }
  }
</style>
