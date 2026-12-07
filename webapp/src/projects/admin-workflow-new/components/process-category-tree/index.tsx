import { defineComponent, onMounted } from "vue";
import { treeCollapsedIcon, treeUnCollapsedIcon } from "../../assets/icons";
import "./index.scss";
import ApiList from "../../url.config";
export default defineComponent({
  name: "ProcessCategoryTree",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    showSearch: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { emit, expose }) {
    const { $http } = getCurrentInstance()?.proxy!;
    const treeRef = ref(null);
    const categoryList = ref<any[]>([]);
    const isTotal = ref(true);
    const filterText = ref("");

    function nodeClick(data) {
      const categoryId = data?.categoryId ?? "";
      isTotal.value = false;
      try {
        if (!categoryId) {
          isTotal.value = true;
          treeRef.value?.setCurrentNode({});
        }
      } catch (error) {}
      emit("update:category", categoryId);
    }

    function isLeaf(data, node) {
      return !data.children || data.children.length === 0;
    }

    async function getCategoryList() {
      const { data } = await $http.post(ApiList.categoryList, { type: "workflow" });
      categoryList.value = data;
      emit("update:category-list", data);
    }

    watch(filterText, (val) => {
      treeRef.value!.filter(val);
    });
    function handleFilterNode(value, data) {
      if (!value) return true;
      return data.categoryName.includes(value);
    }

    onMounted(() => {
      getCategoryList();
    });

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
            <span class="kui-icon-fourpetal category-icon"></span>
          )}
          <span>{data.categoryName}</span>
        </>
      );
    };

    return () => (
      <kui-field class="process-category-tree">
        {{
          default: () => (
            <>
              {props.showSearch && (
                <kui-input
                  v-model={filterText.value}
                  width="100%"
                  placeholder="定位分类"
                  suffix-icon="kui-icon-search"
                ></kui-input>
              )}
              <kui-scrollbar>
                <div
                  class={["total-category-btn", isTotal.value && "is-current"]}
                  onClick={() => nodeClick(null)}
                >
                  <span class="kui-icon-template-filled total-category-btn-icon"></span>
                  <span class="total-category-btn-text">全部分类</span>
                </div>
                <el-tree
                  ref={treeRef}
                  data={categoryList}
                  highlight-current
                  onNodeClick={nodeClick}
                  default-expand-all
                  expand-on-click-node={false}
                  node-key="categoryId"
                  props={{ label: "categoryName", isLeaf: isLeaf }}
                  filter-node-method={handleFilterNode}
                >
                  {{
                    default: renderNode,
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
