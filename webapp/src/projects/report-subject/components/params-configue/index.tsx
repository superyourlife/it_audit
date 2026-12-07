import { defineComponent, ref, computed, unref } from "vue";
import TableForm from "../table-form";
import { INTERNAL_PARENT_DATATYPE_KEY } from "./utils";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import "./index.scss";
import { Access, Plus } from "@szkingdom.koca/icons-vue";
import { ParamsType, ParamsTypeInfoMap } from "../../constants";
// 保留原有模块初始化和样式副作用。
import "../../service";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ParamConfigure",
  props: {
    data: {
      type: Array,
      default() {
        return [];
      },
    },
    rootType: {
      type: String,
      default: "OBJECT",
    },
  },
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const JsonParamRef = ref();
    const { subjectInstance } = useSubjectContext();

    const items = computed(() => {
      return [
        {
          prop: "paramName",
          label: t("reportSubject.paramsConfigure.paramName"),
          required: true,
          props: {
            disabledFunc: (formModel) => {
              return formModel.isSystemParam;
            },
          },
          rules: [
            { valid: "length[1,32]" },
            {
              validator: (model, value, callback) => {
                const { systemParams, customParams } = unref(subjectInstance)!;
                const namesInSystem = systemParams.map((i) => i.paramName);
                const namesInCustom = customParams.map((i) => i.paramName);
                const isSameWithCustom = namesInCustom.length > [...Array.from(new Set(namesInCustom))].length;

                if (namesInSystem.includes(value) && namesInCustom.includes(value)) {
                  callback(new Error(t("reportSubject.paramsConfigure.nameSameAsSystem")));
                } else if (isSameWithCustom) {
                  callback(new Error(t("reportSubject.paramsConfigure.nameSameAsCustom")));
                } else {
                  callback();
                }
              },
              trigger: "blur",
            },
          ],
        },
        {
          label: t("reportSubject.paramsConfigure.required"),
          prop: "required",
          mold: "switch",
          props: {
            disabledFunc: (formModel) => {
              return formModel.isSystemParam;
            },
          },
        },
        {
          prop: "paramType",
          label: t("reportSubject.paramsConfigure.paramType"),
          mold: "select",
          required: true,
          props: {
            style: {
              width: "100%",
            },
            optionsFactory: () => unref(subjectInstance)?.dicts["CUSTOM_PARAM_TYPE"],
            disabledFunc: (formModel) => {
              return formModel.isSystemParam;
            },
          },
          events: {
            onChange(val, formModel) {
              formModel.defaultValue = ParamsTypeInfoMap[val]?.defaultValue || "";
            },
          },
        },
        {
          label: t("reportSubject.paramsConfigure.format"),
          prop: "format",
          "render-cell": (formModel) => {
            if (formModel.isSystemParam) {
              return;
            }
            const isDateType = formModel.paramType === ParamsType.DATE;
            return isDateType ? (
              <kui-input
                v-model={formModel.format}
                disabled={formModel.isSystemParam}
              />
            ) : (
              ""
            );
          },
        },
        {
          prop: "defaultStrategy",
          label: t("reportSubject.paramsConfigure.defaultStrategy"),
          mold: "select",
          required: true,
          "show-overflow-tooltip": false,
          props: {
            style: {
              width: "100%",
            },
            optionsFactory: () => unref(subjectInstance)?.dicts["PARAM_DEFAULT_STRATEGY"],
            disabledFunc: (formModel) => {
              return formModel.isSystemParam;
            },
          },
        },
        {
          prop: "defaultValue",
          label: t("reportSubject.paramsConfigure.defaultValue"),
          required: (formModel) => {
            // 根据当前行的required字段动态判断defaultValue是否必填
            return formModel.required === true;
          },
          rules: [{ valid: "length[1,128]" }],
          "render-cell": (formModel) => {
            if (formModel.isSystemParam) {
              return;
            }

            switch (formModel.paramType) {
              case ParamsType.TEXT:
                return (
                  <kui-input
                    v-model={formModel.defaultValue}
                    disabled={formModel.isSystemParam}
                  ></kui-input>
                );
              case ParamsType.INTEGER:
                return (
                  <kui-number
                    v-model={formModel.defaultValue}
                    step={1}
                    step-strictly
                    controls-position='right'
                    disabled={formModel.isSystemParam}
                  />
                );
              case ParamsType.NUMBER:
                return (
                  <kui-number
                    v-model={formModel.defaultValue}
                    controls-position='right'
                    disabled={formModel.isSystemParam}
                  />
                );
              case ParamsType.DATE:
                return (
                  <kui-date
                    v-model={formModel.defaultValue}
                    type='date'
                    format={formModel.format || "YYYY-MM-DD"}
                    disabled={formModel.isSystemParam}
                  />
                );
              case ParamsType.OBJECT:
                return (
                  <kui-input
                    model-value={formModel.defaultValue}
                    placeholder={t("reportSubject.paramsConfigure.clickToEdit")}
                    suffix-icon={Access}
                    disabled={formModel.isSystemParam}
                    onFocus={() => onEditJSON(formModel)}
                  />
                );
              case ParamsType.ARRAY:
                return (
                  <kui-input
                    model-value={formModel.defaultValue}
                    placeholder={t("reportSubject.paramsConfigure.clickToEdit")}
                    suffix-icon={Access}
                    disabled={formModel.isSystemParam}
                    onFocus={() => onEditJSON(formModel)}
                  />
                );
              default:
                return <div />;
            }
          },
        },
        {
          label: t("reportSubject.paramsConfigure.description"),
          prop: "description",
          props: {
            disabledFunc: (formModel) => {
              return formModel.isSystemParam;
            },
          },
          rules: [
            {
              validator: (model, value, callback) => {
                if (value.length > 256) {
                  callback(new Error(t("reportSubject.paramsConfigure.length0To256")));
                } else {
                  callback();
                }
              },
              trigger: "blur",
            },
          ],
        },
      ];
    });

    const __processData = (data, parent) => {
      data.forEach((item) => {
        item[INTERNAL_PARENT_DATATYPE_KEY] = parent?.dataType;

        if (item.children?.length) {
          __processData(item.children, item);
        }
      });

      return data;
    };

    const customActions = computed(() => {
      return [
        {
          key: "del",
          type: "text",
          text: "",
          color: "#f56c6c",
          filter: (row) => !row.isSystemParam,
        },
      ];
    });

    const onAdd = () => {
      unref(subjectInstance)!.addCustomParam({
        paramName: "",
        isSystemParam: false,
        required: true,
        paramType: "",
        defaultValue: "",
        defaultStrategy: "",
        description: "",
      });
    };


    const onDel = (row) => {
      unref(subjectInstance)?.deleteCustomParam(row.paramName);
    };

    const valid = async () => {
      return await JsonParamRef.value?.valid?.();
    };

    const jsonDialogVisible = ref(false);
    const jsonTargetModel = ref();
    const onEditJSON = (row) => {
      if (row.isSystemParam) return;
      jsonDialogVisible.value = true;
      jsonTargetModel.value = row;
      jsonTargetModel.value.__bkp_defaultValue = row.defaultValue || (row.paramType === "OBJECT" ? "{}" : "[]");
    };
    const confirmJsonEdit = () => {
      try {
        JSON.parse(jsonTargetModel.value.__bkp_defaultValue);
        jsonTargetModel.value.defaultValue = jsonTargetModel.value.__bkp_defaultValue;

        delete jsonTargetModel.value.__bkp_defaultValue;
        jsonDialogVisible.value = false;
        jsonTargetModel.value = undefined;
      } catch (error) {
        ElMessage.warning(t("reportSubject.paramsConfigure.jsonFormatInvalid"));
        jsonDialogVisible.value = true;
      }
    };

    expose({ valid });

    return () => {
      return (
        <div class='rs-params-configure'>
          <div class='toolbar'>
            <kui-button
              icon={Plus}
              onClick={onAdd}
            >
              {t("reportSubject.paramsConfigure.addParam")}
            </kui-button>
            {/* <kui-tooltip
              effect="dark"
              content="从条件和脚本中自动检测参数（不删除已有参数）"
              placement="right-start"
            >
              <kui-icon class="scan-icon" size={16}>
                <Question />
              </kui-icon>
            </kui-tooltip>
            <kui-button
              class="scan"
              type="default"
              icon={Plus}
              onClick={onScan}
            >
              自动检测
            </kui-button> */}
          </div>
          <TableForm
            ref={JsonParamRef}
            data={unref(subjectInstance)!.allParams}
            items={items.value}
            customActions={customActions.value}
            onAdd={onAdd}
            onDel={onDel}
          />

          <kui-dialog
            v-model={jsonDialogVisible.value}
            width='600px'
            title={t("reportSubject.paramsConfigure.editDefaultValue")}
            ok-callback={confirmJsonEdit}
          >
            {jsonTargetModel.value && (
              <kui-json-editor
                v-model={jsonTargetModel.value.__bkp_defaultValue}
                type='json'
                height='400'
              />
            )}
          </kui-dialog>
        </div>
      );
    };
  },
});
