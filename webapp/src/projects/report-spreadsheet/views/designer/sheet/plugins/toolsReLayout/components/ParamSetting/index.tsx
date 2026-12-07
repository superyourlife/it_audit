import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, ref, reactive } from "vue";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import {
  ParamSettingMutation,
  UNIVER_SHEET_PARAM_SETTING_DIALOG_ID,
} from "../../commands/paramsetting";
import "./index.scss";
import {
  duplicate_validator,
  numEn_Validator,
} from "/@/projects/report-spreadsheet/utils/formValidator";
import { VueDraggableNext } from "vue-draggable-next";
import { cloneDeep } from "lodash-es";
import { isBind, ParamsType } from "/@/projects/report-spreadsheet/views/designer/utils/param";
import {
  useItemRender,
  useSysParams,
} from "/@/projects/report-spreadsheet/views/designer/hooks/param";
import { queryDataSubjectFieldList } from "/@/projects/report-spreadsheet/views/designer/apis";
import { dateFormatOptions } from "/@/projects/report-spreadsheet/constant/setting";
import { KuiMessageBox } from "@szkingdom.koca/ui";
import { renderRefs } from "@/projects/report-spreadsheet/views/designer/utils/workbook";

export default defineComponent({
  name: "ParamSetting",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const formRef = ref();
    const { renderItem } = useItemRender();
    const state = reactive<any>({
      paramList: [],
      selected: -1,
      dataSubjects: [],
      treeData: [],
    });
    const { sysParamList } = useSysParams();
    const items = computed(() => {
      const model = state.paramList[state.selected];
      // const defaultValueItem = getItem(model.type);
      return reactive(
        [
          {
            label: t("menu.param.name"),
            prop: "name",
            rules: [{ valid: "length[0,32]" }],
            width: "100%",
            size: "small",
            required: true,
          },
          {
            label: t("menu.param.code"),
            prop: "code",
            rules: [
              { validator: numEn_Validator(t("menu.param.code")) },
              {
                validator: duplicate_validator(
                  t("menu.param.code"),
                  state.paramList.map((param) => param.code),
                ),
              },
            ],
            size: "small",
            width: "100%",
            required: true,
          },
          {
            label: t("menu.param.type.label"),
            prop: "type",
            mold: "select",
            options: [
              {
                label: t("menu.param.type.string"),
                value: ParamsType.TEXT,
              },
              {
                label: t("menu.param.type.boolean"),
                value: ParamsType.BOOLEAN,
              },
              {
                label: t("menu.param.type.number"),
                value: ParamsType.NUMBER,
              },
              {
                label: t("menu.param.type.date"),
                value: ParamsType.DATE,
              },
              {
                label: t("menu.param.type.object"),
                value: ParamsType.OBJECT,
              },
              {
                label: t("menu.param.type.array"),
                value: ParamsType.ARRAY,
              },
            ],
            size: "small",
            width: "100%",
          },
          {
            label: t("menu.param.defaultValue"),
            prop: "defaultValue",
            width: "100%",
            paramType: model.type,
            bind: isBind(model.defaultValue),
          },
          model.type == ParamsType.DATE && {
            label: t("menu.param.formatter"),
            prop: "formatter",
            width: "100%",
            mold: "select",
            size: "small",
            options: dateFormatOptions,
          },
        ].filter(Boolean),
      );
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.params) {
        state.paramList = cloneDeep(custom.params);
      }
      if (custom?.dataSubject) {
        state.dataSubjects = custom.dataSubject.map((item) => {
          return {
            code: item.id,
            name: item.subjectName,
          };
        });
      }
    });

    const handleOk = () => {
      const { accessor } = props;
      const commandService = accessor.get(ICommandService);
      if (state.selected > -1) {
        formRef.value.validate((flag) => {
          if (flag) {
            commandService.executeCommand(
              ParamSettingMutation.id,
              cloneDeep(toRaw(state.paramList)),
            );
            handleCancel();
          }
        });
      } else {
        commandService.executeCommand(ParamSettingMutation.id, cloneDeep(toRaw(state.paramList)));
        handleCancel();
      }
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_PARAM_SETTING_DIALOG_ID);
    };
    const handleAdd = () => {
      if (state.selected > -1) {
        formRef.value.validate((flag) => {
          if (flag) {
            state.paramList.push({
              code: "",
              name: t("menu.param.name") + (state.paramList.length + 1),
              type: ParamsType.TEXT,
              defaultValue: "",
            });
            state.selected = state.paramList.length - 1;
          }
        });
      } else {
        state.paramList.push({
          code: "",
          name: t("menu.param.name") + (state.paramList.length + 1),
          type: ParamsType.TEXT,
          defaultValue: "",
        });
        state.selected = state.paramList.length - 1;
      }
    };
    const handleDelete = () => {
      if (state.selected > -1) {
        const { accessor } = props;
        const univerInstanceService = accessor.get(IUniverInstanceService);
        const target = getSheetCommandTarget(univerInstanceService);
        if (!target) return;
        const custom: any = target.workbook.getCustomMetadata();
        const { reportParamRefs } = custom;
        const param = state.paramList[state.selected];
        if (reportParamRefs?.[param.code]) {
          KuiMessageBox.alert(
            renderRefs(reportParamRefs[param.code], t("menu.param.refHeader")),
            t("menu.param.tipTitle"),
            {
              type: "warning",
              dangerouslyUseHTMLString: true,
            },
          );
        } else {
          KuiMessageBox.confirm(t("menu.param.deleteTip"), t("menu.menu.confirmTitle"), {
            type: "warning",
          }).then(() => {
            state.paramList.splice(state.selected, 1);
            state.selected = state.paramList.length - 1;
          });
        }
      }
    };
    const handleCopy = () => {
      if (state.selected > -1) {
        formRef.value.validate((flag) => {
          if (flag) {
            const item = state.paramList[state.selected];
            state.paramList.push({
              ...item,
              name: item.name + "_副本",
              code: item.code + "_copy",
            });
            state.selected = state.paramList.length - 1;
          }
        });
      }
    };
    const handleSelect = (index) => {
      if (state.selected > -1 && state.selected != index) {
        formRef.value.validate((flag) => {
          if (flag) {
            state.selected = index;
          }
        });
      } else {
        state.selected = index;
      }
    };

    const handleEnd = (data) => {
      if (state.selected > -1) {
        const { oldIndex, newIndex } = data;
        if (oldIndex < state.selected && newIndex >= state.selected) {
          state.selected--;
        } else if (oldIndex > state.selected && newIndex <= state.selected) {
          state.selected++;
        } else if (oldIndex == state.selected) {
          state.selected = newIndex;
        }
      }
    };
    const loadTree = async (node, resolve) => {
      switch (node.level) {
        case 0:
          nextTick(() => {
            resolve(
              [
                sysParamList.value.length > 0 && {
                  name: "系统参数",
                  code: "sysParam",
                },
                state.dataSubjects.length > 0 && {
                  name: "数据集",
                  code: "dataSubject",
                },
              ].filter(Boolean),
            );
          });
          break;
        case 1:
          if (node.data.code == "sysParam") {
            resolve(sysParamList.value);
          } else {
            resolve(state.dataSubjects);
          }
          break;
        case 2:
          const { data } = await queryDataSubjectFieldList({ id: node.data.code });
          resolve(
            data.map((item) => {
              return {
                ...item,
                name: item.fieldName,
                code: `\$\$\$${node.data.code}.${item.id}`,
                leaf: true,
              };
            }),
          );
      }
    };
    return () => {
      return (
        <div class="param-setting">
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
              <VueDraggableNext list={state.paramList} class="list" onEnd={handleEnd}>
                {state.paramList.map((param, index) => {
                  return (
                    <div
                      class={{ sel: state.selected == index, item: true }}
                      onClick={() => handleSelect(index)}
                    >
                      {param.name}
                    </div>
                  );
                })}
              </VueDraggableNext>
            </div>
            <div class="right">
              {state.selected > -1 && (
                <kui-form
                  ref={formRef}
                  model={state.paramList[state.selected]}
                  items={items.value}
                  itemWidth="100%"
                  width="100%"
                  v-slots={{
                    defaultValue(scope) {
                      return renderItem(
                        items.value[3],
                        state.paramList[state.selected],
                        state.treeData,
                        null,
                        loadTree,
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
