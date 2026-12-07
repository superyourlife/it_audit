/**
 * 节点选择器
 * 用于选择某个节点之前的节点或者之后的节点
 */
import { defineComponent, type PropType, inject } from "vue";
import { isFunction, uniq } from "lodash-es";

const NODE_TYPE_MAP = {
  START: "START",
  END: "END",
};

type Node = {
  data: {
    bpnodeid: string;
    label: string;
    type: string;
  };
  id: string;
};
export default defineComponent({
  name: "NodeSelector",
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    type: {
      type: String as PropType<"all" | "previous" | "next" | "nextSibling">,
      required: true,
      default: "next",
    },
    current: {
      type: String,
      required: true,
    },
    multiple: {
      type: Boolean,
      default: true,
    },
    filterMethod: {
      type: Function,
      default: undefined,
    },
    includeTypeList: {
      type: Array,
      default: () => [],
    },
    excludeTypeList: {
      type: Array,
      default: () => [],
    },
    includeStart: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { attrs, emit }) {
    const processRef = inject("PROCESS_REF");

    const options = ref<{ label: string; value: string }[]>([]);

    const graphData = reactive<{ nodes: Node[]; edges: any[] }>({
      nodes: [],
      edges: [],
    });

    const modelValue = computed({
      get() {
        if (props.multiple) {
          return Array.isArray(props.modelValue) ? props.modelValue : [];
        }
        return props.modelValue;
      },
      set(val: string[] | string) {
        emit("update:modelValue", toRaw(val));
      },
    });

    // const includeTypeList = (node: Node) => {
    //   const res = [];
    // };

    const startNodeIds = computed(() =>
      graphData.nodes
        .filter((node) => node.data.type === NODE_TYPE_MAP.START)
        .map((node) => node.id)
    );

    const excludeNodeIdList = computed((node: Node) => {
      let res = [];
      if (!props.includeStart) {
        res = startNodeIds.value.reduce((prev, cur) => {
          return prev.concat(getNextSiblingNodes(cur));
        }, []);
      }
      return res;
    });

    watch(
      () => props.current,
      () => {
        // 初始化，回显选中的节点的值
        getGraphData();
        // 重新获取数据，过滤节点（已选中的节点可能被删除的情况，必须要重新点击到该节点才会）
        refreshModelValue();
        options.value = graphData.nodes.map((node) => ({
          label: node.data.label,
          value: node.data.bpnodeid,
        }));
      },
      {
        immediate: true,
      }
    );

    function refreshModelValue() {
      let nodeMap = new Map();
      graphData.nodes.forEach((node: Node) => {
        nodeMap.set(node.data.bpnodeid, node);
      });
      if (!props.multiple) {
        if (!nodeMap.has(props.modelValue)) {
          modelValue.value = "";
        }
      } else {
        if (!Array.isArray(props.modelValue)) {
          modelValue.value = [];
        }
        const res = props.modelValue?.filter?.((id) => nodeMap.has(id)) ?? [];
        if (res.length !== props.modelValue.length) {
          modelValue.value = res;
        }
      }
      nodeMap.clear();
      nodeMap = null;
    }

    function getPreviousNodes(nodeid, visited, tempNodes) {
      if (visited.has(nodeid)) {
        return tempNodes;
      }
      visited.add(nodeid);
      const sourceCellIds = graphData.edges
        .filter((edge) => edge.target.cell === nodeid)
        .map((edge) => edge.source.cell);
      if (sourceCellIds.length === 0) {
        return tempNodes;
      }
      tempNodes.push(...sourceCellIds);
      sourceCellIds.forEach((id) => {
        tempNodes.push(...getPreviousNodes(id, visited, []));
      });
      return tempNodes;
    }

    function getNextNodes(nodeid, visited, tempNodes) {
      if (visited.has(nodeid)) {
        return tempNodes;
      }
      visited.add(nodeid);
      const targetCellIds = graphData.edges
        .filter((edge) => edge.source.cell === nodeid)
        .map((edge) => edge.target.cell);
      if (targetCellIds.length === 0) {
        return tempNodes;
      }
      tempNodes.push(...targetCellIds);
      targetCellIds.forEach((id) => {
        tempNodes.push(...getNextNodes(id, visited, []));
      });
      return tempNodes;
    }

    function getNextSiblingNodes(nodeid) {
      return graphData.edges
        .filter((edge) => edge.source.cell === nodeid)
        .map((edge) => edge.target.cell);
    }

    function getGraphData() {
      const data = processRef.value
        ?.getGraph()
        ?.toJSON()
        .cells.reduce(
          (acc, cur) => {
            if (cur.shape === "edge") {
              acc.edges.push(cur);
            } else {
              acc.nodes.push(cur);
            }
            return acc;
          },
          { nodes: [], edges: [] }
        );
      graphData.edges = data?.edges ?? [];
      graphData.nodes = data?.nodes ?? [];
    }

    function filterNode(node: Node) {
      console.log(node);
      if ([NODE_TYPE_MAP.START, NODE_TYPE_MAP.END].includes(node.data.type))
        return false;
      if (props.filterMethod && isFunction(props.filterMethod)) {
        return props.filterMethod(node);
      }
      const isExclude = excludeNodeIdList.value.includes(node.id);
      if (isExclude) return false;

      if (props.excludeTypeList.length) {
        const isExclude = props.excludeTypeList.includes(node.data.type);
        if (isExclude) return false;
      }
      if (props.includeTypeList.length) {
        return props.includeTypeList.includes(node.data.type);
      }
      // 默认所有节点都可选
      return true;
    }

    async function initOptions() {
      getGraphData();
      let visited: any = new Set();
      let tempIds: string[] = [];
      switch (props.type) {
        case "all":
          tempIds = graphData.nodes.map((node) => node.id);
          break;
        case "previous":
          getPreviousNodes(props.current, visited, tempIds);
          break;
        case "next":
          getNextNodes(props.current, visited, tempIds);
          break;
        case "nextSibling":
          tempIds = getNextSiblingNodes(props.current);
          break;
      }
      options.value = uniq(tempIds)
        .map((id) => {
          return graphData.nodes.find((node) => node.id === id);
        })
        .filter((node: Node) => filterNode(node))
        .map((node: Node) => ({
          label: node.data.label,
          value: node.data.bpnodeid,
        }));
      visited = null;
    }

    function handleVisibleChange(visible: boolean) {
      if (!visible) {
        return;
      }
      initOptions();
    }

    return () => (
      <kui-select
        v-model={modelValue.value}
        onVisibleChange={handleVisibleChange}
        options={options.value}
        multiple={props.multiple}
        label-key={["label", "value"]}
        collapse-tags
        collapse-tags-tooltip={false}
        all-tags-tooltip={true}
        check-all
        filterable
        clearable
        {...attrs}
      ></kui-select>
    );
  },
});
