<template>
  <div class="graph-pannel">
    <PannelHeader
      :showPublish="showPropertiesPanel"
      :tabs="showPropertiesPanel ? ['graph', 'properties'] : []"
      :name="name"
      @save="saveSolution"
      @publish="handlePublish"
      :activeTab="activeTab"
      @togglePanel="toggleTab"
    />
    <div class="graph_wrapper" v-show="activeTab === 'graph'">
      <div class="main-content">
        <kui-process-designer
          ref="processRef"
          :readonly="readonly"
          :showToolbar="!readonly"
          :showFooter="true"
          :show-stencil="showStencil"
          :quick-add="true"
          :data="graphData"
          @cell-selected="setSelectedItem"
          @node-dropped="nodeDropped"
          @node:moved="nodeMoved"
          @lane-dropped="laneDropped"
          @edge-connected="edgeConnected"
          @cell-removed="cellRemoved"
          @node-mouseenter="nodeMouseenter"
          @pasted="pasted"
          @copied="copied"
          @blank-click="blankClick"
          :grid="{
            visible: true, // 渲染网格背景,
          }"
          :layoutConfig="{ begin: [400, 200] }"
          :resizable="true"
        />
        <TemplateSelect
          v-if="showPropertiesPanel"
          v-model="tSelectVisible"
          :query-url="ApiList.queryProcessTemplate"
          @select="templateSelectChange"
        />
      </div>
      <!-- 此处用v-show减少【流程图】与流程属性切换重复渲染问题 -->
      <div
        v-if="showPropertiesPanel"
        :class="`kui-properties-panel ${showPropPane ? 'is-open' : ''}`"
      >
        <kui-tooltip content="展开/收起节点属性面板" placement="left">
          <div class="switch" @click="switchPanel">
            <span :class="`kui-icon-d-arrow-${showPropPane ? 'right' : 'left'}`"></span>
          </div>
        </kui-tooltip>
        <!-- 节点属性面板 -->
        <properties-panel
          v-if="showPropPane"
          :cellId="selectedCellId"
          :bpNodeId="selectedBpNodeId"
          :type="selectedCellType"
          :handleData="handleData"
          @update-by-props="updateByProps"
        />
      </div>

      <!-- 活动调用hover弹窗 -->
      <kui-popover
        ref="popoverRef"
        popper-class="sub-popover-wrapper"
        :width="424"
        :virtual-ref="subProcessVirtualRef"
        placement="right"
        trigger="hover"
        virtual-triggering
        :teleported="false"
      >
        <kui-process-designer
          ref="subProcessRef"
          v-loading="subGraphLoading"
          :width="400"
          :height="400"
          :grid="{
            visible: false,
          }"
          :background="{ color: 'rgba(255, 255, 255, 0.5)' }"
          :readonly="true"
          :show-stencil="false"
          fit
          :data="subGraphData"
        />
      </kui-popover>
    </div>
    <div>
      <!-- 流程属性面板 -->
      <ProcessProperties
        ref="processPropsPanelRef"
        v-if="showPropertiesPanel"
        v-show="activeTab === 'properties'"
        :properties="handleData.properties"
        :process_id="data.key"
        @update-by-props="updateGlobalProps"
      />
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { getCurrentInstance, onMounted, ref, reactive, provide } from "vue";
  import ProcessProperties from "./components/ProcessProperties.vue";
  import PannelHeader from "./components/PannelHeader.vue";
  import PropertiesPanel from "./PropertiesPanel.vue";
  import TemplateSelect from "./components/template-select/index.vue";
  import { KuiProcessDesigner } from "@szkingdom.koca.pro/process-designer";
  import "@szkingdom.koca.pro/process-designer/dist/es/style.css";
  import ApiList from "/@/projects/admin-workflow-new/url.config";
  import { useGraph } from "./use-graph";
  import { useAppFlowStoreWithOut } from "/@/projects/admin-workflow-new/store/flow";
  import createFlowStore from "/@/projects/admin-workflow-new/flow-designer/store/index.ts";
  import { FLOW_GLOBAL_PROPS_KEY } from "./consts";
  import { usePublish } from "./use-publish";
  // const ProcessProperties = defineAsyncComponent(
  //   () => import("./components/ProcessProperties.vue"),
  // );

  const props = defineProps({
    queryUrl: {
      type: String,
      default: "",
    },
    saveUrl: {
      type: String,
      default: "",
    },
    publishUrl: {
      type: String,
      default: "",
    },
    name: {
      type: String,
      default: "",
    },
    solutionId: {
      type: String,
      default: "",
    },
    showStencil: {
      type: Boolean,
      default: true,
    },
    // false为可编辑
    readonly: {
      type: Boolean,
      default: false,
    },
    // 整个属性面板不展示，展开折叠按钮也没有
    showPropertiesPanel: {
      type: Boolean,
      default: true,
    },
    showTemplateSelect: {
      type: Boolean,
      default: true,
    },
  });

  const activeTab = ref("graph");

  const popoverRef = ref();

  // 属性面板展开/折叠
  const showPropPane = ref(true);

  // 流程图实例请求来的数据
  const data = ref<any>({});

  const FlowDesignerInstance = getCurrentInstance()!;

  const { $http } = FlowDesignerInstance?.proxy!;

  // 整个流程组件+属性处理完的数据(用于save接口)
  const handleData = reactive<any>({
    resourceId: "",
    properties: {},
  });

  const flowStore = createFlowStore();
  FlowDesignerInstance.store = flowStore;
  FlowDesignerInstance.PROCESS_DESIGNER_INSTANCE_ID = "flowDesignerInstanceId";

  defineExpose({
    PROCESS_DESIGNER_INSTANCE_ID: "flowDesignerInstanceId",
    context: FlowDesignerInstance,
  });

  provide(FLOW_GLOBAL_PROPS_KEY, handleData);

  const {
    subProcessRef,
    subProcessVirtualRef,
    subGraphLoading,
    subGraphData,
    graphData,
    nodeMouseenter,
    processRef,
    nodeDropped,
    nodeMoved,
    pasted,
    laneDropped,
    edgeConnected,
    cellRemoved,
    initHandleData,
    selectedCellType,
    tSelectVisible,
    setSelectedItem,
    selectedCellId,
    selectedBpNodeId,
    blankClick,
    copied,
  } = useGraph(props, handleData);

  const { saveSolution, handlePublish, processPropsPanelRef } = usePublish(
    props,
    handleData,
    data,
    processRef,
  );

  const toggleTab = (e) => {
    activeTab.value = e;
  };

  /**
   *  properties panel 属性板的值变化 更新handleData
   */
  const updateByProps = (id: string, model: any) => {
    let getCell = processRef.value.getGraph().getCellById(id);
    // 新增的节点cell中id没有sid-，但是childShapes中对应的有sid,导致getCell为空，所以把sid-去掉再查找cell
    if (!getCell) {
      const originalId = id.split("sid-")[1];
      getCell = processRef.value.getGraph().getCellById(originalId);
    }

    if (selectedCellType.value === "EDGE") {
      // 边的label实时更新
      getCell.setLabels({
        attrs: {
          text: { text: model.name, fontSize: 12, fill: "#333" },
          rect: {
            ref: "text",
            fill: "#e8f1fc",
            rx: 3,
            ry: 3,
            refWidth: 1,
            refHeight: 1,
            refX: 0,
            refY: 0,
          },
        },
      });
    } else {
      // 节点的label实时更新
      getCell.setData({ label: model.name });
      // 如果是泳道
      if (
        ["LANE", "EVENT-MESSAGE-CATCH", "EVENT-TIMER-CATCH"].includes(selectedCellType.value) ||
        selectedCellType.value.startsWith("BRANCH") ||
        selectedCellType.value.startsWith("NODE")
      ) {
        getCell.setAttrs({ "name-text": { text: model.name } });
      } else if (selectedCellType.value === "START" || selectedCellType.value === "END") {
        // 如果是开始或结束节点
        getCell.setAttrs({ label: { text: model.name } });
      }
    }

    // 修改cell表单
    const cellIndex = handleData.childShapes.findIndex(
      (item: any) => item.properties.diagram.id === getCell.id,
    );
    if (cellIndex !== -1) {
      handleData.childShapes[cellIndex].resourceId = model.overrideid;
      const item = handleData.childShapes[cellIndex];
      handleData.childShapes[cellIndex].properties = {
        ...item.properties,
        ...model,
        // diagram: {
        //   ...item.properties.diagram,
        //   data: {
        //     ...(item.properties.diagram.data || {}),
        //     label: model.name,
        //   },
        // },
      };
    }

    // 更新了overrideid后，需同步流程图中的bpnodeid
    if (model.overrideid !== getCell.data.bpnodeid) {
      getCell.setData({ bpnodeid: model.overrideid });
      model.diagram.data = {
        ...(model.diagram.data || {}),
        bpnodeid: model.overrideid,
      };
    }
  };

  watch(
    () => handleData.properties?.defaultFormId,
    (val) => {
      flowStore?.mutations?.setGlobalFormId(val);
    },
    {
      immediate: true,
    },
  );

  // 部分需要在流程设计时使用的全局属性：defaultFormId，及时更新, 其余数据在保存时同步
  const updateGlobalProps = (key, value) => {
    handleData.properties[key] = value;
  };

  const templateSelectChange = (modelJson) => {
    processRef.value.getGraph().clearCells();
    initHandleData(modelJson, true);
  };

  // 收起、展开属性板
  const switchPanel = () => {
    showPropPane.value = !showPropPane.value;
  };

  // 请求某个实例流程图数据
  const queryDetail = async () => {
    if (!props.queryUrl) return;
    const { data: resData } = await $http.get(props.queryUrl);
    data.value = resData || {};
    // 先保存画布流程图，之后才能修改属性板
    initHandleData(data.value, false);
  };

  onMounted(async () => {
    await queryDetail();
    await useAppFlowStoreWithOut().initNotifyChannelList();
    await useAppFlowStoreWithOut().initNotifyNodeBizTypeList();
  });

  provide("PROCESS_REF", processRef);
