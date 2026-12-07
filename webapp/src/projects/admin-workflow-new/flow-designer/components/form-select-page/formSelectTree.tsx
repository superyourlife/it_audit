/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2023-10-17 19:08:29
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-06-22 11:27:40
 * @Description:
 * @FilePath: /admin-workflow-new/src/projects/admin-workflow-new/flow-designer/components/form-select-page/formSelectTree.tsx
 */
import { defineComponent } from "vue";
import { categorySmallOpen, categorySmall, formCategory } from "../../../assets/icons";

export default defineComponent({
  name: "formSelectTree",
  props: {
    data: {
      type: Array,
      default: () => [],
    },
  },
  setup(props, { expose, emit }) {
    const tree = ref(null);

    function nodeClick(data, node, tree, e) {
      emit("update:groupId", data.value);
    }

    expose({
      tree,
    });

    const renderNode = ({ data, node }) => {
      let icon = null;
      if (node.level === 1) {
        icon =
          node.expanded && data.children && data.children.length
            ? categorySmallOpen
            : categorySmall;
      } else {
        icon = formCategory;
      }
      return (
        <>
          <kui-svg-icon data={icon} original class="mr-6px"></kui-svg-icon>
          <span>{data.label}</span>
        </>
      );
    };
    return () => (
      <>
        <div class={"form-select-tree"}>
          <div class={"top"}>
            <span>全部分组</span>
            <span>{props.data.length}</span>
          </div>
          <el-tree
            ref={tree}
            data={props.data}
            node-key="value"
            highlight-current
            onNodeClick={nodeClick}
          >
            {{
              default: renderNode,
            }}
          </el-tree>
        </div>
      </>
    );
  },
});
