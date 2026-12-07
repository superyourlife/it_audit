<template>
  <div ref="panelRef" class="kui-properties-panel-content">
    <kui-scrollbar>
      <div v-if="['NODE-MANUAL', 'NODE-DRAFT'].includes(type)" class="property-panel-header">
        <kui-space class="panel-type">
          <div
            :class="`panel-item ${formType === item.key ? 'is-active' : ''}`"
            @click="switchFormType(item.key)"
            v-for="item in formTypeList"
            :key="item.key"
          >
            {{ item.label }}
          </div>
        </kui-space>
      </div>
      <div v-if="formType === 'properties'" ref="formWrapperRef" class="formWrapper">
        <kui-form
          v-if="cellId"
          ref="formRef"
          class="kui-pd-properties-form"
          label-position="top"
          :form-height="formHeight"
          :model="model"
          :items="basicItems"
          :inline="false"
          variant="fill"
        >
          <template #name>
            <var-ref-input
              v-model="model.name"
              inputWidth="500px"
              v-bind="configDetailData"
              :showSys="false"
            />
          </template>
          <!-- 运行时回调接口 -->
          <template #biz_node_run_callback>
            <callback-item
              v-bind="getConfigByProp('manualNode.biz_node_run_callback')"
              v-model="model.biz_node_run_callback"
              v-model:type="model.biz_node_run_callback_type"
              title="运行时回调接口设置"
              :get-bean-list-param="{ type: 6 }"
            ></callback-item>
          </template>
          <template #callbackConfig>
            <CallbackItemManager
              :get-bean-list-param="{ type: 6 }"
              v-model="model.callbackConfig"
              :operationOpts="operationOpts"
              title="回调配置"
            />
          </template>
          <!-- 节点表单 -->
          <template #formkeydefinition>
            <form-select
              v-model="model.formkeydefinition"
              v-model:formName="model.formkeydefinitionName"
            />
          </template>
          <!-- 选择完成人 -->
          <template #custom_assign_type>
            <assignee
              :formId="model.formkeydefinition || ''"
              :custom_assign_type="model.custom_assign_type"
              :assigneeOrg="assigneeOrg"
              :assigneeFunction="assigneeFunction"
              :extend-user-selector-props="getConfigByProp('manualNode.assign_groups')"
              @set-assignee="setAssignee"
            />
          </template>
          <!-- 前置监听 -->
          <template #prelistener>
            <kui-select
              v-model="model.prelistener"
              :options="listenerList"
              filterable
              clearable
              value-key="beanId"
              label-key="beanName"
              @change="prelistenerChange"
            />
          </template>
          <!-- 后置监听 -->
          <template #postlistener>
            <kui-select
              v-model="model.postlistener"
              :options="listenerList"
              filterable
              clearable
              value-key="beanId"
              label-key="beanName"
              @change="postlistenerChange"
            />
          </template>
          <!-- 调用流程（子流程选择） -->
          <template #callactivitycalledelement>
            <sub-process-select
              v-model="model.callactivitycalledelement"
              @set-sub-process="setSubProcess"
            />
          </template>
          <!-- 边：跳转条件 -->
          <template #conditionSettings>
            <condition-jump
              :globalFormId="handleData.properties.defaultFormId"
              :conditionSettings="model.conditionSettings"
              @set-condition="setCondition"
            />
          </template>
          <!-- 超时 -->
          <template #timeouthandler>
            <timeout-handler
              :timeout="model.timeout"
              :duedatedefinition="model.duedatedefinition"
              :tasklisteners="model.tasklisteners"
              :urgentNotifyConfig="!!model.urgentNotifyConfig"
              @set-timeouthandler="setTimeouthandler"
            />
          </template>
          <!-- 流程实例名称规则 -->
          <template #proc_inst_name_settings>
            <process-name-generate v-model="model.proc_inst_name_settings"></process-name-generate>
          </template>
          <template #operations>
            <Operations
              v-model="operationsModel"
              :formId="model.formkeydefinition || ''"
              :draggable="true"
              :current-node-id="props.cellId"
              @confirm="() => confirmOperations(model)"
            />
          </template>
          <!-- 人工分支：可决策节点 -->
          <template #decideActId>
            <node-selector
              v-model="model.decideActId"
              type="previous"
              :current="props.cellId"
              :multiple="false"
              :include-type-list="['NODE-MANUAL']"
            />
          </template>
          <!-- 人工分支：选择默认走向 -->
          <template #defTgtActId>
            <node-selector
              v-model="model.defTgtActId"
              type="nextSibling"
              :current="props.cellId"
              :multiple="false"
            />
          </template>
          <!-- 消息中间捕获：消息引用 -->
          <template #messageref>
            <kui-select
              v-model="model.messageref"
              :options="messagedefinitions"
              clearable
              label-key="name"
              value-key="id"
            ></kui-select>
          </template>
        </kui-form>
        <kui-empty v-else image class="mt-200px" empty-text="暂无内容，选中节点或连线查看属性" />
      </div>
      <!-- 数据权限 -->
      <div v-if="formType === 'authority'" class="authority-wrapper">
        <kui-alert
          type="warning"
          :closable="false"
          v-if="!model.formkeydefinition && !handleData.properties.defaultFormId"
          class="workflow-alert"
          title="未配置表单标识，无法设置数据权限"
          show-icon
        />
        <template v-else>
          <div class="form-name">
            表单名称：<span v-tooltip="{ content: authorityFormName }">{{
              authorityFormName
            }}</span>
            <kui-popover :width="800" placement="left" popper-class="_authority_pop_">
              <form-detail
                :form-id="model.formkeydefinition || handleData.properties.defaultFormId"
                readonly
                :height="panelHeight"
              />
              <template #reference>
                <i class="kui-icon-info icon"></i>
              </template>
            </kui-popover>
          </div>

          <data-authority
            v-model="model.form_permissions"
            :formId="model.formkeydefinition || handleData.properties.defaultFormId"
          />
        </template>
      </div>
      <!--  -->
      <div v-if="formType === 'advanced'" class="formWrapper">
        <kui-form
          v-if="cellId"
          ref="formRef"
          class="kui-pd-properties-form"
          label-position="top"
          :form-height="formHeight"
          :model="model"
          :items="advancedItems"
          :inline="false"
          variant="fill"
        >
          <!-- 可修改完成人节点 -->
          <template #canModifyAssigneeTaskId>
            <node-selector
              v-model="model.canModifyAssigneeTaskId"
              type="next"
              :current="props.cellId"
              multiple
              :include-type-list="['NODE-MANUAL']"
            />
          </template>
          <template #notificationConfig>
            <NotificationConfig
              :formId="model.formkeydefinition || handleData.properties.defaultFormId"
              v-model="model.notificationConfig"
            />
          </template>
        </kui-form>
        <kui-empty v-else image class="mt-200px" empty-text="暂无内容，选中节点或连线查看属性" />
      </div>
    </kui-scrollbar>
  </div>
