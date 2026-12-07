import { defineComponent, reactive, ref, nextTick } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import GroupDialog from "../group-dialog";
import GroupDelete from "../group-delete";
import { getGroupTree } from "../../apis";
import { More, Edit, Delete, Plus } from "@szkingdom.koca/icons-vue";
import Grouping from "/@/projects/report-dashboard/assets/img/grouping.svg";

import "./index.scss";

// id是string
const ROOT_GROUP_VALUE = "-1";

export default defineComponent({
  components: {
    GroupDialog,
    GroupDelete,
  },
  emits: ["groupChange"],
  setup(props, ctx) {
    const { t } = useI18n();
    const state = reactive({
      treeData: [],
      searchText: "",
      treeKey: 0,
    });

    const DEFAULT_GROUP_ID = -999;
    let selectGroupId = DEFAULT_GROUP_ID;

    const treeRef = ref<any>(null);

    const getFirstNode = () => {
      if (state.treeData && state.treeData.length > 0) {
        const root = state.treeData[0];
        if (root.children && root.children.length > 0) {
          selectGroupId = root.children[0].id;
        } else {
          selectGroupId = root.id;
        }
      }
    };

    const setTreeData = async () => {
      const { data } = (await getGroupTree({})) as any;
      state.treeData = [data] as any;
      state.treeKey++; // 更新key强制重新渲染

      if (selectGroupId == DEFAULT_GROUP_ID) {
        getFirstNode();
        ctx.emit("groupChange", selectGroupId);
      }
      nextTick(() => {
        if (treeRef.value) {
          treeRef.value.setCurrentKey(selectGroupId);
        }
      });
    };

    setTreeData();

    const handleCreate = async (currentId: number) => {
      selectGroupId = currentId;

      await setTreeData();

      ctx.emit("groupChange", currentId);
    };

    const handleDelete = async () => {
      selectGroupId = DEFAULT_GROUP_ID;

      await setTreeData();

      ctx.emit("groupChange", selectGroupId);
    };

    const renderContent = (h: any, { node, data }: any) => {
      const blank = (node.level - 1) * 2 + 100 + "px";
      const actionItems = [
        { label: t("reportDashboard.manage.leftContainer.add"), icon: Plus, value: "add" },
        ...(data.id !== ROOT_GROUP_VALUE
          ? [
              {
                label: t("reportDashboard.manage.leftContainer.edit"),
                icon: Edit,
                value: "edit",
              },
            ]
          : []),
        ...(data.id !== ROOT_GROUP_VALUE
          ? [
              {
                label: t("reportDashboard.manage.leftContainer.delete"),
                icon: Delete,
                value: "delete",
              },
            ]
          : []),
      ];
      const handleDropdownCommand = (type, data, e?: MouseEvent) => {
        e?.stopPropagation?.();
        handleAction(type, data);
      };
      return (
        <div class="custom-tree-node-content">
          <div class="custom-tree-node-content-label" style={{ width: `calc(100% - ${blank})` }}>
            <kui-icon size={14} style={{ marginRight: "6px" }} color="#3261FF">
              <img src={Grouping} />
            </kui-icon>
            <span class="text" style={{ flexBasis: `calc(100% - ${blank})` }}>
              {data.groupName}
            </span>
          </div>
          <div class="custom-tree-node-content-tool">
            <div class="tool-right">
              <kui-dropdown
                items={actionItems}
                size="small"
                onCommand={(type, e) => handleDropdownCommand(type, data, e)}
              >
                <kui-icon size={13} onClick={(e) => e.stopPropagation()}>
                  <More />
                </kui-icon>
              </kui-dropdown>
            </div>
          </div>
        </div>
      );
    };

    const groupDialogRef = ref<any>(null);
    const groupDeleteRef = ref<any>(null);

    const groupState = reactive({
      id: "",
      groupName: "",
      aliasName: "",
    });

    const handleAction = (action, data) => {
      if (action == "add") {
        if (groupDialogRef.value) groupDialogRef.value.open(true, data.id);
      } else if (action == "edit") {
        if (groupDialogRef.value)
          groupDialogRef.value.open(false, data.id, {
            groupName: data.groupName,
          });
      } else if (action == "delete") {
        if (data.id === ROOT_GROUP_VALUE) return;
        if (groupDeleteRef.value) groupDeleteRef.value.open(data);
      }
    };

    const handleNodeClick = (data) => {
      selectGroupId = data.id;
      // 通知右侧，切换数据
      ctx.emit("groupChange", data.id);
    };

    return () => {
      const { treeData, treeKey } = state;

      return (
        <div class="left-container">
          <div class="content">
            <kui-tree
              key={treeKey}
              ref={treeRef}
              data={treeData}
              node-key="value"
              size="small"
              default-expand-all={true}
              render-content={renderContent}
              expand-on-click-node={false}
              onNodeClick={handleNodeClick}
            ></kui-tree>
          </div>
          <group-dialog ref={groupDialogRef} id={groupState.id} onCreate={handleCreate} />
          <group-delete ref={groupDeleteRef} id={groupState.id} onDelete={handleDelete} />
        </div>
      );
    };
  },
});
