import { defineComponent, ref } from "vue";
import { Plus, Edit, Delete, Move, More, Search } from "@szkingdom.koca/icons-vue";
import { useTooltip, useExpand } from "../../hooks";
import { querySubjectTree } from "../../service";
import OperatorsGroup from "./node-operators/operators-group";
import OperatorsSubject from "./node-operators/operators-subject";
import { NodeTypes } from "./types";
import { traverse, dfsCollect, dfsFilter } from "../../utils";
import "./index.scss";
import { debounce, omit, cloneDeep } from "lodash-es";
import { SvgIcon } from "../../components";
import { usePermission } from "@szkingdom.koca/template/hooks";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "SubjectTree",
  props: ["treeHeight"],
  emits: ["node-click", "create-subject", "edit-subject", "delete-subject", "rename-success"],
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const ROOT_GROUP_ID = "-1";
    const treeRef = ref();
    const treeLoading = ref(false);
    const treeData = ref<any[]>([]);
    const currentNode = ref<any>(null);
    const groupActionsRef = ref();
    const subjectActionsRef = ref();
    const filterValue = ref("");
    const { isAuth } = usePermission();

    const { expandedKeys, onNodeExpand, onNodeCollapse } = useExpand(treeRef, []);
    const { ToolTip, renderSingletonToolTip } = useTooltip();

    const deleteDisable = computed(() => {
      if (isAuth("13500020")) {
        return false;
      }
      return true;
    });

    const addDisable = computed(() => {
      if (isAuth("13500010")) {
        return false;
      }
      return true;
    });

    const scrollbarHeight = computed(() => {
      if (props.treeHeight) {
        return `${props.treeHeight - 42}px`;
      }
      return "100%";
    });

    const queryGroupTree = async () => {
      const transNode = (node, parentId = ROOT_GROUP_ID) => {
        let finalNode;
        let subjectChildren = [];
        let groupChildren = [];

        if (node.subjectList) {
          subjectChildren = node.subjectList.map((item) => ({
            ...item,
            type: NodeTypes.SUBJECT,
            parentId: node.id,
          }));
        }

        if (node.groupList) {
          groupChildren = node.groupList.map((item) => transNode(item, node.id));
        }

        finalNode = omit(node, ["groupList", "subjectList"]);
        finalNode.type = NodeTypes.GROUP;
        finalNode.children = [...groupChildren, ...subjectChildren];
        finalNode.parentId = parentId;

        return finalNode;
      };

      try {
        treeLoading.value = true;
        const data = await querySubjectTree();
        treeData.value = [...transNode(data[0]).children];
      } catch (error) {
      } finally {
        treeLoading.value = false;
      }
    };

    const onEditSuccess = (id, newName) => {
      emit("rename-success", id, newName);
      queryGroupTree();
    };

    const onNodeClick = (row) => {
      currentNode.value = row;
      emit("node-click", row);
    };

    const onFilterNode = (value, data) => {
      if (!value) {
        return true;
      } else {
        const filterKeys = ["groupName", "subjectName"];
        return filterKeys.some((key) => (data[key] || "").includes(value));
      }
    };

    /**
     * 根据树结构和当前操作的节点，得到移动的目标分组
     * @param tree
     * @param nodeData
     * @returns
     */
    const filterCanMoveGroups = (tree, nodeData) => {
      const treeWithDummyRoot = [
        {
          id: ROOT_GROUP_ID,
          type: NodeTypes.GROUP,
          groupName: t("reportSubject.subjectTree.rootName"),
          children: cloneDeep(tree),
        },
      ];
      const filterGroupTree = dfsFilter(treeWithDummyRoot, (node) => node.type === NodeTypes.GROUP);

      // 目标分组排除: 当前分组、父分组、后代分组节点
      const descendantsIds =
        dfsCollect(
          nodeData,
          (node) => node.type === NodeTypes.GROUP,
          (node) => node.id
        ) || [];
      const ignoreIds = [nodeData.id, nodeData.parentId, ...descendantsIds];
      traverse(filterGroupTree, (node) => {
        if (ignoreIds.includes(node.id)) {
          node.disabled = true;
        }
      });

      return filterGroupTree;
    };

    const handleAddRootGroup = () => {
      groupActionsRef.value?.handleAdd({
        groupName: t("reportSubject.subjectTree.rootName"),
        id: ROOT_GROUP_ID,
      });
    };

    const handleAddRootSubject = () => {
      emit("create-subject", ROOT_GROUP_ID);
    };

    const handleAddSubject = (groupId) => {
      if (addDisable.value) {
        ElMessage.warning(t("reportSubject.subjectTree.noAddPermission"));
        return;
      }
      emit("create-subject", groupId);
    };

    const handleEditSubject = (e: MouseEvent, id) => {
      if (addDisable.value) {
        ElMessage.warning(t("reportSubject.subjectTree.noEditPermission"));
        return;
      }
      e.stopPropagation();
      emit("edit-subject", id);
    };

    const handleGroupOperation = (type, data) => {
      switch (type) {
        case "addSubGroup":
          groupActionsRef.value?.handleAdd(data);
          break;
        case "rename":
          groupActionsRef.value?.handleEdit(data);
          break;
        case "move":
          const filterGroups = filterCanMoveGroups(treeData.value, data);
          groupActionsRef.value?.handleMove(data, filterGroups);
          break;
        case "detete":
          groupActionsRef.value?.handleDelete(data);
          break;
      }
    };

    const handleSubjectOperation = (type, data) => {
      switch (type) {
        case "rename":
          subjectActionsRef.value?.handleEdit(data);
          break;
        case "move":
          const filterGroups = filterCanMoveGroups(treeData.value, data);
          subjectActionsRef.value?.handleMove(data, filterGroups);
          break;
        case "detete":
          subjectActionsRef.value?.handleDelete(data);
          break;
        case "copy":
          subjectActionsRef.value?.handleCopy(data);
          break;
      }
    };

    const renderNode = (_, { data }) => {
      const isGroup = data.type === NodeTypes.GROUP;

      const groupLabel = (
        <>
          <SvgIcon name="folder" />
          <ToolTip class="label">{data.groupName}</ToolTip>
        </>
      );
      const subjectLabel = (
        <>
          <SvgIcon name="file" />
          <ToolTip class="label"> {data.subjectName}</ToolTip>
        </>
      );

      const groupOperators = () => {
        const items = [
          { label: t("reportSubject.subjectTree.addSubGroup"), icon: Plus, value: "addSubGroup", disabled: addDisable.value },
          { label: t("reportSubject.subjectTree.rename"), icon: Edit, value: "rename", disabled: addDisable.value },
          { label: t("reportSubject.subjectTree.move"), icon: Move, value: "move", disabled: addDisable.value },
          { label: t("reportSubject.subjectTree.delete"), icon: Delete, value: "detete", disabled: deleteDisable.value },
        ];

        return (
          <>
            <ToolTip
              class="icon-create-subject"
              tip={t("reportSubject.subjectTree.createSubjectTip")}
              onClick={() => handleAddSubject(data.id)}
            >
              <kui-icon size={13}>
                <Plus />
              </kui-icon>
            </ToolTip>

            <kui-dropdown
              items={items}
              onCommand={(type) => handleGroupOperation(type, data)}
            >
              <kui-icon size={13}>
                <More />
              </kui-icon>
            </kui-dropdown>
          </>
        );
      };

      const subjectOperators = () => {
        const items = [
          // { label: "复制", icon: Copy, value: "copy" },
          { label: t("reportSubject.subjectTree.rename"), icon: Edit, value: "rename", disabled: addDisable.value },
          { label: t("reportSubject.subjectTree.move"), icon: Move, value: "move", disabled: addDisable.value },
          { label: t("reportSubject.subjectTree.delete"), icon: Delete, value: "detete", disabled: deleteDisable.value },
        ];

        return (
          <>
            <ToolTip
              class="icon-edit-subject"
              tip={t("reportSubject.subjectTree.editSubjectTip")}
              onClick={(e) => handleEditSubject(e, data.id)}
            >
              <kui-icon size={13}>
                <Edit />
              </kui-icon>
            </ToolTip>

            <kui-dropdown
              items={items}
              onCommand={(type) => handleSubjectOperation(type, data)}
            >
              <kui-icon size={13}>
                <More />
              </kui-icon>
            </kui-dropdown>
          </>
        );
      };

      return (
        <div class="tree-node">
          <div class="node-left">{isGroup ? groupLabel : subjectLabel}</div>
          <div class="node-actions">{isGroup ? groupOperators() : subjectOperators()}</div>
        </div>
      );
    };

    watch(
      filterValue,
      debounce((nv) => {
        treeRef.value?.filter(nv);
      }, 150)
    );

    const onDeleteSuccess = (id) => {
      queryGroupTree();
      emit("delete-subject", id);
    };

    onBeforeMount(() => {
      queryGroupTree();
    });

    const updateNodeInTree = (nodeId, updatedData) => {
      const updateNode = (nodes) => {
        for (let i = 0; i < nodes.length; i++) {
          if (nodes[i].id === nodeId) {
            // 更新节点数据，保持引用关系
            Object.assign(nodes[i], updatedData);
            return true;
          }
          if (nodes[i].children && nodes[i].children.length > 0) {
            if (updateNode(nodes[i].children)) {
              return true;
            }
          }
        }
        return false;
      };

      updateNode(treeData.value);
    };

    expose({
      refreshTree() {
        queryGroupTree();
      },
      updateNodeInTree,
    });

    return () => {
      return (
        <div class="rs-subject-tree">
          <div class="filters-area">
            <kui-input
              v-model={filterValue.value}
              placeholder={t("reportSubject.subjectTree.searchSubjectPlaceholder")}
              suffix-icon={Search}
            />
            <kui-button
              type="default"
              auth="13500010"
              onClick={handleAddRootGroup}
            >
              <SvgIcon name="new-folder" />
            </kui-button>
            <kui-button
              type="default"
              auth="13500010"
              onClick={handleAddRootSubject}
            >
              <SvgIcon name="new-file" />
            </kui-button>
          </div>

          <el-scrollbar
            max-height={scrollbarHeight.value}
            style={{ height: "calc(100% - 42px)" }}
          >
            <el-tree
              v-loading={treeLoading.value}
              ref={treeRef}
              data={treeData.value}
              indent={16}
              node-key="id"
              expand-on-click-node={false}
              default-expanded-keys={expandedKeys.value}
              renderContent={renderNode}
              filter-node-method={onFilterNode}
              onNodeClick={onNodeClick}
              onNodeExpand={onNodeExpand}
              onNodeCollapse={onNodeCollapse}
            />
          </el-scrollbar>
          {renderSingletonToolTip({
            placement: "bottom",
          })}

          <OperatorsGroup
            ref={groupActionsRef}
            onSuccess={queryGroupTree}
          />
          <OperatorsSubject
            ref={subjectActionsRef}
            onEditSuccess={onEditSuccess}
            onMoveSuccess={queryGroupTree}
            onDeleteSuccess={onDeleteSuccess}
            onCopySuccess={queryGroupTree}
          />
        </div>
      );
    };
  },
});
