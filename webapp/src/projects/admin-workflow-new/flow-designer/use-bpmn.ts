/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-01-10 17:36:23
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-23 15:09:26
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/flow-designer/use-bpmn.ts
 */
import { pick } from "lodash-es";
import { getX6Type } from "../workflow-base/config/NodeConfig";
const Dockers = [
  { x: 0, y: 0 },
  { x: 0, y: 0 },
];

const Bounds = { lowerRight: { x: 0, y: 0 }, upperLeft: { x: 0, y: 0 } };

export const useBPMN = () => {
  function getOutgoing(item, outgoing) {
    if (item.shape !== "edge") {
      return outgoing;
    }
    return [
      {
        resourceId:
          item.target.cell.indexOf("sid-") !== -1 ? item.target.cell : `sid-${item.target.cell}`,
      },
    ];
  }

  function getTarget(item) {
    if (item.shape !== "edge") {
      return null;
    }
    return {
      resourceId:
        item.target.cell.indexOf("sid-") !== -1 ? item.target.cell : `sid-${item.target.cell}`,
    };
  }

  function getSid(id: string) {
    return id.startsWith("sid-") ? id : `sid-${id}`;
  }

  function getPosition(item) {
    if (item.shape === "edge") return null;
    const { x, y } = item.position;
    return {
      x,
      y,
    };
  }

  function getGraphData(model: any) {
    const edgesArr: any = [];
    const nodesArr: any = [];
    if (!model || !model.childShapes) return {};
    model?.childShapes.forEach((item: any) => {
      const diagram = item.properties?.diagram || {};
      if (item.stencil?.id === "SequenceFlow") {
        edgesArr.push({
          source: diagram.source,
          target: diagram.target,
          id: diagram.id || item.resourceId,
          vertices: diagram.vertices,
          label: item.properties?.name || "",
          data: {
            bpnodeid: item.resourceId,
          },
        });
      } else {
        let isBranchManual = false;
        if (
          item.stencil?.id.toLocaleLowerCase() === "exclusivegateway" &&
          item.properties.NODE_TYPE === "BRANCH-MANUAL"
        ) {
          isBranchManual = true;
        }
        const node = {
          id: diagram.id || item.resourceId,
          ...pick(diagram, ["position", "size", "children", "parent", "shape"]),
          // ports: diagram.ports,
          data: {
            ...diagram.data,
            label: item.properties?.name,
            type: getX6Type(item.stencil?.id, isBranchManual),
            bpnodeid: item.resourceId,
          },
          // data: diagram.data,
        };
        if (item.childShapes && item.childShapes.length > 0) {
          node.children = getGraphData(item);
        }
        nodesArr.push(node);
      }
    });
    return { nodes: nodesArr, edges: edgesArr };
  }

  return {
    getOutgoing,
    getTarget,
    getSid,
    getPosition,
    Dockers,
    Bounds,
    getGraphData,
  };
};
