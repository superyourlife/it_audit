import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "TreeBox",
  props: {
    data: {
      type: Array,
      default: () => [],
    },
    title: {
      type: String,
      default: "",
    },
    currentNodeKey: {
      type: Array,
      default: [],
    },
    lazy: {
      type: Boolean,
      default: false,
    },
    load: {
      type: Function,
      default: null,
    },
  },
  emits: ["nodeClick", "dbClick"],
  setup(props, { emit }) {
    const handleNodeDbClick = (data) => {
      if (data.disabled) {
        return;
      }
      emit("dbClick", data);
    };
    const renderNode = (h: any, { data }: any) => {
      return (
        <div class="expr-option-node" onDblclick={() => handleNodeDbClick(data)}>
          <div class="label">
            <span class="name"> {data.name}</span>
          </div>
        </div>
      );
    };
    const handleNodeClick = (node) => {
      emit("nodeClick", node);
    };
    return () => {
      return (
        <div class="tree-box">
          <div class="title">{props.title}</div>
          <div class="wrap">
            <kui-tree
              class="expr-tree"
              data={props.data}
              lazy={props.lazy}
              load={props.load}
              props={{
                isLeaf: "leaf",
              }}
              node-key="code"
              highlight-current={true}
              default-expand-all={!props.lazy}
              current-node-key={props.currentNodeKey}
              expand-on-click-node={false}
              render-content={renderNode}
              onNodeClick={(data: any) => handleNodeClick(data)}
            />
          </div>
        </div>
      );
    };
  },
});