</template>

<script lang="ts" setup>
  import { onMounted, ref, reactive, watch, computed, getCurrentInstance, inject } from "vue";
  import { getItems } from "./propertyItems";
  import { FormDetail } from "/@/projects/admin-workflow-new/form-designer";
  import { VarRefInput } from "/@/projects/admin-workflow-new/flow-designer/components";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { isFunction } from "lodash-es";
  import { useOperations } from "./use-operations";
  import { Tooltip as vTooltip } from "@szkingdom.koca/ui";
  import { omit } from "lodash-es";
  import {
    FormSelect,
    Operations,
    CallbackItem,
    CallbackItemManager,
    ConditionJump,
    SubProcessSelect,
    Assignee,
    TimeoutHandler,
    ProcessNameGenerate,
    DataAuthority,
    NodeSelector,
    NotificationConfig,
  } from "./components";
  import { useFlowDesignerConfig } from "../config/FlowDesignerConfig";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import { useProcessVariables } from "./hooks/useProcessVariables";
  const emit = defineEmits(["update-by-props"]);
  const props = defineProps({
    cellId: {
      type: String,
      default: "",
    },
    bpNodeId: {
      type: String,
      default: "",
    },
    type: {
      type: String,
      required: true,
    },
    handleData: {
      type: Object,
      default: () => ({}),
    },
  });

  const { getConfigByProp } = useFlowDesignerConfig();
  const panelRef = ref(null);
  const panelHeight = ref("");
  const formTypeList = [
    { label: "基本信息", key: "properties" },
    { label: "数据权限", key: "authority" },
    { label: "高级", key: "advanced" },
  ];

  const { $http } = getCurrentInstance()?.proxy!;
  const formRef = ref();
  const formWrapperRef = ref();
  const formType = ref("properties");
  const formHeight = ref(0);

  const model = reactive<any>({
    biz_node_run_callback: "",
    biz_node_run_callback_type: "",
  });

  const assigneeOrg = ref([]);
  const assigneeFunction = ref([]);

  const selectedItem = ref();

  const flowStore = useAppFlowStoreWithOut();

  const FlowDesignerInstance = inject("FlowDesigner");

  const messagedefinitions = computed(() => props.handleData?.properties?.messagedefinitions ?? []);

  const formId = computed(
    () => model.formkeydefinition || props.handleData.properties.defaultFormId,
  );
  const { processVariables } = useProcessVariables(formId);

  const configDetailData = computed(() => ({
    processFormVars: processVariables.value.map((item) => ({
      label: item.itemName,
      value: item.id,
    })),
  }));

  const operationOpts = computed(() =>
    flowStore.getDictOpts("userTaskCallbackConfigOperationTypes"),
  );

  // 前置监听/后置监听
  const listenerList = ref([]);
  const authorityFormName = ref("");

  const findSelectedItem = (data) => {
    let findItem = null,
      i = 0;
    while (!findItem && i < data.length) {
      if (data[i].resourceId === props.bpNodeId) {
        findItem = data[i];
      } else if (data[i].childShapes && data[i].childShapes.length > 0) {
        findItem = findSelectedItem(data[i].childShapes);
      }
      i++;
    }
    return findItem;
  };

  const { operationsModel, initOperationsModel, confirmOperations } = useOperations();

  // 完成人数据改变
  const setAssignee = (type, value) => {
    model.custom_assign_type = type;
    if (type === "org") {
      model.assign_groups = value;
    }
    if (type === "function") {
      model.assign_functions = value;
    }
  };
  // 子流程选择
  const setSubProcess = () => {
    model.callactivitycalledelementtype = "id";
    model.callactivityinheritvariables = true;
    model.callactivityinheritbusinesskey = true;
  };

  const setCondition = (value) => {
    model.conditionSettings = value;
  };
  // 设置超时处理
  const setTimeouthandler = (value) => {
    // 适配后端数据
    model.timeout = "true";
    model.duedatedefinition = value.duedatedefinition;
    model.tasklisteners = value.tasklisteners;
    model.urgentNotifyConfig = value.urgentNotifyConfig;
  };

  // 切换tab
  const switchFormType = async (key: string) => {
    formType.value = key;
    if (key === "authority") {
      authorityFormName.value =
        model.formkeydefinitionName || props.handleData.properties.form_name;
    } else if (key === "advanced") {
    }
  };

  // 前置监听改变
  const prelistenerChange = (val) => {
    // 不存在则push
    const existPre =
      model.tasklisteners?.taskListeners?.filter(
        (item) => item.event === "create" && "delegateExpression" in item,
      ) || [];
    if (existPre.length === 0) {
      if (!val) return;
      model.tasklisteners.taskListeners.push({
        event: "create",
        delegateExpression: "${" + val + "}",
      });
      return;
    }
    // 存在则替换delegateExpression的值
    if (!val) {
      // 空值则去除过滤掉pre的数据
      const filterPre = model.tasklisteners?.taskListeners?.filter(
        (item) => !(item.event === "create" && "delegateExpression" in item),
      );
      model.tasklisteners.taskListeners = filterPre;
      return;
    }
    const newValue = model.tasklisteners.taskListeners.map((item) => {
      if (item.event === "create" && "delegateExpression" in item) {
        return {
          event: "create",
          delegateExpression: "${" + val + "}",
        };
      }
      return item;
    });
    model.tasklisteners.taskListeners = newValue;
  };
  // 后置监听改变
  const postlistenerChange = (val) => {
    const existPost =
      model.tasklisteners?.taskListeners?.filter(
        (item) => item.event === "complete" && "delegateExpression" in item,
      ) || [];
    if (existPost.length === 0) {
      if (!val) return;
      model.tasklisteners.taskListeners.push({
        event: "complete",
        delegateExpression: "${" + val + "}",
      });
      return;
    }
    if (!val) {
      const filterPost = model.tasklisteners?.taskListeners?.filter(
        (item) => !(item.event === "complete" && "delegateExpression" in item),
      );
      model.tasklisteners.taskListeners = filterPost;
      return;
    }
    const newValue = model.tasklisteners.taskListeners.map((item) => {
      if (item.event === "complete" && "delegateExpression" in item) {
        return {
          event: "complete",
          delegateExpression: "${" + val + "}",
        };
      }
      return item;
    });
    model.tasklisteners.taskListeners = newValue;
  };

  // 计算表单的items配置
  const items = computed(() => {
    let formItems = props.type ? getItems(props.type) : [];
    // 人工节点表单联动
    // 自动节点表单联动
    if (props.type === "NODE-AUTO") {
      if (!model.expressiontype) {
        // 实现类型：空
        formItems = formItems.filter(
          (item) =>
            item.prop !== "servicetaskexpression" &&
            item.prop !== "servicetaskclass" &&
            item.prop !== "servicetaskdelegateexpression",
        );
      } else if (model.expressiontype === "servicetaskexpression") {
        // 实现类型：表达式
        formItems = formItems.filter(
          (item) =>
            item.prop !== "servicetaskclass" && item.prop !== "servicetaskdelegateexpression",
        );
      } else if (model.expressiontype === "servicetaskclass") {
        // 实现类型：类名
        formItems = formItems.filter(
          (item) =>
            item.prop !== "servicetaskexpression" && item.prop !== "servicetaskdelegateexpression",
        );
      } else {
        // 实现类型：代理表达式
        formItems = formItems.filter(
          (item) => item.prop !== "servicetaskexpression" && item.prop !== "servicetaskclass",
        );
      }
    }
    formItems = formItems.filter((item) => {
      if (item.visible === undefined) return true;
      if (isFunction(item.visible)) {
        return item.visible(model);
      }
      return !!item.visible;
    });
    return formItems;
  });

  // 节点基本信息的选项
  const basicItems = computed(() =>
    items.value
      .filter((item) => item.tab === "basic" || !item.tab)
      .map((item) => omit(item, "tab")),
  );

  // 节点高级选项
  const advancedItems = computed(() =>
    items.value?.filter((item) => item.tab === "advanced").map?.((item) => omit(item, "tab") ?? []),
  );

  // 计算表单的分组fieldArr配置

  watch(
    model,
    (newValue: any) => {
      emit("update-by-props", props.cellId, newValue);
      assigneeOrg.value = newValue.assign_groups || [];
    },
    { deep: true },
  );

  watch(
    [() => props.cellId, () => props.type],
    (newValue: any) => {
      if (newValue[1]) {
        switchFormType("properties");
        // 清空原来model的字段
        Object.keys(model).forEach((item) => delete model[item]);
        if (newValue[1] === "GLOBAL") {
          // 选中画布的表单赋值
          Object.keys(props.handleData.properties).forEach((item) => {
            model[item] = props.handleData.properties[item];
          });
        } else {
          // 选中节点cell
          selectedItem.value = findSelectedItem(props.handleData.childShapes);
          // 表单赋值
          Object.keys(selectedItem.value?.properties).forEach((item) => {
            model[item] = selectedItem.value.properties[item];
            // 完成人数据
            if (item === "assign_groups") {
              assigneeOrg.value = selectedItem.value?.properties.assign_groups;
            }
            if (item === "assign_functions") {
              assigneeFunction.value = selectedItem.value?.properties.assign_functions;
            }
          });

          // 补充人工节点默认值， 避免数据污染
          switch (props.type) {
            case "NODE-DRAFT":
              if (selectedItem.value?.properties["extCfg"]?.additionalOps?.length) {
                model.rejectCanVeto = true;
              }
            case "NODE-MANUAL":
              if (!selectedItem.value?.properties["assign_functions"]) {
                assigneeFunction.value = [];
              }

              if (!selectedItem.value?.properties["bizNodeRunDefaultCallback"]) {
                model.bizNodeRunDefaultCallback = "";
              }

              if (!selectedItem.value?.properties["biz_node_run_callback_type"]) {
                model.biz_node_run_callback_type = "bean";
              }

              if (!model.repeatSkipStrategy) {
                model.repeatSkipStrategy = "noSkip";
              }

              initOperationsModel(selectedItem.value?.properties);
              // 初始化extCfg
              model.extCfg = model.extCfg || {};

              // 初始化 notifyConfig
              model.notificationConfig = model.notificationConfig || {};

              if (!model.tasklisteners) {
                model.tasklisteners = { taskListeners: [] };
              }
              break;
            case "BRANCH-MANUAL":
              if (selectedItem.value?.properties?.manualBranch) {
                // 人工分支
                model.decideActId = selectedItem.value?.properties.manualBranch.decideActId;
                model.defTgtActId = selectedItem.value?.properties.manualBranch.defTgtActId;
              }
              break;
          }
        }
      }
    },
    { immediate: true },
  );

  // 计算表单高度
  watch(
    formWrapperRef,
    (newValue: any) => {
      if (newValue) {
        formHeight.value = newValue.offsetHeight;
      }
    },
    { deep: true },
  );

  const queryBeanData = async () => {
    const res = await Promise.all(
      [1].map((type) => {
        return $http.get(apiList.beanQuery, { type });
      }),
    );
    // 前置监听/后置监听
    listenerList.value = res[0].data;
    // 启动回调接口
    // bizProcessStartCallbackList.value = res[1].data;
    // // 结束回调接口
    // bizProcessEndCallbackList.value = res[2].data;
    // // 运行时回调接口
    // biz_node_run_callbackList.value = res[3].data;
  };

  const resizeObserver = new ResizeObserver((entry) => {
    panelHeight.value = entry[0]?.contentRect.height + "px";
  });

  defineExpose({
    model,
  });

  async function initProcessRefVars() {
    // 初始化数据
    if (FlowDesignerInstance && FlowDesignerInstance?.store) {
      if (!FlowDesignerInstance?.store?.state?.isVarsInit) {
        await FlowDesignerInstance?.store?.mutations?.getSysVars();
      }
      // 不同节点的formId 不一致
      await FlowDesignerInstance?.store?.mutations?.getFormVars(model.formkeydefinition);
    }
  }

  onMounted(() => {
    queryBeanData();
    initProcessRefVars();
    resizeObserver.observe(panelRef.value!);
  });

  onUnmounted(() => {
    resizeObserver.disconnect();
  });
