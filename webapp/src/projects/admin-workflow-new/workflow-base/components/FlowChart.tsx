import { defineComponent, getCurrentInstance } from "vue";
import { KuiProcessViewer } from "@szkingdom.koca.pro/process-designer";
import { PROCESS_CARD_LIST } from "../../views/run-management/const";
import { getX6Type } from "../config/NodeConfig";
import { useQueryData } from "../../views/run-management/hooks/useQueryData";
import { useNodeDetail } from "./use-node-detail";
import "@szkingdom.koca.pro/process-designer/dist/es/style.css";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import styles from "./FlowChart.module.scss";
import { pick } from "lodash-es";

type GraphData = {
  nodes: any;
  edges: any;
};

const statusMap = {
  reject: "驳回",
  rollback: "不通过",
  jump: "跳线",
};

// 发起流程 -> 流程图
const processDefinitionUrl = "workflow/coordinate/processDefinition";
// 获取流程的流程图数据
const getTaskGraphDataUrl = "workflow/coordinate/processInstance";
export default defineComponent({
  name: "FlowChart",
  components: { KuiProcessViewer },
  props: {
    url: {
      type: String,
      default: "",
    },
    page: {
      type: String,
      default: "",
    },
    processDefinitionId: {
      type: String,
      default: "",
    },
    processDefinitionKey: {
      type: String,
      default: "",
    },
    processInstanceId: {
      type: String,
      default: "",
    },
    http: {
      type: Object,
      default: () => ({}),
    },
    height: {
      type: String,
      default: "100%",
    },
    processDesignerProps: {
      type: Object,
      default: () => ({}),
    },
    showLegend: Boolean,
  },
  setup(props) {
    const LEGEND_MAP = [
      {
        status: "done",
        label: "已处理",
      },
      {
        status: "current",
        label: "处理中",
      },
      {
        status: "todo",
        label: "未处理",
      },
      {
        status: "error",
        label: "异常",
      },
    ];
    const $http = getCurrentInstance()?.proxy?.$http || props.http;
    const graphData = ref<GraphData | null>(null);
    const { page, processDefinitionId, processInstanceId, solutionKey } = useQueryData();
    const graphRef = ref(null);
    const legendExpand = ref(true);

    const { createNodeDetail } = useNodeDetail();

    function serializeParams(params) {
      return Object.keys(params)
        .map((key) => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
        .join("&");
    }

    function getFlowChartUrl() {
      // 是否已生成流程实例
      const flag =
        [PROCESS_CARD_LIST.PROCESS_START, PROCESS_CARD_LIST.PROCESS_DRAFT].includes(
          props.page || page.value,
        ) ||
        ((props.page || page.value) === PROCESS_CARD_LIST.FLOW_CHART &&
          !(props.processInstanceId || processInstanceId.value));
      const url = flag ? processDefinitionUrl : getTaskGraphDataUrl;

      const params: any = {};
      if (flag) {
        if (solutionKey.value) {
          params.processDefinitionKey = props.processDefinitionKey || solutionKey.value;
        } else {
          params.processDefinitionId = props.processDefinitionId || processDefinitionId.value;
        }
      } else {
        params.processInstanceId = props.processInstanceId || processInstanceId.value;
      }
      return `${url}?${serializeParams(params)}`;
    }

    /**
     *
     * @param obj
     * @param runtime runtime 的流程图数据，需要拼接退回/驳回，不通过的线条
     * @returns
     */
    function transGraphData(obj: any, runtime: boolean = false) {
      const extraEdges: any = [];
      const edges = obj.flowGraphicVos.map((item) => {
        const diagram = JSON.parse(item.diagram);
        // 处理自定义节点线条的 target，避免绘图连线交叉问题
        if (diagram.target.cell.indexOf("dynamic") > -1) {
          diagram.target = pick(diagram.target, ["cell"]);
        }
        return {
          source: diagram.source,
          target: diagram.target,
          id: diagram.id || item.id,
          status: item.pass,
          label: item.name,
        };
      });
      const nodes = obj.activityGraphicVos.map((item) => {
        let status = item.pass;
        const length = item.commentTypeList?.length;
        // passed状态且commentTypeList中的最后一个元素存在rollback_字符串时候为rollback（退回/驳回）
        // 默认文案为'退回/驳回'，如需修改文案，可在data中设置tagText
        if (
          item.pass === "passed" &&
          length > 0 &&
          item.commentTypeList[length - 1].indexOf("rollback_") !== -1
        ) {
          status = "rollback";
        }
        let portAlias = ["left", "right"];
        const diagram = JSON.parse(item.diagram);
        let sourceCell = diagram.id;
        if (item.specialNodeInfos?.length) {
          item.specialNodeInfos.forEach((sNode) => {
            let targetDiagram = JSON.parse(
              obj.activityGraphicVos.find((i) => i.id === sNode.desTaskActivityId).diagram,
            );
            let targetCell = targetDiagram.id;
            // 跟原有的线条错开排布
            if (
              edges.some(
                (edge) =>
                  [sourceCell, targetCell].includes(edge.source.cell) &&
                  [sourceCell, targetCell].includes(edge.target.cell) &&
                  ["left", "right"].includes(edge.source.port) &&
                  ["left", "right"].includes(edge.target.port),
              )
            ) {
              portAlias = ["top", "bottom"];
            } else {
              portAlias = ["left", "right"];
            }
            extraEdges.push({
              source: {
                cell: sourceCell,
                port: sNode.type === "rollback" ? portAlias[0] : portAlias[1],
              },
              target: {
                cell: targetCell,
                port: sNode.type === "rollback" ? portAlias[0] : portAlias[1],
              },
              status: sNode.type === "jump" ? "passed" : "rollback",
              label: statusMap[sNode.type],
            });
          });
        }
        console.log(item.type, getX6Type(item.type));
        return {
          id: diagram.id || item.id,
          ...pick(diagram, ["position", "size"]),
          data: {
            ...diagram.data,
            status,
            bpnodeid: item.id,
            label: item.name,
            type: getX6Type(item.type),
          },
        };
      });
      console.log(nodes);

      // 处理泳道
      if (obj.laneGraphicVos?.length) {
        obj.laneGraphicVos.forEach((lane) => {
          const diagram = JSON.parse(lane.diagram);
          nodes.push({
            position: diagram.position,
            id: diagram.id || lane.id,
            size: diagram.size,
            data: {
              ...diagram.data,
              bpnodeid: lane.id,
              label: lane.name,
              type: "LANE",
            },
          });
        });
      }
      return { nodes, edges: [...edges, ...extraEdges] };
    }

    /**
     * 获取流程图数据
     */
    async function getGraphData() {
      const url = props.url ? props.url : getFlowChartUrl();
      const { data } = await $http.get(url);
      // 生成的cell数据渲染到画布中

      graphData.value = transGraphData(data.processGraphicVos[0] || {}, true);
      console.log("graphData", graphData.value);
      // 加延时，避免渲染出问题
      setTimeout(() => {
        graphRef.value?.getGraph()?.zoomToFit({
          padding: 4,
          maxScale: 1,
          minScale: 0.7,
          animation: true,
          easing: "easeCubic",
          duration: 500,
          fitViewPadding: 10,
        });
      }, 10);
    }

    async function nodeClick({ e, x, y, node, view }: any) {
      const { data } = await $http.get(ApiList.getNodeInfo, {
        processInstanceId: props.processInstanceId || processInstanceId.value,
        taskActivityId: node.data.bpnodeid,
      });

      createNodeDetail(
        {
          nodeTitle: node.data.label,
          logs: data?.taskInfoIncludeCommentAndAttachments?.reverse(),
        },
        e,
      );
    }

    function toggleLegend() {
      legendExpand.value = !legendExpand.value;
    }

    onMounted(() => {
      getGraphData();
    });

    return () => (
      <>
        <div class={styles["flow-chart"]}>
          {props.showLegend ? (
            <div class={styles["flow-chart-legend"]}>
              <div class={styles["flow-chart-legend-inner"]}>
                <div class={styles["flow-chart-legend-header"]}>
                  <div class="header-icon" onClick={() => (legendExpand.value = true)}>
                    <kui-icon class="kui-icon-items" />
                  </div>
                  {legendExpand.value && <div>图例</div>}
                  {legendExpand.value && (
                    <div
                      class="header-icon"
                      style="font-size: 12px;color: #999;"
                      onClick={toggleLegend}
                    >
                      <kui-icon class="kui-icon-close" />
                    </div>
                  )}
                </div>
                {(legendExpand.value ? LEGEND_MAP : []).map((legend) => (
                  <div class={[styles["flow-chart-legend-item"], styles[legend.status]]}>
                    <span>{legend.label}</span>
                  </div>
                ))}
              </div>
            </div>
          ) : null}
          <KuiProcessViewer
            ref={graphRef}
            class={styles["kui-process-designer"]}
            auto-resize
            height={props.height}
            show-stencil={false}
            data={graphData.value!}
            grid={{ visible: false }}
            background={{ color: "#fff" }}
            readonly={true}
            showFooter
            onNode:click={nodeClick}
            {...props.processDesignerProps}
          ></KuiProcessViewer>
        </div>
      </>
    );
  },
});
