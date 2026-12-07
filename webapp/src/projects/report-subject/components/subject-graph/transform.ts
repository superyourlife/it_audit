import Hierarchy from "@antv/hierarchy";
import { Node, Model } from "@antv/x6";
import { omit } from "lodash-es";
import { QueryJoinTypes } from "../../constants";
import { buildPorts, createEdge } from "./utils";

export function transform2Graph(treeData) {
  const result = Hierarchy.mindmap(treeData, {
    direction: "H",
    getHeight() {
      return 48;
    },
    getWidth() {
      return 200;
    },
    getHGap() {
      return 80;
    },
    getVGap() {
      return 10;
    },
    getSide: () => {
      return "right";
    },
  });

  const model: Model.FromJSONData = { nodes: [], edges: [] };
  const traverse = (data, level = 0) => {
    const isRootNode = level === 0;

    if (data) {
      model.nodes?.push({
        id: `${data.id}`,
        x: data.x + 250,
        y: data.y + 250,
        shape: "data-processing-dag-node",
        data: {
          ...omit(data.data, ["children"]),
        },
        ports: buildPorts(data.id, isRootNode),
        noMove: level === 0,
      });
    }
    if (data.children) {
      data.children.forEach((item) => {
        model.edges?.push(
          createEdge(data.id, item.id, undefined, {
            joinType: item.data?.joinType || QueryJoinTypes.LEFT,
          })
        );
        traverse(item, level + 1);
      });
    }
  };
  traverse(result);
  return model;
}

export function transfrom2Tree(nodes: Node[]) {
  // 把nodes组装成树结构
  const tree: any[] = [];
  const map = new Map();

  nodes.forEach((node) => {
    const parentNode = node.model?.getPredecessors(node)?.[0];
    map.set(node.id, { ...node.data, parentId: parentNode?.id, children: [] });
  });

  map.forEach((node) => {
    const parent = map.get(node.parentId);

    if (parent) {
      parent.children.push(node);
    } else {
      tree.push(node);
    }
  });

  return tree[0];
}
