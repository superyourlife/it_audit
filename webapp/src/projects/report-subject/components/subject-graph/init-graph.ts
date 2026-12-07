import { Graph, Platform, Edge, Path, CellView, Markup } from "@antv/x6";
import { Selection } from "@antv/x6-plugin-selection";
import { register as registerVue } from "@antv/x6-vue-shape";
import DataProcessingDagNode from "./custom-node";
import { createEdge, findNearestNode, relayout } from "./utils";
import LEFT_JOIN_EDGE_URL from "@/assets/icons/left-join.svg?url";
import RIGHT_JOIN_EDGE_URL from "@/assets/icons/right-join.svg?url";
import INNER_JOIN_EDGE_URL from "@/assets/icons/inner-join.svg?url";
import FULL_JOIN_EDGE_URL from "@/assets/icons/full-join.svg?url";
import { QueryJoinTypes } from "../../constants";

function registerCell() {
  registerVue({
    shape: "data-processing-dag-node",
    width: 212,
    height: 48,
    component: DataProcessingDagNode,
    // port默认不可见
    ports: {
      groups: {
        in: {
          position: "left",
          attrs: {
            circle: {
              r: 4,
              magnet: true,
              stroke: "transparent",
              strokeWidth: 1,
              fill: "transparent",
            },
          },
        },

        out: {
          position: {
            name: "right",
            args: {
              dx: -32,
            },
          },
          attrs: {
            circle: {
              r: 4,
              magnet: true,
              stroke: "transparent",
              strokeWidth: 1,
              fill: "transparent",
            },
          },
        },
      },
    },
  });
  // 注册连线
  Graph.registerConnector(
    "curveConnector",
    (sourcePoint, targetPoint) => {
      const hgap = Math.abs(targetPoint.x - sourcePoint.x);
      const path = new Path();
      path.appendSegment(
        Path.createSegment("M", sourcePoint.x - 4, sourcePoint.y)
      );
      path.appendSegment(
        Path.createSegment("L", sourcePoint.x + 12, sourcePoint.y)
      );
      // 水平三阶贝塞尔曲线
      path.appendSegment(
        Path.createSegment(
          "C",
          sourcePoint.x < targetPoint.x
            ? sourcePoint.x + hgap / 2
            : sourcePoint.x - hgap / 2,
          sourcePoint.y,
          sourcePoint.x < targetPoint.x
            ? targetPoint.x - hgap / 2
            : targetPoint.x + hgap / 2,
          targetPoint.y,
          targetPoint.x - 6,
          targetPoint.y
        )
      );
      path.appendSegment(
        Path.createSegment("L", targetPoint.x + 2, targetPoint.y)
      );

      return path.serialize();
    },
    true
  );

  Edge.config({
    markup: [
      {
        tagName: "path",
        selector: "wrap",
        attrs: {
          fill: "none",
          cursor: "pointer",
          stroke: "transparent",
          strokeLinecap: "round",
        },
      },
      {
        tagName: "path",
        selector: "line",
        attrs: {
          fill: "none",
          pointerEvents: "none",
        },
      },
    ],
    defaultLabel: {
      markup: Markup.getForeignObjectMarkup(),
      attrs: {
        fo: {
          width: 20,
          height: 20,
          // x: 60,
          y: -10,
        },
      },
    },
    connector: { name: "curveConnector" },
    attrs: {
      wrap: {
        connection: true,
        strokeWidth: 10,
        strokeLinejoin: "round",
      },
      line: {
        connection: true,
        stroke: "#A2B1C3",
        strokeWidth: 1,
        targetMarker: {
          name: "classic",
          size: 6,
        },
      },
    },
  });
  Graph.registerEdge("data-processing-curve", Edge, true);
}

