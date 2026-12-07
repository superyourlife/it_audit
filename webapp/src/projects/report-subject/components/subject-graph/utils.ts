import { Graph, StringExt, Node, Markup } from "@antv/x6";
import { QueryInfosMap, QueryJoinTypes } from "../../constants/index";
import { transform2Graph, transfrom2Tree } from "./transform";

export function buildPorts(nodeId, isRoot) {
  const inPort = {
    id: `${nodeId}-in`,
    group: "in",
  };
  const outPort = {
    id: `${nodeId}-out`,
    group: "out",
  };

  if (isRoot) {
    return [outPort];
  } else {
    return [inPort, outPort];
  }
}

export function getInPortId(nodeId) {
  return `${nodeId}-in`;
}

export function getOutPortId(nodeId) {
  return `${nodeId}-out`;
}

// 节点位置信息
interface Position {
  x: number;
  y: number;
}

function createNodeData({
  id,
  nodeName,
  nodeType,
  joinType = QueryJoinTypes.LEFT,
}) {
  return {
    id,
    nodeName,
    nodeType,
    joinType,
    isNew: true,
  };
}

export function createEdgeData({
  joinType = QueryJoinTypes.LEFT,
  source,
  target,
}) {
  return {
    source,
    target,
    joinType,
  };
}

/**
 * 创建节点并添加到画布
 * @param type 节点类型
 * @param graph
 * @param position 节点位置
 * @returns
 */
export const createNode = (
  type,
  position: Position,
  graph: Graph
): Record<string, any> => {
  const sameTypeNodes = graph
    .getNodes()
    .filter((item) => item.getData()?.nodeType === type);
  const typeName = QueryInfosMap[type]?.label;
  const id = StringExt.uuid();
  const metadata = {
    id,
    shape: "data-processing-dag-node",
    x: position?.x,
    y: position?.y,
    ports: buildPorts(id, false),
    data: createNodeData({
      id,
      nodeName: `${typeName}_${sameTypeNodes.length + 1}`,
      nodeType: type,
    }),
  };

  if (graph) {
    return graph.addNode(metadata);
  } else {
    return metadata;
  }
};

/**
 * 创建边并添加到画布
 * @param source
 * @param target
 * @param graph
 */
export const createEdge = (
  source: string,
  target: string,
  graph?: Graph,
  data?
) => {
  const metadata = {
    id: StringExt.uuid(),
    shape: "data-processing-curve",
    source: {
      cell: source,
      port: getOutPortId(source),
    },
    target: {
      cell: target,
      port: getInPortId(target),
    },
    defaultLabel: {
      markup: Markup.getForeignObjectMarkup(),
      attrs: {
        fo: {
          width: 20,
          height: 20,
          y: -10,
        },
      },
    },
    label: {
      position: 0.75,
    },
    zIndex: -1,
    data: createEdgeData({ source, target, ...data }),
  };

  if (graph) {
    return graph.addEdge(metadata);
  } else {
    return metadata;
  }
};

export function findNearestNode(node: Node, graph: Graph) {
  const rect = node.getBBox();
  const surroundNodes = graph
    .findViewsInArea(rect)
    .filter((v) => v.isNodeView())
    .map((v) => v.cell);

  // 此处扩展为算法
  const targetNode = surroundNodes.filter((i) => i !== node)?.[0];

  return targetNode;
}

export function removeNode(node, shouldRemoveSuccessors) {
  const model = node.model;

  if (shouldRemoveSuccessors) {
    const successorNodes = node.model!.getSuccessors(node);
    successorNodes.forEach((item) => {
      model?.removeConnectedEdges(item);
      item.remove();
    });
  }

  model?.removeConnectedEdges(node);
  node.remove();
}

export function relayout(graph: Graph) {
  const ret = transfrom2Tree(graph.getNodes());
  graph.fromJSON(transform2Graph(ret));
  graph.centerContent();
}
