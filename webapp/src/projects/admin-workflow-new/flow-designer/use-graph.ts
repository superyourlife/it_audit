import ApiList from "/@/projects/admin-workflow-new/url.config";
import { getFormModels } from "./propertyItems";
import { getDefaultOpts } from "./use-operations";
import { getX6Type, typeMapping } from "../workflow-base/config/NodeConfig";
import { customAlphabet, nanoid } from "nanoid";
import { cloneDeep, uniqBy } from "lodash-es";
import { useBPMN } from "./use-bpmn";
import { useTemplateSelect } from "./components/template-select/useTemplateSelect";
import { ElMessage } from "element-plus";

function repairSid(str) {
  return str.startsWith("sid-") ? str : `sid-${str}`;
}

/**
 * 将节点拖入两节点之间自动插入【找相交的边】
 */
export const findIntersectsEdge = (graph, node) => {
  const edges = graph.getEdges();
  const bbox = node.getBBox(); // 返回边的包围盒
  const lines = [bbox.leftLine, bbox.rightLine, bbox.topLine, bbox.bottomLine];
  let res = null;
  edges.forEach((edge) => {
    const view = graph.findViewByCell(edge); // 根据节点/边 ID 或实例查找对应的视图
    lines.forEach((line) => {
      if (view) {
        if (view.path?.intersectsWithLine(line)) {
          res = edge;
        }
      }
    });
  });
  return res;
};

