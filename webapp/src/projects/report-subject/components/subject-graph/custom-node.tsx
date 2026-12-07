import { Delete, Plus } from "@szkingdom.koca/icons-vue";
import { defineComponent, inject, onMounted, unref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { Graph, Node } from "@antv/x6";
import { ElMessageBox } from "element-plus";
import { QueryInfosMap, QueryType } from "/@/projects/report-subject/constants";
import "./custom-node.scss";
import { createEdge, createNode, relayout, removeNode } from "./utils";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import { SvgIcon } from "..";

// 不同节点类型的icon
const NODE_TYPE_ICON = {
  [QueryType.BEX]: "bex",
  [QueryType.PROCEDURE]: "procedure",
  [QueryType.SQL]: "sql",
  [QueryType.TABLE]: "table",
};

export default defineComponent({
  name: "LgNode",
  inject: ["getGraph", "getNode"],
  setup() {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();
    const getNode = inject("getNode") as any;
    const getGraph = inject("getGraph") as any;
    const state = reactive(getNode().data);

    onMounted(() => {
      const node = getNode() as Node;

      // 监听节点的data属性有变化这更新
      node.on("change:data", ({ current }: any) => {
        Object.assign(state, current);
      });
    });

    const getDownstreamNodePosition = (
      node: Node,
      graph: Graph,
      dx = 250,
      dy = 100
    ) => {
      // 找出画布中以该起始节点为起点的相关边的终点id集合
      const downstreamNodeIdList: string[] = [];
      graph.getEdges().forEach((edge) => {
        const originEdge = edge.toJSON()?.data;
        if (originEdge.source === node.id) {
          downstreamNodeIdList.push(originEdge.target);
        }
      });
      // 获取起点的位置信息
      const position = node.getPosition();
      let minX = Infinity;
      let maxY = -Infinity;
      graph.getNodes().forEach((graphNode) => {
        if (downstreamNodeIdList.indexOf(graphNode.id) > -1) {
          const nodePosition = graphNode.getPosition();
          // 找到所有节点中最左侧的节点的x坐标
          if (nodePosition.x < minX) {
            minX = nodePosition.x;
          }
          // 找到所有节点中最x下方的节点的y坐标
          if (nodePosition.y > maxY) {
            maxY = nodePosition.y;
          }
        }
      });

      return {
        x: minX !== Infinity ? minX : position.x + dx,
        y: maxY !== -Infinity ? maxY + dy : position.y,
      };
    };

    const onCreateDownstream = (type) => {
      const node = getNode();
      const graph = getGraph();

      if (graph) {
        // 获取下游节点的初始位置信息
        const position = getDownstreamNodePosition(node, graph);
        // 创建下游节点
        const newNode = createNode(type, position, graph);
        const source = node.id;
        const target = newNode.id;
        // 创建该节点出发到下游节点的边
        createEdge(source, target, graph);
        // fixbug: 无法选中当前操作节点
        graph.cleanSelection();
        relayout(graph);

        unref(subjectInstance)!.createQuery(newNode.data, node.id);
        unref(subjectInstance)!.setActiveQuery(newNode.id);
      }
    };

    const onDelete = async (e: MouseEvent) => {
      e.stopPropagation();

      const node: Node = getNode();
      const graph = getGraph();
      await ElMessageBox.confirm(
        t("reportSubject.subjectGraph.deleteConfirmContent", { nodeName: node.data.nodeName }),
        t("reportSubject.subjectGraph.deleteConfirmTitle"),
        {
          confirmButtonText: t("reportSubject.common.confirm"),
          cancelButtonText: t("reportSubject.common.cancel"),
          type: "warning",
        }
      );
      removeNode(node, true);
      unref(subjectInstance)!.deleteQuery(node.id);

      if (!subjectInstance?.value.isEmpty) {
        relayout(graph);
      }
    };

    return () => {
      const { nodeName, nodeType, highlight } = state;
      const items = Object.values(QueryInfosMap).map((i) => ({
        ...i,
        label: t(i.label),
        icon: <SvgIcon name={i.icon} />,
      }));

      return (
        <div class={["graph-node", highlight && "highlight-node"]}>
          {highlight && (
            <div class="mask">
              <div class="label">{t("reportSubject.subjectGraph.movableLabel")}</div>
            </div>
          )}
          <div class="main-area">
            <div class="main-info">
              {/* 节点类型icon */}
              <SvgIcon name={NODE_TYPE_ICON[nodeType]} />
              <div class="ellipsis-row node-name">{nodeName}</div>
            </div>

            <div class="node-action">
              <kui-icon size={14} icon={Delete} onClick={onDelete} />
            </div>
          </div>

          {/* 添加下游节点 */}
          <div class="plus-dag">
            <kui-dropdown items={items} onCommand={onCreateDownstream}>
              <kui-button type="default" size="small" circle icon={Plus} />
            </kui-dropdown>
          </div>
        </div>
      );
    };
  },
});
