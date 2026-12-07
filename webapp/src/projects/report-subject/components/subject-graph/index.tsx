import { defineComponent, ref, onMounted } from "vue";
import { getTeleport } from "@antv/x6-vue-shape";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import { initGraph } from "./init-graph";
import { transform2Graph } from "./transform";
import { Graph } from "@antv/x6";
import { createEdge, removeNode } from "./utils";
import GraphTools from "./graph-tools";
import "./index.scss";

export default defineComponent({
  name: "SubjectGraph",
  emits: ["node-dbclick", "node-move"],
  setup(_, { emit }) {
    const graph: Ref<Graph | undefined> = ref();
    const graphRef = ref();
    const graphToolState = ref({
      scaleValue: 1,
      enableDrag: false,
    });
    const TeleportContainer = getTeleport();
    const { subjectInstance } = useSubjectContext();

    const onGraphRender = (data) => {
      graph.value!.fromJSON(transform2Graph(data));
      graph.value!.centerContent();
    };

    const onGraphUpdate = (data) => {
      const { updateType, nodeId, joinType, nodeName } = data;

      switch (updateType) {
        case "join-type": {
          const node = graph.value!.getCellById(nodeId);
          const edges = node && graph.value!.getIncomingEdges(node);

          // 更新连接方式图标
          if (node && edges?.[0]) {
            const edgeData = edges[0].data;
            const { source, target } = edgeData;
            graph.value!.model.removeCell(edges[0].id);
            node.setData({
              ...node.getData(),
              joinType,
            });
            createEdge(source, target, graph.value, { joinType });
          }
          break;
        }

        case "delete-node": {
          const node = graph.value!.getCellById(nodeId);
          removeNode(node, true);
          break;
        }

        case "update-name": {
          const node = graph.value!.getCellById(nodeId);
          if (node) {
            // 更新连接方式图标
            if (node) {
              node.setData({
                ...node.getData(),
                nodeName,
              });
            }
          }
          break;
        }
      }
    };
    onMounted(() => {
      nextTick(() => {
        graph.value = initGraph(graphRef.value, { emit });

        unref(subjectInstance)!.on("graph-render", onGraphRender);
        unref(subjectInstance)!.on("graph-update", onGraphUpdate);

        unref(subjectInstance)?.renderGraph();
      });
    });

    onBeforeUnmount(() => {
      if (unref(subjectInstance)) {
        unref(subjectInstance)!.off("graph-render", onGraphRender);
        unref(subjectInstance)!.off("graph-update", onGraphUpdate);
      }
    });

    provide("GRAPH", graph);

    return () => {
      return (
        <div class="rs-subject-graph">
          <div ref={graphRef} class="graph-container"></div>
          <TeleportContainer />
          {/* <kui-button onClick={onClick}>transfrom2Tree</kui-button> */}
          <GraphTools state={graphToolState.value} />
        </div>
      );
    };
  },
});
