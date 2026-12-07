import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, ref, reactive } from "vue";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import {
  ConditionPopupMutation,
  UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID,
} from "../../commands/conditionPopup";
import "./index.scss";
import { VueDraggableNext } from "vue-draggable-next";
import { ElMessageBox } from "element-plus";
import { cloneDeep } from "lodash-es";
import { uid } from "/@/projects/report-spreadsheet/views/designer/utils/uid";
import ExpressionInput from "/@/projects/report-spreadsheet/views/designer/components/expression-input";
import RichtextEditor from "/@/projects/report-spreadsheet/views/designer/components/richtext-editor";

export default defineComponent({
  name: "ConditionPopup",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const formRef = ref();
    const state = reactive<any>({
      condition: [],
      selected: null,
    });
    const items = [
      {
        label: t("menu.conditionPopup.title"),
        prop: "label",
        width: "100%",
        size: "small",
        required: true,
      },
      {
        label: t("menu.conditionPopup.expr"),
        prop: "rule.expr",
        width: "100%",
        size: "small",
        required: true,
      },
      {
        label: t("menu.conditionPopup.style"),
        prop: "popupStyle",
        width: "100%",
        size: "small",
        mold: "radio-group",
        options: [
          {
            label: t("menu.conditionPopup.message"),
            value: "message",
          },
          {
            label: t("menu.conditionPopup.dialog"),
            value: "dialog",
          },
        ],
        required: true,
      },
      {
        label: t("menu.conditionPopup.type"),
        prop: "type",
        width: "100%",
        size: "small",
        mold: "radio-group",
        options: [
          {
            label: t("menu.conditionPopup.info"),
            value: "info",
          },
          {
            label: t("menu.conditionPopup.success"),
            value: "success",
          },
          {
            label: t("menu.conditionPopup.warning"),
            value: "warning",
          },
          {
            label: t("menu.conditionPopup.error"),
            value: "error",
          },
        ],
        required: false,
      },
      {
        label: t("menu.conditionPopup.popup"),
        prop: "popupContent",
        size: "small",
        width: "100%",
        required: true,
      },
    ];
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.conditionPopup) {
        state.condition = cloneDeep(custom.conditionPopup);
      }
    });

    const handleOk = () => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const commandService = accessor.get(ICommandService);
      if (state.selected) {
        formRef.value.validate((flag) => {
          if (flag) {
            commandService.syncExecuteCommand(ConditionPopupMutation.id, {
              conditionPopup: cloneDeep(toRaw(state.condition)),
            });
            handleCancel();
          }
        });
      } else {
        commandService.syncExecuteCommand(ConditionPopupMutation.id, {
          conditionPopup: cloneDeep(toRaw(state.condition)),
        });
        handleCancel();
      }
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_CONDITION_POPUP_DIALOG_ID);
    };
    const handleAdd = () => {
      if (state.selected) {
        formRef.value.validate((flag) => {
          if (flag) {
            const ci = uid(6);
            state.condition.push({
              ci,
              label: `${t("menu.conditionPopup.label")}${state.condition.length + 1}`,
              rule: {
                type: "expr",
                expr: "",
              },
              popupContent: "",
            });
            state.selected = ci;
          }
        });
      } else {
        const ci = uid(6);
        state.condition.push({
          ci,
          label: `${t("menu.conditionPopup.label")}${state.condition.length + 1}`,
          rule: {
            type: "expr",
            expr: "",
          },
          popupContent: "",
        });
        state.selected = ci;
      }
    };
    const handleDelete = () => {
      if (state.selected) {
        ElMessageBox.confirm(t("menu.param.deleteTip"), t("menu.menu.confirmTitle"), {
          type: "warning",
        }).then(() => {
          const index = state.condition.findIndex((c) => c.ci == state.selected);
          state.condition.splice(index, 1);
          state.selected = state.condition[state.condition.length - 1].ci;
        });
      }
    };
    const handleCopy = () => {
      if (state.selected) {
        formRef.value.validate((flag) => {
          if (flag) {
            const item = state.condition.find((c) => c.ci == state.selected);
            const ci = uid(6);
            state.condition.push({
              ...item,
              ci,
              label: `${t("menu.conditionPopup.label")}${state.condition.length + 1}`,
            });
            state.selected = ci;
          }
        });
      }
    };
    const handleSelect = (ci) => {
      if (state.selected && state.selected != ci) {
        formRef.value.validate((flag) => {
          if (flag) {
            state.selected = ci;
          }
        });
      } else {
        state.selected = ci;
      }
    };
    return () => {
      return (
        <div class="condition-popup">
          <div class="content">
            <div class="left">
              <div className="toolbar">
                <kui-button
                  type="null"
                  text={true}
                  size="small"
                  icon="kui-icon-plus"
                  onClick={handleAdd}
                ></kui-button>
                <kui-button
                  type="null"
                  text={true}
                  size="small"
                  icon="kui-icon-close"
                  onClick={handleDelete}
                ></kui-button>
                <kui-button
                  type="null"
                  text={true}
                  size="small"
                  icon="kui-icon-copy"
                  onClick={handleCopy}
                ></kui-button>
              </div>
              <VueDraggableNext list={state.condition} class="list">
                {state.condition.map((con) => {
                  return (
                    <div
                      class={{ sel: state.selected == con.ci, item: true }}
                      onClick={() => handleSelect(con.ci)}
                    >
                      {con.label}
                    </div>
                  );
                })}
              </VueDraggableNext>
            </div>
            <div class="right">
              {state.selected && (
                <kui-form
                  ref={formRef}
                  model={state.condition.find((c) => c.ci == state.selected)}
                  items={items}
                  itemWidth="100%"
                  width="100%"
                  labelWidth={120}
                  size="small"
                  v-slots={{
                    ["rule.expr"](scope) {
                      return <ExpressionInput v-model={scope.model.rule.expr} scope={1} />;
                    },
                    popupContent(scope) {
                      return (
                        <RichtextEditor
                          v-model={scope.model.popupContent}
                          scope={1}
                          config={{
                            language: "en",
                          }}
                        ></RichtextEditor>
                      );
                    },
                  }}
                ></kui-form>
              )}
            </div>
          </div>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
