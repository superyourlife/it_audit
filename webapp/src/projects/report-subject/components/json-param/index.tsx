import { defineComponent, ref, computed, unref } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import TableForm from "../table-form";
import { INTERNAL_PARENT_DATATYPE_KEY } from "./utils";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider";
import "./index.scss";

enum ParamsType {
  TEXT = "TEXT",
  INTEGER = "INTEGER",
  NUMBER = "NUMBER",
  DATE = "DATE",
  OBJECT = "OBJECT",
  ARRAY = "ARRAY",
}
export default defineComponent({
  name: "JsonParam",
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
            {
              validator: (model, value, callback) => {
                const { systemParams, customParams } = unref(subjectInstance)!;
                const namesInSystem = systemParams.map((i) => i.paramName);
                const namesInCustom = customParams
                  .map((i) => i.paramName)
                  .filter((i) => i !== model.oriParamName); // 编辑时排除掉当前编辑行的名称

                if (namesInSystem.includes(value)) {
                  callback(new Error(t("reportSubject.paramsConfigure.nameSameAsSystem")));
                } else if (namesInCustom.includes(value)) {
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
        },
        {
          prop: "paramType",
          label: t("reportSubject.paramsConfigure.paramType"),
          mold: "select",
          required: true,
          options: unref(subjectInstance)?.dicts["CUSTOM_PARAM_TYPE"],
          props: {
            style: {
              width: "100%",
            },
          },
        },
        {
          label: t("reportSubject.paramsConfigure.format"),
          prop: "format",
          "render-cell": (formModel) => {
            const isDateType = formModel.paramType === "DATE";
            return isDateType ? <kui-input v-model={formModel.format} /> : "";
          },
        },
        {
          prop: "defaultStrategy",
          label: t("reportSubject.paramsConfigure.defaultStrategy"),
          mold: "select",
          required: true,
          options: unref(subjectInstance)?.dicts["PARAM_DEFAULT_STRATEGY"],
          props: {
            style: {
              width: "100%",
            },
          },
        },
        {
          prop: "defaultValue",
          label: t("reportSubject.paramsConfigure.defaultValue"),
          "render-cell": (formModel) => {
            switch (formModel.paramType) {
              case ParamsType.TEXT:
                return <kui-input v-model={formModel.defaultValue}></kui-input>;
              case ParamsType.INTEGER:
                return (
                  <kui-number
                    v-model={formModel.defaultValue}
                    step={1}
                    step-strictly
                    controls-position="right"
                  />
                );
              case ParamsType.NUMBER:
                return (
                  <kui-number
                    v-model={formModel.defaultValue}
                    controls-position="right"
                  />
                );
              case ParamsType.DATE:
                return (
                  <kui-date
                    v-model={formModel.defaultValue}
                    type="date"
                    format={formModel.format || "YYYY-MM-DD"}
                  />
                );
              case ParamsType.OBJECT:
                return (
                  <kui-json-editor
                    v-model={formModel.defaultValue}
                    type="json"
                    height="200"
                  ></kui-json-editor>
                );
              case ParamsType.ARRAY:
                return (
                  <kui-json-editor
                    v-model={formModel.defaultValue}
                    type="json"
                    height="100"
                  ></kui-json-editor>
                );
              default:
                return <div>{t("reportSubject.paramsList.pleaseSelectType")}</div>;
            }
          },
        },
        {
          label: t("reportSubject.paramsConfigure.description"),
          prop: "description",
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

    const customActions = computed(() => {
      return [
        {
          key: "add",
          sort: 1,
          filter: () => false,
        },
        {
          key: "addChild",
          sort: 2,
          filter: () => false,
        },
        {
          key: "copy",
          type: "text",
          filter: () => false,
        },
      ];
    });

    const valid = async () => {
      return await JsonParamRef.value?.valid?.();
    };

    expose({ valid });

    return () => {
      return (
        <TableForm
          ref={JsonParamRef}
          data={unref(subjectInstance)!.allParams}
          items={items.value}
          customActions={customActions.value}
          onAdd={onAdd}
          onDel={onDel}
        />
      );
    };
  },
});
