import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, ref, reactive } from "vue";
import "./index.scss";
import {
  duplicate_validator,
  numEn_Validator,
} from "/@/projects/report-spreadsheet/utils/formValidator";
import { VueDraggableNext } from "vue-draggable-next";
import { ElMessageBox } from "element-plus";
import { ParamsType } from "/@/projects/report-spreadsheet/views/designer/utils/param";
import { useItemRender } from "/@/projects/report-spreadsheet/views/designer/hooks/param";
import { dateFormatOptions } from "/@/projects/report-spreadsheet/constant/setting";

export default defineComponent({
  name: "ParamSetting",
  props: {
    argList: {
      type: Array,
      default: [],
    },
  },
  setup(props) {
    const { t } = useI18n();
    const formRef = ref();
    const { renderParamCon } = useItemRender();
    const state = reactive<any>({
      selected: -1,
      treeData: [],
    });

    watch(
      () => props.argList,
      () => {
        state.selected = -1;
      },
    );

    const items = computed(() => {
      const model: any = props.argList[state.selected];
      return reactive(
        [
          {
            label: t("menu.param.code"),
            prop: "code",
            rules: [
              { validator: numEn_Validator(t("menu.param.code")) },
              {
                validator: duplicate_validator(
                  t("menu.param.code"),
                  props.argList.map((param) => param.code),
                ),
              },
            ],
            width: "100%",
            required: true,
            size: "small",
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
                label: t("menu.param.type.expr"),
                value: ParamsType.EXPR,
              },
            ],
            size: "small",
            width: "100%",
          },
          {
            label: t("menu.param.value"),
            prop: "v",
            width: "100%",
            paramType: model?.type,
          },
          model?.type == ParamsType.DATE && {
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
    onMounted(() => {});
    const handleAdd = () => {
      if (state.selected > -1) {
        formRef.value.validate((flag) => {
          if (flag) {
            props.argList.push({
              code: "arg" + (props.argList.length + 1),
              type: ParamsType.TEXT,
              defaultValue: "",
            });
            state.selected = props.argList.length - 1;
          }
        });
      } else {
        props.argList.push({
          code: "arg" + (props.argList.length + 1),
          type: ParamsType.TEXT,
          defaultValue: "",
        });
        state.selected = props.argList.length - 1;
      }
    };
    const handleDelete = () => {
      if (state.selected > -1) {
        ElMessageBox.confirm(t("menu.param.deleteTip"), t("menu.menu.confirmTitle"), {
          type: "warning",
        }).then(() => {
          props.argList.splice(state.selected, 1);
          state.selected = props.argList.length - 1;
        });
      }
    };
    const handleCopy = () => {
      if (state.selected > -1) {
        formRef.value.validate((flag) => {
          if (flag) {
            const item = props.argList[state.selected];
            props.argList.push({
              ...item,
              code: item.code + "_copy",
            });
            state.selected = props.argList.length - 1;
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
    return () => {
      return (
        <div class="arg-setting">
          <div class="title">{t("attr.hyperlink.arg")}</div>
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
              <VueDraggableNext list={props.argList} class="list" onEnd={handleEnd}>
                {props.argList.map((param, index) => {
                  return (
                    <div
                      class={{ sel: state.selected == index, item: true }}
                      onClick={() => handleSelect(index)}
                    >
                      {param.code}
                    </div>
                  );
                })}
              </VueDraggableNext>
            </div>
            <div class="right">
              {props.argList.length > 0 && state.selected > -1 && (
                <kui-form
                  ref={formRef}
                  model={props.argList[state.selected]}
                  items={items.value}
                  itemWidth="100%"
                  width="100%"
                  v-slots={{
                    v() {
                      return renderParamCon(items.value[2], props.argList[state.selected]);
                    },
                  }}
                ></kui-form>
              )}
            </div>
          </div>
        </div>
      );
    };
  },
});
