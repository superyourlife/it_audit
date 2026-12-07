import { defineComponent, ref } from "vue";
import { Delete, MoreFilled, Search } from "@szkingdom.koca/icons-vue";
import { debounce, omit } from "lodash-es";
import SvgIcon from "/@/projects/report-spreadsheet/components/svg-icon";
import { useTooltip, useExpand } from "/@/projects/report-spreadsheet/hooks";
import { NodeTypes } from "./types";
import "./index.scss";
import { queryDataSubjectFieldList, queryDataSubjectTree } from "../../../apis";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "SubjectTree",
  props: ["type", "data", "draggable"],
  emits: ["node-click", "configure-params", "remove-subject", "configure-sort"],
  setup(props, { emit }) {
    const treeRef = ref();
    const treeData = ref<any[]>([]);
    const treeLoading = ref(false);
    const currentNode = ref<any>(null);
    const filterValue = ref("");
    const renderKey = ref(Math.random());
    const { t } = useI18n();

    const isGroupSubjectTree = computed(() => props.type === "group-subject");
    // const filterable = computed(() => isGroupSubjectTree.value);
    const { expandedKeys, onNodeExpand, onNodeCollapse } = useExpand(treeRef, []);
    const { ToolTip, renderSingletonToolTip } = useTooltip();

    const queryGroupTree = async () => {
      const transNode = (node, parentId = -1) => {
        let finalNode;
        let subjectChildren = [];
        let groupChildren = [];

        if (node.subjectList) {
          subjectChildren = node.subjectList.map((item) => ({
            ...item,
            type: NodeTypes.SUBJECT,
          }));
        }

        if (node.groupList) {
          groupChildren = node.groupList.map((item) => transNode(item, node.id));
        }

        finalNode = omit(node, ["groupList", "subjectList"]);
        finalNode.type = NodeTypes.GROUP;
        finalNode.children = [...groupChildren, ...subjectChildren];

        return finalNode;
      };

      try {
        treeLoading.value = true;
        const { data } = await queryDataSubjectTree();
        treeData.value = [...transNode(data[0]).children];
      } catch (error) {
      } finally {
        treeLoading.value = false;
      }
    };

    const loadSubjectFieldTree = async (node, resolve) => {
      if (node.level === 0) {
        return resolve(props.data || []);
      }
      if (node.level >= 1) {
        const { data } = await queryDataSubjectFieldList({
          id: node.data.id,
        });
        return resolve(
          data.map((item) => {
            return {
              id: item.id,
              fieldName: item.fieldName,
              type: NodeTypes.FIELD,
              isLeaf: true,
            };
          }),
        );
      }
    };

    const onNodeClick = (row) => {
      currentNode.value = row;
      emit("node-click", row);
    };

    const onFilterNode = (value, data) => {
      if (!value) {
        return true;
      } else {
        const filterKeys = ["groupName", "subjectName", "fieldName"];
        return filterKeys.some((key) => (data[key] || "").includes(value));
      }
    };

    const handleConfigureParams = (data) => {
      // e.stopPropagation();
      emit("configure-params", data);
    };

    const handleRemoveSubject = (e, id) => {
      e.stopPropagation();
      emit("remove-subject", id);
    };

    const renderNode = (_, { data }) => {
      const isGroup = data.type === NodeTypes.GROUP;
      const isField = data.type === NodeTypes.FIELD;
      const isSubject = data.type === NodeTypes.SUBJECT;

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

      const fieldLabel = (
        <>
          <SvgIcon name="field" />
          <ToolTip class="label"> {data.fieldName}</ToolTip>
        </>
      );

      const handleCommand = (command, data) => {
        switch (command) {
          case "param":
            handleConfigureParams(data);
            break;
          case "sort":
            emit("configure-sort", data);
            break;
        }
      };

      const subjectOperators = () => {
        const items = [
          { label: t("attr.dataSubject.param"), icon: "kui-icon-setting", value: "param" },
          { label: t("attr.dataSubject.sort"), icon: "kui-icon-sort", value: "sort" },
        ];
        return (
          <>
            <kui-dropdown items={items} onCommand={(type) => handleCommand(type, data)}>
              <kui-icon>
                <MoreFilled />
              </kui-icon>
            </kui-dropdown>

            <ToolTip
              class="icon-edit-subject"
              tip={t("attr.dataSubject.remove")}
              onClick={(e) => handleRemoveSubject(e, data.id)}
            >
              <kui-icon size={13}>
                <Delete />
              </kui-icon>
            </ToolTip>
          </>
        );
      };

      return (
        <div class="tree-node">
          <div class="node-left">{isGroup ? groupLabel : isField ? fieldLabel : subjectLabel}</div>

          {isSubject && <div class="node-actions">{subjectOperators()}</div>}
        </div>
      );
    };

    watch(
      filterValue,
      debounce((nv) => {
        treeRef.value?.filter(nv);
      }, 150),
    );

    watch(
      () => props.data?.length,
      () => {
        renderKey.value = Math.random();
      },
    );

    onBeforeMount(() => {
      if (props?.type === "group-subject") {
        queryGroupTree();
      }
    });

    const onNodeDragstart = (node, event) => {
      event.dataTransfer.setData("fieldId", `${node.parent.data.id}.${node.data.id}`);
      event.dataTransfer.setData("fieldName", node.data.fieldName);
    };

    return () => {
      const treeProps = !isGroupSubjectTree.value
        ? {
            load: loadSubjectFieldTree,
            lazy: true,
            props: {
              isLeaf: "isLeaf",
            },
          }
        : {
            data: treeData.value,
          };

      return (
        <div class="rs-subject-tree">
          <div class="filters-area">
            <kui-input
              v-model={filterValue.value}
              placeholder={t("attr.dataSubject.placeholder")}
              suffix-icon={Search}
            />
          </div>
          <el-tree
            key={renderKey.value}
            ref={treeRef}
            indent={16}
            node-key="id"
            expand-on-click-node={false}
            default-expanded-keys={expandedKeys.value}
            renderContent={renderNode}
            filter-node-method={onFilterNode}
            onNodeClick={onNodeClick}
            onNodeExpand={onNodeExpand}
            onNodeCollapse={onNodeCollapse}
            onNodeDragStart={onNodeDragstart}
            allow-drop={() => false}
            draggable={props.draggable}
            allow-drag={(node) => node.level == 2}
            {...treeProps}
          />
          {renderSingletonToolTip({
            placement: "bottom",
          })}
        </div>
      );
    };
  },
});