function registerEvents(graph: Graph, { emit }) {
  graph.on("node:dblclick", ({ node }) => {
    emit("node-dbclick", node.id);
  });

  graph.on("node:mousemove", ({ view }) => {
    const node = view.cell;
    const model = view.graph.model;
    const parentNode = model.getPredecessors(node, {
      distance: 1,
    });
    const filterNodes = [...model.getSuccessors(node), ...parentNode, node].map(
      (i) => i.id
    );

    node.toFront();

    model
      .getNodes()
      .filter((i) => !filterNodes.includes(i.id))
      .forEach((node) => {
        node.setData({
          ...node.getData(),
          highlight: true,
        });
      });
  });
  graph.on("node:mouseup", ({ view }) => {
    const node = view.cell;
    const model = view.graph.model;
    model.getNodes().forEach((node) => {
      node.setData({
        ...node.getData(),
        highlight: false,
      });
    });
    const targetNode = findNearestNode(node, view.graph);

    if (targetNode) {
      const incomingEdges = node.model?.getIncomingEdges(node) || [];
      node.model?.removeCells(incomingEdges);
      createEdge(targetNode.id, node.id, graph);
      // fixbug: 无法选中当前操作节点
      graph.cleanSelection();
      relayout(graph);
      emit("node-dbclick", node.id);
    }
  });
}

function registerPlugins(graph) {
  graph.use(
    new Selection({
      multiple: true,
      rubberEdge: true,
      rubberNode: true,
      modifiers: "shift",
      rubberband: true,
    })
  );
}

export function initGraph(container, { emit }) {
  registerCell();

  const graph: Graph = new Graph({
    container,
    panning: {
      enabled: true,
      eventTypes: ["leftMouseDown", "mouseWheel"],
    },
    mousewheel: {
      enabled: false,
      modifiers: "ctrl",
      factor: 1.1,
      maxScale: 1.5,
      minScale: 0.5,
    },
    highlighting: {
      magnetAdsorbed: {
        name: "stroke",
        args: {
          attrs: {
            fill: "#fff",
            stroke: "#31d0c6",
            strokeWidth: 4,
          },
        },
      },
    },
    connecting: {
      snap: true,
      sourceAnchor: {
        name: "left",
        args: {
          dx: Platform.IS_SAFARI ? 4 : 8,
        },
      },
      targetAnchor: {
        name: "right",
        args: {
          dx: Platform.IS_SAFARI ? 4 : -8,
        },
      },
      createEdge() {
        return graph.createEdge({
          shape: "data-processing-curve",
          attrs: {
            line: {
              strokeDasharray: "5 5",
            },
          },
          defaultLabel: {
            markup: Markup.getForeignObjectMarkup(),
            attrs: {
              fo: {
                width: 20,
                height: 20,
                // x: 60,
                y: -10,
              },
            },
          },
          zIndex: -1,
        });
      },
    },
    interacting: (cellView: CellView) => {
      const interaction = {
        nodeMovable: true,
        edgeMovable: false,
        edgeLabelMovable: false,
        arrowheadMovable: false,
      };
      if (cellView.cell.getProp("noMove")) {
        interaction.nodeMovable = false;
      }
      return interaction;
    },
    onEdgeLabelRendered: (args) => {
      const { selectors, edge } = args;

      const content = selectors.foContent as HTMLDivElement;
      if (content) {
        const edgeData = edge.getData();
        const typeIconUrlMap = {
          [QueryJoinTypes.LEFT]: LEFT_JOIN_EDGE_URL,
          [QueryJoinTypes.RIGHT]: RIGHT_JOIN_EDGE_URL,
          [QueryJoinTypes.INNER]: INNER_JOIN_EDGE_URL,
          [QueryJoinTypes.FULL]: FULL_JOIN_EDGE_URL,
        };

        const img = document.createElement("img");
        img.src = typeIconUrlMap[edgeData?.joinType] || "";
        img.style.width = "100%";
        img.style.height = "100%";
        content.appendChild(img);
      }
    },
  });

  registerEvents(graph, { emit });
  registerPlugins(graph);

  return graph;
}
