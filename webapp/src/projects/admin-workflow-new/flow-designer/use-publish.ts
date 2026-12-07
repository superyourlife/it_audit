import { omit, pick } from "lodash-es";
import { useRouter } from "vue-router";
import { ElCheckbox } from "element-plus";
import { bpmnShapeCompatibleData } from "../config/FlowDesignerConfig";
import { transArrRelations } from "./use-graph";
import ApiList from "/@/projects/admin-workflow-new/url.config";

export const usePublish = (props, handleData, data, processRef) => {
  const publishConfirmDgVisible = ref(false);
  const setVersionMain = ref(false);

  // 流程属性面板
  const processPropsPanelRef = ref();

  const FlowDesignerInstance = getCurrentInstance()!;

  const router = useRouter();

  const { query } = router.currentRoute.value;

  provide("FlowDesigner", FlowDesignerInstance);

  const { $http, $messageBox, $confirm, $message } = FlowDesignerInstance?.proxy!;

  function repairSid(str) {
    return str.startsWith("sid-") ? str : `sid-${str}`;
  }

  const getBpNodeIdByCellId = (cellId) => {
    return processRef.value.getGraph().getCellById(cellId)?.getData()?.bpnodeid;
  };

  function handleDealShapeProperties(properties, stencilId) {
    delete properties[
      properties.custom_assign_type === "function" ? "assign_groups" : "assign_functions"
    ];
    if (properties.decideActId) {
      // 人工分支
      properties.manualBranch = pick(properties, ["decideActId", "defTgtActId"]);
      delete properties.decideActId;
      delete properties.defTgtActId;
    }
    if (stencilId === "DraftUserTask") {
      if (properties.rejectCanVeto !== false) {
        // 起草节点
        properties.extCfg = {
          additionalOps: [
            { type: "veto", alias: "", defMsg: "", msgOp: "required", order: 1, label: "废弃" },
          ],
        };
      } else {
        properties.extCfg = { additionalOps: [] };
      }
    }

    delete properties.rejectCanVeto;
    return properties;
  }

  // 保存流程属性

  const saveProcessProperties = () => {
    const model = processPropsPanelRef.value?.model;
    const global_props = {};

    // model 数据预处理
    if (model.draftSaveCallbackConfig || model.draftDelCallbackConfig) {
      const callbackConfig: any[] = [];
      if (model.draftSaveCallbackConfig) {
        callbackConfig.push({
          operation: "saveDraft",
          type: model.draftSaveCallbackConfigType,
          config: model.draftSaveCallbackConfig,
        });
        delete model.draftSaveCallbackConfig;
        delete model.draftSaveCallbackConfigType;
      }
      if (model.draftDelCallbackConfig) {
        callbackConfig.push({
          operation: "deleteDraft",
          type: model.draftDelCallbackConfigType,
          config: model.draftDelCallbackConfig,
        });
        delete model.draftDelCallbackConfig;
        delete model.draftDelCallbackConfigType;
      }
      model.callbackConfig = callbackConfig;
    }

    Object.keys(model).forEach((item) => {
      // dataproperties是适配后端生成的数组，并非表单项，除了name和process_id每个表单项都在dataproperties中生成一项
      if (item === "name" || item === "process_id" || item === "dataproperties") return;
      const type =
        item === "insertBizIndexData" || item === "completeFirstUserTask" ? "boolean" : "string";
      let dataproperty_value = model[item];
      if (
        [
          "bizProcessStartCallback",
          "bizProcessEndCallback",
          "bizNodeRunDefaultCallback",
          "privilegeUser",
          "proc_inst_name_settings",
          "processInstanceIdGenerateStragy",
          "notificationConfig",
          "callbackConfig",
        ].includes(item) &&
        typeof dataproperty_value !== "string"
      ) {
        dataproperty_value = JSON.stringify(model[item]);
      }
      global_props[item] = {
        dataproperty_type: type,
        dataproperty_id: item,
        dataproperty_name: item,
        dataproperty_value,
      };
    });
    // 修改画布表单
    const properties = {
      ...model,
      dataproperties: {
        items: Object.keys(global_props).map((item) => global_props[item]),
      },
    };

    handleData.properties = properties;
  };

  /**
   * 保存cell: 位置信息等信息可能变化
   */
  const saveHandleData = () => {
    // 展示流程属性时保存流程面板内容
    processPropsPanelRef.value && saveProcessProperties();
    const getGraphJson = processRef.value.getGraph().toJSON().cells;
    if (!getGraphJson?.length) {
      delete handleData.childShapes;
      return;
    }
    // 用于提交的图形数据Map
    const submitDataShapeMap = new Map();
    // 画布的图形数据Map
    const fillShapesMap = (childShapes) => {
      (childShapes ?? []).forEach((shape) => {
        // 使用graph node的ID作为唯一标识
        submitDataShapeMap.set(shape.properties.diagram.id, shape);
        if (shape.childShapes) {
          fillShapesMap(shape.childShapes);
        }
      });
    };
    fillShapesMap(handleData.childShapes);
    // getGraphJson.forEach((cell) => graphDataShapeMap.set(cell.data.bpnodeid, cell));
    const childShapes = getGraphJson.map((cellObj: any) => {
      // handleData 的数据
      const submitDataShape = submitDataShapeMap.get(cellObj.id);

      const outInRelations = {};
      // 此处兼容处理outgoing 与 target 都为 表示 target
      if (cellObj.shape === "edge") {
        outInRelations.outgoing = [{ resourceId: getBpNodeIdByCellId(cellObj.target.cell) }];
        outInRelations.target = {
          resourceId: getBpNodeIdByCellId(cellObj.target.cell),
        };
      } else {
        // 节点的target  为 线
        // 当节点是node 时， 从edge中获取起点为本节点的边，id作为本节点的outgoing
        const getOutId = getGraphJson
          .filter((cell: any) => cell.shape === "edge" && cell.source?.cell === cellObj.id)
          .map((item1: any) => ({
            resourceId: repairSid(item1.data.bpnodeid),
          }));
        outInRelations.outgoing = cellObj.data?.type === "END" ? [] : getOutId;
      }
      const newProperties = handleDealShapeProperties(
        submitDataShape.properties,
        submitDataShape.stencil.id,
      );
      return {
        ...submitDataShape,
        resourceId: submitDataShape.properties.overrideid,
        properties: {
          ...newProperties,
          NODE_TYPE: cellObj.data?.type,
          diagram: {
            ...omit(submitDataShape.properties.diagram, ["data"]),
            data: {
              ...pick(cellObj.data || {}, ["direction", "order"]),
              bpnodeid: submitDataShape.properties.overrideid,
            },
            ...pick(cellObj, [
              "size",
              "source",
              "target",
              "vertices",
              "children",
              "parent",
              "shape",
            ]), // 一键排版后重新取节点的source和target
            position:
              cellObj.shape === "edge" ? null : { x: cellObj.position.x, y: cellObj.position.y },
          },
        },
        // 下面几个字段为了兼容后端bpmn模型数据，前端没用
        ...outInRelations,
        ...bpmnShapeCompatibleData,
      };
    });
    handleData.childShapes = transArrRelations(
      childShapes,
      handleData.properties?.process_id,
      processRef,
    );
  };

  // 保存提交实例数据
  const saveSolution = async (showMsg = true) => {
    saveHandleData();
    const { version } = query;
    const params = {
      description: data.value.description,
      json_xml: JSON.stringify(handleData),
      name: handleData.properties.name,
      svg_xml: "",
    };
    await $http.put(props.saveUrl, params);
    showMsg && $message({ message: "保存成功！", type: "success" });
    if (window.opener && window.opener["__refreshPageList_config"]) {
      window.opener.__refreshPageList_config();
    }
    if (version) {
      // 当前非草稿状态
      $confirm("已生成新的草稿，是否前往编辑？", "提示", {
        confirmButtonText: "前往操作",
        cancelButtonText: "停留在当前版本",
        type: "warning",
      })
        .then(() => {
          router.push({
            path: router.currentRoute.value.path,
            query: omit(router.currentRoute.value.query, ["version"]),
          });
        })
        .catch(() => {
          location.reload();
        });
    }
    // setTimeout(() => {
    // 刷新父窗口table 列表

    // }, 1000);
  };

  function handlePublish() {
    $messageBox({
      type: "warning",
      title: "发布提示",
      message: () =>
        h("div", [
          h(
            ElCheckbox,
            {
              modelValue: setVersionMain.value,
              onChange: (val) => {
                setVersionMain.value = val;
              },
              checked: setVersionMain.value,
            },
            ["是否设置为主版本?"],
          ),
          h(
            "p",
            {
              style: {
                fontSize: "12px",
                color: "#666",
              },
            },
            ["未勾选时，以前设置或最新的发布版本为主版本"],
          ),
        ]),
      showCancelButton: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
    }).then(async (action) => {
      if (action === "confirm") {
        const { solutionId, publishUrl } = props;
        await saveSolution(false);
        const res = await $http.post(publishUrl, [solutionId]);
        if (res.response?.status === 200 && setVersionMain.value) {
          await $http.post(ApiList.setValidStatus, {
            processDefinitionId: res.data[0],
            validStatus: 1,
          });
        }
        $message.success("发布成功");
        if (window.opener && window.opener["__refreshPageList_config"]) {
          window.opener.__refreshPageList_config();
        }
        window.close();
      }
    });
  }

  return {
    publishConfirmDgVisible,
    processPropsPanelRef,
    handleData,
    setVersionMain,
    handlePublish,
    saveSolution,
  };
};
