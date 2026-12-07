import { defineComponent, reactive, ref, nextTick } from "vue";
import GroupDialog from "../group-dialog";
import GroupDelete from "../group-delete";
import iconGrouping from "/@/assets/icons/grouping.svg";
import { getGroupTree } from "../../apis";
import { More, Edit, Delete, Plus } from "@szkingdom.koca/icons-vue";

import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { usePermissionStoreWithOut } from "@szkingdom.koca/template/store";

// id是string
const ROOT_GROUP_VALUE = "-1";

export default defineComponent({
  components: {
    GroupDialog,
    GroupDelete,
  },
  emits: ["groupChange"],
  setup(props, ctx) {
    const state = reactive({
      treeData: [],
      searchText: "",
    });

    const { t } = useI18n();

    const { isAuth } = usePermissionStoreWithOut();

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
      const { data } = (await getGroupTree()) as any;
      state.treeData = [data] as any;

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
        {
          label: t("manager.group.addBtn"),
          icon: Plus,
          value: "新增",
          disabled: !isAuth("13800010"),
        },
        ...(data.id !== ROOT_GROUP_VALUE
          ? [
              {
                label: t("manager.group.updateBtn"),
                icon: Edit,
                value: "修改",
                disabled: !isAuth("13800010"),
              },
            ]
          : []),
        ...(data.id !== ROOT_GROUP_VALUE
          ? [
              {
                label: t("manager.group.deleteBtn"),
                icon: Delete,
                value: "删除",
                disabled: !isAuth("13800020"),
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
              <kui-svg-icon data={iconGrouping} original></kui-svg-icon>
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
      if (action == "新增") {
        if (groupDialogRef.value) groupDialogRef.value.open(true, data.id);
      } else if (action == "修改") {
        if (groupDialogRef.value)
          groupDialogRef.value.open(false, data.id, {
            groupName: data.groupName,
          });
      } else if (action == "删除") {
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
      const { treeData } = state;

      return (
        <div class="left-container">
          {/* <div class="sub-header">

            <kui-input
              v-model={state.searchText}
              width="100%"
              placeholder="搜索分组名称或代码"
              suffix-icon="Search"
              // onKeyup={(e) => onSearchComfirm(e, true)}
              clearable={true}
              v-slots={{
                append() {
                  // return <kui-button icon={Search} onClick={(e) => onSearchComfirm(e, false)} />;
                },
              }}
            ></kui-input>
          </div> */}
          <div class="content">
            <kui-tree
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
