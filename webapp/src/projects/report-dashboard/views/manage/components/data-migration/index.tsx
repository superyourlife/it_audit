import { defineComponent, ref } from "vue";
import iconGrouping from "/@/assets/icons/grouping.svg";
import reportImg from "/@/assets/icons/report.svg";
import { useTooltip, useTreeData, useTreeRender, useTreeCheck } from "./hooks";

import "./index.scss";
import { httpClient } from "@szkingdom.koca/template/utils";
import ApiList from "/@/projects/report-dashboard/api";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "CompTree",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["update:modelValue"],
  setup(_, { emit }) {
    const isImport = inject("isImport");
    const { treeProps, treeRef, indent, isGroup, getCheckedNodes } = useTreeRender();
    const { handleMouseenter, handleMouseleave, renderToolTip } = useTooltip();
    const { t } = useI18n();
    const exportLoading = ref(false);

    const { loadNode, treeLoading, treeData } = useTreeData();
    const { renderCheckBtns, selectAll } = useTreeCheck(treeRef);
    const currentNode = ref(null);
    const nodeClick = (row) => {
      currentNode.value = row;
    };

    const isCurrent = (data) => {
      return currentNode.value?.id === data.id;
    };

    const visible = computed({
      get() {
        return _.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const renderTree = () => {
      const loadAttrs = isImport
        ? {
            data: treeData.value,
          }
        : {
            lazy: true,
            load: loadNode,
          };

      return (
        <>
          {renderCheckBtns()}
          <el-tree
            ref={treeRef}
            v-loading={treeLoading.value}
            class="page-tree"
            props={treeProps}
            width="100%"
            indent={indent.value}
            show-checkbox={true}
            node-key="uuid"
            onNodeClick={(row) => nodeClick(row)}
            renderContent={renderNode}
            {...loadAttrs}
          />
        </>
      );
    };

    const renderNode = (_, { node }) => {
      const isGroupNode = isGroup(node.data);

      return (
        <div
          class={["treeNode", isCurrent(node.data) && "current-node"]}
          style={{ maxWidth: `calc(100% - 28px)` }}
        >
          <div class="node-left">
            {
              <div
                class={["node-name", isGroupNode ? "group-name" : "page-name"]}
                onMouseenter={handleMouseenter}
                onMouseleave={handleMouseleave}
              >
                <kui-icon size={14} style={{ marginRight: "6px" }} color="#3261FF">
                  <kui-svg-icon
                    data={isGroupNode ? iconGrouping : reportImg}
                    original
                  ></kui-svg-icon>
                </kui-icon>
                {node.data.label}
              </div>
            }
          </div>
        </div>
      );
    };

    const handleClose = () => {
      selectAll.value = false;
      visible.value = false;
    };
    const handleExport = async () => {
      const data = {
        exportAll: selectAll.value,
      };
      if (!selectAll.value) {
        data.idList = getCheckedNodes().map((item) => item.id);
      }
      exportLoading.value = true;
      await httpClient
        ?.post(ApiList.exportMeta, data, {
          downloadFile: true,
          timeout: 60 * 1000,
        })
        .finally(() => {
          exportLoading.value = false;
        });
      ElMessage.success(t("reportDashboard.manager.exportMetaSuccess"));
      handleClose();
    };

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("reportDashboard.manager.exportMeta")}
          cancelCallback={handleClose}
          okCallback={handleExport}
          destroyOnClose={true}
          loading={exportLoading.value}
        >
          {renderToolTip()}
          {renderTree()}
        </kui-dialog>
      );
    };
  },
});