export const useGraph = (props, handleData) => {
  const genId = customAlphabet("0123456789", 6);

  // 流程图ref
  const processRef = ref();

  // 子流程popover中的流程图的ref
  const subProcessRef = ref();
  // popover的指向的子流程节点virtual-ref
  const subProcessVirtualRef = ref(null);
  const subGraphLoading = ref(false);
  // graph使用的data
  const graphData = ref<any>({});
  const subGraphData = ref<any>({});

  const { tSelectVisible, setTSelectVisible } = useTemplateSelect(
    props,
    () => graphData.value.nodes?.length,
  );
  const { $http } = getCurrentInstance()?.proxy!;

  // 点击流程中cell选中的项的类型
  const selectedCellType = ref("");
  // 点击流程中cell选中项的id
  const selectedCellId = ref("");

  // 点击流程中cell选中项的bpnodeid
  const selectedBpNodeId = ref("");
  // 设置当前选中的项（节点、边）
  const setSelectedItem = (cell: any) => {
    if (cell && cell.shape !== "LaneSetting") {
      // 新增的节点id需拼接'sid-'
      // selectedCellId.value = cell.id.indexOf("sid-") !== -1 ? cell.id : `sid-${cell.id}`;
      selectedCellId.value = cell.id;
      selectedBpNodeId.value = cell.data.bpnodeid;
      // cell.store.data.data存在的是节点，不存在的是边
      selectedCellType.value = cell.store.data.data?.type || cell.shape || "EDGE";
    } else {
      // 初始化，默认选中画布
      blankClick();
    }
  };
  // 点击画布空白区域
  const blankClick = () => {
    selectedCellId.value = "";
    selectedBpNodeId.value = "";
    selectedCellType.value = "";
  };

  /**
   * 删除时handleData.childShapes不需要处理，在保存时saveHandleData过滤
   * 只需要相应重置右侧属性面板内容
   */
  const cellRemoved = () => {
    setSelectedItem(null);
  };

  // 生成子流程弹窗中的流程图数据
  const setGraphData = (obj: any) => {
    const nodes = obj.activityGraphicVos.map((item) => {
      const diagram = JSON.parse(item.diagram);
      return {
        position: diagram.position,
        id: diagram.id || item.id,
        data: { label: item.name, type: getX6Type(item.type) },
      };
    });
    const edges = obj.flowGraphicVos.map((item) => {
      const diagram = JSON.parse(item.diagram);
      return {
        label: diagram.data?.label,
        source: diagram.source,
        target: diagram.target,
        vertices: diagram.vertices,
        data: { label: item.name },
        id: diagram.id || item.id,
      };
    });

    // 生成的cell数据渲染到画布中
    subGraphData.value = { nodes, edges };
  };

  const nodeMouseenter = async ({ e, cell }) => {
    if (cell.data?.type === "SUB-PROCESS") {
      // 获取popover子流程图的数据
      const getChildShapes = handleData.childShapes || [];
      const subNodeProps = getChildShapes.find((item) => item.resourceId === cell.data.bpnodeid);
      // 未选择子流程则不做任何处理
      if (!subNodeProps?.properties?.callactivitycalledelement) return;

      // 每次关闭都清空一下画布
      subProcessRef.value.getGraph().clearCells();

      // 鼠标进入元素赋值给popover指向的虚拟元素
      subProcessVirtualRef.value = e.currentTarget;

      // 请求实例流程图数据
      subGraphLoading.value = true;
      const res: any = await $http.get(ApiList.processDefinition, {
        processDefinitionId: subNodeProps.properties.callactivitycalledelement,
      });

      setGraphData(res.data?.processGraphicVos[0] || {});
      subGraphLoading.value = false;

      nextTick(() => {
        subProcessRef.value.getGraph().zoomToFit();
      });
    }
  };

  const addHandleData = (node, copyable = false) => {
    const getChildShapes = handleData.childShapes || [];
    const childShapeMap = new Map();
    getChildShapes.forEach((shape) => childShapeMap.set(shape.resourceId, shape));
    let newCellId = genId();
    let isCopy = false;
    if (copyable) {
      const addFromDnd = !childShapeMap.get(node?.data?.bpnodeid);
      isCopy =
        !addFromDnd && getChildShapes.every((item) => item.properties.diagram.id !== node.id);
      if (addFromDnd || isCopy) {
        newCellId = repairSid(newCellId);
        // node.prop("id", newCellId);
        node.setData({ bpnodeid: newCellId });
      }
    } else {
      // 主要是当生成节点为Lane时，添加bpnodeid;
      newCellId = repairSid(newCellId);
      node.setData({ bpnodeid: newCellId, label: "泳道" });
    }
    // 拼接成接口需要的cell格式

    let newItem = {
      resourceId: newCellId,
      properties: {
        ...getFormModels(node.data.type),
        ...getDefaultOpts(node.data.type),
        name: node.data.label || "",
        overrideid: newCellId,
        // diagram为前端graph回执流程图数据
        diagram: {
          id: node.id,
          // data: { type: item.data.type, label: item.data?.label, color: item.data?.color },
          data: { ...node.data, bpnodeid: newCellId },
          // ports: newCell.ports,
          position: { x: node.position?.x, y: node.position?.y },
        },
      },
      stencil: { id: typeMapping[node.data?.type] || "UserTask" },
    };
    if (isCopy && copyingNode) {
      const copyingNodeProperties = cloneDeep(
        childShapeMap.get(copyingNode.data.bpnodeid)?.properties,
      );
      if (copyingNodeProperties) {
        newItem.properties = Object.assign(newItem.properties, copyingNodeProperties);
        console.log("newItem.properties", newItem.properties);
        newItem.properties.overrideid = newCellId;
        newItem.properties.diagram.id = node.id;
      }
    }
    handleData.childShapes = uniqBy([...getChildShapes, newItem], "resourceId");
  };

  const insertNodeOnEdge = (node) => {
    const graph = processRef.value.getGraph();
    const e = findIntersectsEdge(graph, node);
    // 拖拽节点至线上
    if (e) {
      if (e.source.cell) {
        const sourceNode = e.getSourceNode();
        const targetNode = e.getTargetNode();
        let isInsertFlag = !["LaneSetting", "LANE"].includes(node.shape); //是否插入标志位
        if (sourceNode && targetNode && isInsertFlag) {
          const edgeId = repairSid(genId());

          e.setTarget({ cell: node.id });
          const edgeClone = e
            .clone()
            .setData({ bpnodeid: edgeId, type: "EDGE" })
            .setSource({ cell: node.id })
            .setTarget({ cell: targetNode.id })
            .addTo(graph);
          addHandleData(edgeClone, true);
        }
      }
    }
  };

  /**
   * 新增node
   */
  const nodeDropped = (node) => {
    addHandleData(node, true);
    if (props.showTemplateSelect && tSelectVisible.value) {
      setTSelectVisible(false);
    }
    const graph = processRef.value.getGraph();
    // 需等待加入图形后，才能获取到节点数据
    nextTick(() => {
      insertNodeOnEdge(node);
    });
  };

  const nodeMoved = ({ node }) => {
    const graph = processRef.value.getGraph();
    const edges = graph.getEdges();
    if (edges.every((edge) => ![edge.source.cell, edge.target.cell].includes(node.id))) {
      insertNodeOnEdge(node);
    }
  };

  let copyingNode: any = null;

  const copied = (cells) => {
    copyingNode = cells[0];
  };

  const pasted = (cells) => {
    cells.forEach((cell) => {
      addHandleData(cell, true);
    });
  };

  const laneDropped = (node) => {
    // Lane 无法通过拖拽生成到画布上，故单独处理其节点数据
    addHandleData(node, false);
  };

  /**
   * 新增edge
   */
  const edgeConnected = ({ edge }) => {
    const source = edge.getSourceCell();
    const target = edge.getTargetCell();
    if (source.shape === "START") {
      const graph = processRef.value.getGraph();
      const edges = graph.getEdges();
      if (edges.some((edge) => edge.getSourceCell().shape === "START")) {
        ElMessage.error("开始节点仅允许连接一条线！");
        edge.remove();
        return;
      }
    }
    if (target.shape === "START" || target.data.type === "NODE-DRAFT") {
      ElMessage.error("开始节点/起草节点不能作为目标节点！");
      edge.remove();
      return;
    }
    const getChildShapes = handleData.childShapes || [];
    const edgeId = repairSid(genId());
    // edge.prop("id", edgeId);
    edge.setData({ bpnodeid: edgeId });
    // 拼接成接口需要的cell格式
    const newItem = {
      resourceId: edgeId,
      properties: {
        ...getFormModels("EDGE"),
        name: "",
        overrideid: edgeId,
        diagram: {
          id: edge.id,
          label: "",
          source: {
            ...edge.source,
            cell: edge.source.cell,
          },
          target: {
            ...edge.target,
            cell: edge.target.cell,
          },
          data: {
            bpnodeid: edgeId,
          },
        },
      },
      stencil: { id: typeMapping.EDGE },
    };
    handleData.childShapes = [...getChildShapes, newItem];
    // updateGraphData();
  };

  const INIT_DIAGRAM_MAP = {
    START: {
      shape: "START",
      position: { x: 430, y: 200 },
      label: "开始",
    },
    "NODE-DRAFT": {
      shape: "NODE_SHAPES",
      position: { x: 400, y: 335 },
      label: "起草节点",
    },
    END: {
      shape: "END",
      position: { x: 430, y: 550 },
      label: "结束",
    },
  };
  const genDiagram = (type, bpnodeid) => {
    return {
      id: nanoid(),
      data: { bpnodeid },
      ...INIT_DIAGRAM_MAP[type],
    };
  };
  const generatedGraphNode = (type) => {
    const resourceId = repairSid(genId());
    return {
      resourceId,
      properties: {
        ...getFormModels(type),
        overrideid: resourceId,
        name: INIT_DIAGRAM_MAP[type].label,
        diagram: genDiagram(type, resourceId),
      },
      stencil: { id: typeMapping[type] },
    };
  };

  const genEdge = (source, target) => {
    const resourceId = repairSid(genId());
    return {
      resourceId,
      properties: {
        ...getFormModels("EDGE"),
        overrideid: resourceId,
        diagram: {
          data: { bpnodeid: resourceId },
          shape: "edge",
          id: nanoid(),
          source: {
            cell: source,
            port: "bottom",
          },
          target: {
            cell: target,
            port: "top",
          },
        },
      },
      stencil: { id: "SequenceFlow" },
    };
  };

  /**
   *  初始化handleData，处理请求来的数据
   *  modelJson
   *  isNew 新建流程(数据为套用模板数据)
   */
  const initHandleData = (modelJson: any = null, isNew: Boolean = false) => {
    if (!isNew) {
      handleData.resourceId = modelJson.modelId;
      handleData.properties = modelJson.model?.properties;
    }

    /* -----start:兼容旧bpmn字段----- */
    handleData.stencil = { id: "BPMNDiagram" };
    handleData.bounds = {
      lowerRight: { x: 0, y: 0 },
      upperLeft: { x: 0, y: 0 },
    };
    handleData.stencilset = {};
    handleData.ssextensions = {};
    /* -----end:兼容旧bpmn字段----- */

    const modelChildShapes = modelJson.model?.childShapes;

    if (modelChildShapes?.length > 0) {
      handleData.childShapes = [...modelChildShapes];
      if (props.showTemplateSelect && tSelectVisible.value) {
        setTSelectVisible(false);
      }
    } else {
      // 初始化生成开始，结束节点，起草节点
      const startShape = generatedGraphNode("START");
      const draftShape = generatedGraphNode("NODE-DRAFT");
      const endShape = generatedGraphNode("END");
      const edge1 = genEdge(startShape.properties.diagram.id, draftShape.properties.diagram.id);
      const edge2 = genEdge(draftShape.properties.diagram.id, endShape.properties.diagram.id);
      handleData.childShapes = [startShape, draftShape, endShape, edge1, edge2];
    }

    const { getGraphData } = useBPMN();
    graphData.value = getGraphData(handleData);
    // 获取数据后初始化右侧全局表单属性
    setSelectedItem(null);
  };
  // 计算dialog内容区高宽，作为画布的高宽
  const resizeCanvas = () => {
    processRef.value
      .getGraph()
      .resize(
        document.body.offsetWidth,
        props.readonly ? document.body.offsetHeight : document.body.offsetHeight - 50,
      );
  };
  onMounted(() => {
    resizeCanvas();
    window.onresize = function () {
      resizeCanvas();
    };
  });

  onUnmounted(() => {
    // 清空画布
    processRef.value?.getGraph()?.dispose();
  });
  return {
    subProcessRef,
    processRef,
    subProcessVirtualRef,
    subGraphLoading,
    subGraphData,
    graphData,
    selectedCellType,
    nodeMouseenter,
    nodeDropped,
    nodeMoved,
    pasted,
    laneDropped,
    cellRemoved,
    edgeConnected,
    initHandleData,
    tSelectVisible,
    setSelectedItem,
    selectedCellId,
    selectedBpNodeId,
    blankClick,
    copied,
  };
};

// 设置连线关系
export const setConnectRelations = () => {};

export const transArrRelations = (childShapes: [], process_id, processRef: any) => {
  const map = {},
    tree = [];
  childShapes.forEach((item) => {
    map[item?.properties?.diagram.id] = { ...item, childShapes: [] };
  });

  childShapes.forEach((item) => {
    const graphNode = processRef.value.getGraph().getCellById(item?.properties?.diagram.id);
    const parentId = graphNode.getParentId();
    // 保存size 大小；
    if (item.stencil?.id !== "SequenceFlow") {
      map[item?.properties?.diagram.id].properties.diagram.size = graphNode.size();
    }
    if (parentId) {
      map[parentId].childShapes.push(map[item?.properties?.diagram.id]);
    } else {
      // 如果当前节点为泳池，泳池需要塞process_id至properties 下
      if (map[item?.properties?.diagram.id].stencil.id === "Pool") {
        map[item?.properties?.diagram.id].properties.process_id = process_id;
      }
      tree.push(map[item?.properties?.diagram.id]);
    }
  });

  // 整个数组遍历后

  return tree;
};