</script>

<style lang="scss" scoped>
  .graph_wrapper {
    display: flex;
    position: relative;

    .main-content {
      flex: 1;
      width: calc(100% - 300px);
      position: relative;
      :deep(.kui-pd-toolbar-wrapper) {
        left: 120px;
        transform: none;
      }
    }
  }

  .graph-pannel .pannel-header {
    height: 48px;
    line-height: 48px;
    background-image: none;
    background-color: #fff;
    position: relative;
    display: flex;
    justify-content: space-between;
    box-shadow: 0px 3px 4px -3px rgba(0, 0, 0, 0.15);
    z-index: 100;
    align-items: center;
  }

  .kui-properties-panel.is-open {
    width: 300px;
  }

  .kui-properties-panel {
    height: calc(100vh - 48px);
    background: #ffffff;
    box-shadow: -1px 0px 3px -1px var(--kui-color-secondary-l3);
    transition: width 0.1s ease-in-out;

    .switch {
      width: 14px;
      position: absolute;
      top: 50%;
      right: 4px;
      height: 50px;
      background: #fff;
      border-radius: 7px;
      position: absolute;
      transform: translate(0, -50%);
      text-align: center;
      line-height: 54px;
      color: rgba(0, 0, 0, 0.6);
      box-shadow:
        0 6px 20px #19191a0f,
        0 2px 12px #19191a0a;
      cursor: pointer;

      &:hover {
        background: var(--kui-color-secondary-l4);
      }
    }

    &.is-open .switch {
      right: 304px;
    }
  }

  .submit-btn {
    text-align: right;
  }

  .back-icon {
    cursor: pointer;
  }

  .title {
    font-weight: bold;
    margin-left: 10px;
  }

  .sub-popover-wrapper {
    background: rgba(255, 255, 255, 0.9) !important;
    border-radius: 10px !important;
    box-shadow:
      0px 5px 12px -3px rgba(0, 0, 0, 0.15),
      0px 1px 3px 0px rgba(255, 255, 255, 0.6) inset,
      0px -1px 3px 0px rgba(255, 255, 255, 0.6) inset !important;

    .el-popper__arrow:before {
      width: 20px;
      height: 20px;
    }

    &[data-popper-placement^="right"] > .el-popper__arrow {
      left: 0 !important;
    }

    &[data-popper-placement^="left"] > .el-popper__arrow {
      right: -10px !important;
    }

    #kui-pd-container {
      border: none;
    }
  }
  .publish-confirm-dialog {
    .el-dialog__header {
      background: #fff;
    }
    .el-message-box__container {
      font-size: 14px;
    }
    .publish-title {
      font-size: 16px;
      margin-bottom: 16px;
    }
  }
</style>