</script>
<style scoped lang="scss">
  .form-name {
    display: flex;
    align-items: center;
    white-space: nowrap;
    overflow: hidden;
    span {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
  .property-panel-header {
    padding: 12px 20px;
    border-bottom: 1px solid #e6e6e6;
  }

  .workflow-alert.kui-alert.el-alert {
    padding: 4px 8px;

    :deep(.el-alert__content) {
      line-height: 20px;
    }
  }

  .kui-properties-panel-content {
    height: 100%;
    padding-bottom: 12px;

    .el-breadcrumb {
      padding: 0 12px;
      height: 32px;
      line-height: 32px;

      ::v-deep(.el-breadcrumb__inner) {
        color: #555555;
        font-size: 14px;
      }
    }

    .kui-field .field-title-bar:before {
      display: none;
    }

    .panel-type {
      height: 40px;
      text-align: center;
      background-color: #edeff3;
      padding: 4px;
      border-radius: 5px;
      justify-content: space-evenly;
      width: 100%;

      .panel-item {
        cursor: pointer;
        font-size: 14px;
        color: #6c7481;
        border-radius: 4px;
        padding: 6px 10px;
      }

      .panel-item.is-active {
        font-weight: bold;
        background-color: #fff;
        color: rgba($color: #000000, $alpha: 0.8);
        box-shadow: 0px 1px 1px 0px rgba(0, 0, 0, 0.1);
      }
    }

    .formWrapper {
      height: calc(100% - 93px);
      padding: 0 20px;
      --kui-input-default-width: 100%;

      :deep(.kui-form-item__label_inner) {
        color: #303030;
        font-weight: bold;
        font-size: 12px;
      }

      :deep(.kui-input-default-class.kui-cmp--variant-fill) {
        --el-input-bg-color: #edeff3;
        --el-fill-color-dark: #edeff3;
        .el-input {
          --el-input-bg-color: #edeff3;
        }
      }
    }

    .kui-pd-properties-form {
      margin-top: 12px;

      // padding: 0 12px;
      // ::v-deep(.el-scrollbar__view) {
      //   padding: 8px 12px;
      // }

      .kui-field > .field-header {
        border-bottom: none;
        border-top: 1px solid var(--kui-color-gray-l3);
      }

      ::v-deep(.kui-field .field-wrap .field-body) {
        // padding: 0 0;
        .el-form-item {
          margin-right: 0;
        }

        .el-form-item__label {
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          color: #7888a0;
          font-size: 12px;
          font-weight: 400;
        }

        .el-form-item__content {
          width: 192px;
        }
      }
    }

    .authority-wrapper {
      padding: 20px;
      height: 34px;
      line-height: 34px;

      .icon {
        margin-left: 10px;
        color: #a0abbc;
        cursor: pointer;
      }
    }
  }
</style>

<style lang="scss">
  ._authority_pop_.kui-popper.el-popper {
    margin-top: 25px !important;
  }
</style>
