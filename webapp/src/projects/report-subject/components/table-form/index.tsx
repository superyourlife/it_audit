import { defineComponent, ref, watch, computed } from "vue";
import { useRowAction } from "./hooks";
import { allActions, jsonParamProps, jsonParamEmits } from "./types";
import { __internal_id, __processNewData, initData } from "./const";
import EditItem from "./EditItem";
import "./index.scss";
import { Delete } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "KuiTableEdit",
  props: jsonParamProps,
  emits: jsonParamEmits,
  setup(props, { attrs, expose, emit }) {
    const { t } = useI18n();
    const tableRef = ref(null);
    const formRef = ref();

    const tableItems = ref<any[]>([]);
    const formModel = computed(() => {
      // props.data.forEach((item: any, index) => {
      //   item.form_prop = "tableEditData." + index + item.prop;
      // });
      return {
        tableEditData: props.data,
      };
    });

    const { addRow, addChild, delRow } = useRowAction(props, {
      __internal_id,
      __processNewData,
      tableRef,
    });

    const renderCell = (item: any, obj: any) => {
      return (
        <EditItem
          item={item}
          obj={obj}
          data={formModel.value.tableEditData}
          idKey={__internal_id}
          childrenKey={props.childrenKey}
          readonly={props.readonly}
        />
      );
    };

    function initItems() {
      const { items } = props as any;

      const _sortFunc = (a, b) => {
        a.sort = a.sort ?? Number.MAX_SAFE_INTEGER;
        b.sort = b.sort ?? Number.MAX_SAFE_INTEGER;
        return a.sort - b.sort;
      };

      const _filterDisabled = (aciton) => !props.disabledActions.includes(aciton.key as allActions);

      const internalActions = [
        {
          key: "del",
          text: "",
          icon: Delete,
          color: "#f56c6c",
          click: (row, item) => {
            emit(allActions.del, row, item);
          },
        },
      ];

      const mergeInternalActionsProps = (internalActions) => {
        return internalActions.map((action) => {
          const mergedAction = props.customActions.find((i) => i.key === action.key);

          if (mergedAction) {
            return { ...action, ...mergedAction };
          } else {
            return action;
          }
        });
      };
      const mergedActions = mergeInternalActionsProps(internalActions);
      const customActions = props.customActions.filter(
        (action) => mergedActions.findIndex((i) => i.key === action.key) === -1
      );

      const tableActions = [...mergeInternalActionsProps(internalActions), ...customActions]
        .sort(_sortFunc)
        .filter(_filterDisabled);

      tableItems.value = [
        ...items.map((item) => {
          return {
            ...item,
            "render-cell": (row, value, column) => {
              return renderCell(item, row);
            },
            "render-header": ({ column }) => {
              return (
                <span>
                  {item.prop && item.required && <span class='required'>*</span>}
                  <span>{column.label}</span>
                </span>
              );
            },
          };
        }),
        ...(props.showActions && !props.readonly
          ? [
              {
                type: "button",
                label: t("reportSubject.tableForm.actions"),
                width: "80px",
                fixed: "right",
                btns: tableActions,
                maxBtnNum: props.maxBtnNum,
              },
            ]
          : []),
      ];
    }

    function initEdit() {
      initItems();
      initData(props.data, props.childrenKey);
    }

    watch([() => props.data, () => props.items], () => initEdit(), {
      immediate: true,
    });

    const valid = async () => {
      return await formRef.value.validate();
    };

    const clearValidate = async () => {
      return await formRef.value?.clearValidate();
    };

    expose({ addRow, addChild, delRow, valid, clearValidate });

    return () => {
      return (
        <>
          <kui-form
            class='json-param-table-form'
            ref={formRef}
            model={formModel.value}
          >
            <kui-table
              ref={tableRef}
              class='json-table'
              row-key={__internal_id}
              {...props}
              {...attrs}
              data={formModel.value.tableEditData}
              items={tableItems.value}
              tree-props={{
                children: props.childrenKey,
              }}
              maxBtnNum={3}
            ></kui-table>
          </kui-form>
        </>
      );
    };
  },
});
