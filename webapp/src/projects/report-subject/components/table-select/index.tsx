import { isFunction } from "lodash-es";
import { defineComponent, ref } from "vue";
import { useTooltip } from "../../hooks";
import * as api from "../../service";
import "./index.scss";
import { SvgIcon } from "..";
import { useI18n } from "@szkingdom.koca/template/hooks";

enum NodeTypes {
  TABLE,
  FIELD,
}

export default defineComponent({
  name: "TableSelect",
  props: {
    dsId: {
      type: String,
    },
    modelValue: {
      type: String,
      default: "",
    },
    beforeNodeSelect: {
      type: Function,
    },
    showOnlyTable: {
      type: Boolean,
      default: false,
    },
    enableDbClick: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["dbclick", "update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const treeProps = {
      isLeaf: "leaf",
      class(data) {
        return currentTableId.value === data.tableId ? "is-current-table" : "";
      },
    };
    const treeRef = ref();
    const treeLoading = ref(false);
    const total = ref(0);
    const renderKey = ref(Math.random());
    const currentTableId = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const { renderSingletonToolTip, ToolTip } = useTooltip();

    const queryTableList = async (dsId) => {
      const data = await api.queryTableList(dsId);

      total.value = data.length;
      return data.map((item) => ({
        ...item,
        type: NodeTypes.TABLE,
        leaf: props.showOnlyTable,
        id: item.tableId,
      }));
    };

    const queryFieldList = async (tableId) => {
      const data = await api.queryFieldList(tableId);

      return data.map((item) => ({
        ...item,
        type: NodeTypes.FIELD,
        leaf: true,
        id: item.fieldId,
      }));
    };

    const handleDbClick = (data) => {
      if (props.enableDbClick) {
        emit(
          "dbclick",
          data.type === NodeTypes.TABLE ? data.tableName : data.fieldName
        );
      }
    };

    const handleSelect = async (data) => {
      const doSelect = (data) => {
        currentTableId.value = data.tableId;
        emit("change", data);
        treeRef.value?.setCurrentNode(data);
      };

      const isFirst = !currentTableId.value;
      if (isFirst) {
        return doSelect(data);
      }

      // 点击节点时，选中前的回调，返回true则正常切换
      const shouldCheckBeforeSelect =
        currentTableId.value && isFunction(props.beforeNodeSelect);
      if (!shouldCheckBeforeSelect) return doSelect(data);

      const canSelect = await props.beforeNodeSelect(data);
      if (canSelect) {
        return doSelect(data);
      } else {
        return;
      }
    };

    const loadNode = (node, resolve) => {
      if (node.level === 0) {
        queryTableList(props.dsId).then(resolve);
      } else {
        queryFieldList(node.data.tableId).then(resolve);
      }
    };

    const reload = () => {
      renderKey.value = Math.random();
    };

    const renderNode = (_, { data }) => {
      const isTable = data.type === NodeTypes.TABLE;
      const isCurrentTable = data.tableId === currentTableId.value;

      return (
        <div class="tree-node" onDblclick={() => handleDbClick(data)}>
          <div class="node-left">
            {isTable && (
              <>
                <SvgIcon name="table" />
                <ToolTip class="label">{data.tableName}</ToolTip>
              </>
            )}

            {!isTable && (
              <>
                <ToolTip class="label">{data.fieldName}</ToolTip>
              </>
            )}
          </div>
          {isTable && props.beforeNodeSelect && (
            <div class="node-btns">
              {!isCurrentTable && (
                <kui-button size="small" onClick={() => handleSelect(data)}>
                  {t("reportSubject.tableSelect.select")}
                </kui-button>
              )}
              {isCurrentTable && <SvgIcon name="success" />}
            </div>
          )}
        </div>
      );
    };

    watch(
      () => props.dsId,
      (nv) => {
        if (nv) reload();
      },
      {
        immediate: true,
      }
    );

    return () => {
      return (
        <div class="rs-table-select">
          <div class="header">
            <div class="left">
              {t("reportSubject.tableSelect.title")}
              {props.enableDbClick && (
                <kui-tooltip
                  effect="dark"
                  content={t("reportSubject.tableSelect.dblclickTip")}
                  placement="right"
                >
                  <SvgIcon name="help" />
                </kui-tooltip>
              )}
            </div>
            <div class="right">
              <SvgIcon name="table" />
              <span class="num"> {total.value}</span>
            </div>
          </div>
          {props.dsId ? (
            <>
              <el-tree
                v-loading={treeLoading.value}
                ref={treeRef}
                key={renderKey.value}
                lazy
                node-key="id"
                load={loadNode}
                props={treeProps}
                expand-on-click-node={false}
                renderContent={renderNode}
              />
              {renderSingletonToolTip({
                placement: "bottom",
              })}
            </>
          ) : (
            <kui-empty image empty-text={t("reportSubject.tableSelect.emptySelectDs")} />
          )}
        </div>
      );
    };
  },
});
