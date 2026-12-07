import { defineComponent, getCurrentInstance } from "vue";
import { treeCollapsedIcon, treeUnCollapsedIcon } from "../../assets/icons";
import apiList from "../../url.config";
import "./CommonCategoryPanel.scss";
export default defineComponent({
  name: "CommonCategoryPanel",
  emits: ["update:modelValue", "update:category"],
  props: {
    queryUrl: {
      type: String,
      default: apiList.groupTree,
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    /**
     * 是否使用查询数据的根节点，如果为true，则直接使用查询数据作为根节点，否则使用查询数据的第一个节点的children作为数据
     * @type {Boolean} false
     */
    useQueryDataRoot: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { emit }) {
    const { $http } = getCurrentInstance()?.proxy!;
    const category = ref([]);
    const treeRef = ref(null);
    const filterText = ref("");
    const lastValue = ref<number | string | undefined>(undefined);
    const rootCategoryValue = ref<number | string>(-1);

    function handleClickTotal() {
      if (lastValue.value === rootCategoryValue.value) return;
      lastValue.value = rootCategoryValue.value;
      try {
        treeRef.value?.setCurrentNode({});
      } catch (error) {}
      emit("update:modelValue", rootCategoryValue.value);
    }

    function handleNodeClick(data) {
      const value = data?.[props.valueKey];
      if (value === lastValue.value) return;
      lastValue.value = value;
      emit("update:modelValue", value);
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

    onMounted(async () => {
      const { data } = await $http.get(props.queryUrl, { label: "" });
      if (props.useQueryDataRoot) {
        category.value = data;
      } else {
        category.value = data[0].children;
        rootCategoryValue.value = data[0][props.valueKey];
      }
      emit("update:category", category.value);
      lastValue.value = rootCategoryValue.value;
    });

    return () => (
      <kui-field class="common-category-panel">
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
                {
                  <div
                    class={[
                      "root-node",
                      lastValue.value === rootCategoryValue.value && "is-current",
                    ]}
                    onClick={handleClickTotal}
                  >
                    <span class="kui-icon-template-filled root-node-icon"></span>
                    <span class="root-node-text">全部分类</span>
                  </div>
                }
                <el-tree
                  ref={treeRef}
                  data={category.value}
                  highlight-current
                  onNodeClick={handleNodeClick}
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
