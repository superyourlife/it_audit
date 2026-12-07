import { defineComponent } from "vue";
import { treeCollapsedIcon, treeUnCollapsedIcon } from "../../assets/icons";
import "./index.scss";
export default defineComponent({
  name: "AsideTree",
  emits: ["update:modelValue"],
  props: {
    data: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    totalNodeValue: {
      type: [String, Number],
      default: "",
    },
  },
  setup(props, { emit }) {
    const treeRef = ref(null);
    const isTotal = ref(true);
    const filterText = ref("");
    const currentNodeValue = ref("");

    function nodeClick(data) {
      const value = data?.[props.valueKey] ?? props.totalNodeValue;
      isTotal.value = !data?.[props.valueKey];
      try {
        if (isTotal.value) {
          treeRef.value?.setCurrentNode({});
        }
      } catch (error) {}
      if (value !== currentNodeValue.value) {
        currentNodeValue.value = value;
        emit("update:modelValue", value);
      }
    }

    function isLeaf(data) {
      return !data.children || data.children.length === 0;
    }

    watch(filterText, (val) => {
      treeRef.value!.filter(val);
    });

    function handleFilterNode(value, data) {
      if (!value) return true;
      return data[props.labelKey].includes(value);
    }

    const renderNode = ({ data, node }) => {
      let icon = null;
      if (node.level === 1) {
        icon =
          node.expanded && data.children && data.children.length
            ? treeUnCollapsedIcon
            : treeCollapsedIcon;
      }
      return (
        <>
          {icon ? (
            <kui-svg-icon data={icon} />
          ) : (
            <span class="kui-icon-fourpetal aside-tree-node-icon"></span>
          )}
          <span>{data[props.labelKey]}</span>
        </>
      );
    };

    return () => (
      <kui-field class="aside-tree">
        {{
          default: () => (
            <>
              <kui-input
                v-model={filterText.value}
                width="100%"
                placeholder="请输入"
                suffix-icon="kui-icon-search"
              ></kui-input>
              <kui-scrollbar>
                <div
                  class={["total-btn", isTotal.value && "is-current"]}
                  onClick={() => nodeClick(null)}
                >
                  <span class="kui-icon-template-filled total-btn-icon"></span>
                  <span class="total-btn-text">全部分类</span>
                </div>
                <el-tree
                  ref={treeRef}
                  data={props.data}
                  highlight-current
                  onNodeClick={nodeClick}
                  default-expand-all
                  expand-on-click-node={false}
                  node-key={props.valueKey}
                  props={{ label: props.labelKey, isLeaf: isLeaf }}
                  filter-node-method={handleFilterNode}
                >
                  {{
                    default: renderNode,
                    empty: () => <div></div>,
                  }}
                </el-tree>
              </kui-scrollbar>
            </>
          ),
        }}
      </kui-field>
    );
  },
});
