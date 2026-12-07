import { defineComponent, ref } from "vue";
import iconGrouping from "/@/assets/icons/grouping.svg";
import { useTooltip, useTreeData, useTreeRender, useTreeCheck } from "./hooks";

import "./index.scss";
import { httpClient } from "@szkingdom.koca/template/utils";
import { ElMessage } from "element-plus";
import { exportDatasourceMeta } from "../../api/api";
import { useI18n } from '@szkingdom.koca/template/hooks';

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
    const { t } = useI18n();
    const { treeProps, treeRef, indent, isGroup, getCheckedNodes } = useTreeRender();
    const { handleMouseenter, handleMouseleave, renderToolTip } = useTooltip();
    const exportLoading = ref(false);

    const { treeLoading, treeData } = useTreeData();
    const { renderCheckBtns, selectAll } = useTreeCheck(treeRef);
    const currentNode = ref<{ id: string } | null>(null);
    const nodeClick = (row) => {
      currentNode.value = row;
    };

    const isCurrent = (data: any) => {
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
      return (
        <>
          {renderCheckBtns()}
          <el-tree
            ref={treeRef}
            v-loading={treeLoading.value}
            data={treeData.value}
            class="page-tree"
            props={treeProps}
            width="100%"
            indent={indent.value}
            show-checkbox={true}
            node-key="id"
            onNodeClick={(row) => nodeClick(row)}
            renderContent={renderNode}
          />
        </>
      );
    };

    const dynamicSrc = (imageName) => {
      const re = new URL(`../../images/db/${imageName}`, import.meta.url);
      return re.href;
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
                {isGroupNode ? (
                  <kui-icon size={14} style={{ marginRight: "6px" }} color="#3261FF">
                    <kui-svg-icon data={iconGrouping} original></kui-svg-icon>
                  </kui-icon>
                ) : (
                  <img src={dynamicSrc(node.data.logo)} />
                )}
                {node.data.name}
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
      const data: any = {
        exportAll: selectAll.value,
      };
      if (!selectAll.value) {
        data.idList = getCheckedNodes().map((item: any) => item.id);
      }
      exportLoading.value = true;
      await httpClient
        ?.post(exportDatasourceMeta, data, {
          downloadFile: true,
          timeout: 60 * 1000,
        })
        .finally(() => {
          exportLoading.value = false;
        });
      ElMessage.success(t('datasource.common.exportSuccess'));
      handleClose();
    };

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t('datasource.dataMigration.exportMetadata')}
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
