import { Delete, Edit } from "@szkingdom.koca/icons-vue";
import { ElMessageBox } from "element-plus";
import { defineComponent, ref, unref } from "vue";
import Tooltip from "../tooltip";
import { useSubjectContext } from "../../views/subject-edit/subject-context-provider/index";
import { ParamsType, ParamsTypeInfoMap } from "../../constants";
import "./index.scss";
import { SvgIcon } from "..";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ParamList",
  props: {
    enableDbClick: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["dbclick"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const { subjectInstance } = useSubjectContext();

    const formRef = ref();
    const formVisible = ref(false);
    const formModel = ref<Record<string, any>>({});
    const isCreate = ref(false);
    const formTitle = computed(() => {
      return isCreate.value ? t("reportSubject.paramsList.formTitleNew") : t("reportSubject.paramsList.formTitleEdit");
    });
    const formItems = computed(() => {
      const isDateType = formModel.value.paramType === ParamsType.DATE;

      return [
        {
          label: t("reportSubject.paramsList.paramName"),
          prop: "paramName",
          required: true,
          rules: [
            { valid: "length[1,32]" },
            {
              validator: (model, value, callback) => {
                const { systemParams, customParams } = unref(subjectInstance)!;
                const namesInSystem = systemParams.map((i) => i.paramName);
                const namesInCustom = customParams
                  .map((i) => i.paramName)
                  .filter((i) => i !== formModel.value.oriParamName); // 编辑时排除掉当前编辑行的名称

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
          label: t("reportSubject.paramsList.required"),
          prop: "required",
          mold: "switch",
        },
        {
          prop: "paramType",
          label: t("reportSubject.paramsList.paramType"),
          mold: "select",
          required: true,
          options: unref(subjectInstance)?.dicts["CUSTOM_PARAM_TYPE"] || [],
          width: 430,
          onChange(val) {
            formModel.value.defaultValue =
              ParamsTypeInfoMap[val]?.defaultValue || "";
          },
        },
        isDateType && {
          label: t("reportSubject.paramsList.format"),
          prop: "format",
        },
        {
          prop: "defaultStrategy",
          label: t("reportSubject.paramsList.defaultStrategy"),
          mold: "select",
          required: true,
          options:
            unref(subjectInstance)?.dicts["PARAM_DEFAULT_STRATEGY"] || [],
          width: 430,
        },
        {
          prop: "defaultValue",
          label: t("reportSubject.paramsList.defaultValue"),
          width: 430,
          required: true,
          rules: [{ valid: "length[1,128]" }],
        },
        {
          label: t("reportSubject.paramsList.description"),
          prop: "description",
          type: "textarea",
          rules: [{ valid: "length[0,256]" }],
          width: 430,
        },
      ].filter(Boolean);
    });

    const onDialogOpen = (isNew, data?: Record<string, any>) => {
      formVisible.value = true;
      isCreate.value = isNew;
      formModel.value = data ? { ...data, oriParamName: data.paramName } : {};
    };

    const onDialogClose = () => {
      formVisible.value = false;
    };

    const confirmAddEdit = async () => {
      await formRef.value?.validate();

      if (formModel.value.oriParamName) {
        unref(subjectInstance)!.updateCustomParam(
          formModel.value.oriParamName,
          formModel.value
        );
      } else {
        unref(subjectInstance)!.addCustomParam(formModel.value);
      }

      onDialogClose();
    };

    const deleteParam = async (data) => {
      await ElMessageBox.confirm(
        t("reportSubject.paramsList.deleteConfirmContent", { name: data.paramName }),
        t("reportSubject.paramsList.deleteConfirmTitle"),
        {
          confirmButtonText: t("reportSubject.paramsList.confirm"),
          cancelButtonText: t("reportSubject.paramsList.cancel"),
          type: "warning",
        }
      );
      unref(subjectInstance)!.deleteCustomParam(data.paramName);
    };

    const handleItemDbClick = (data) => {
      if (props.enableDbClick) {
        emit("dbclick", data.paramName);
      }
    };

    const renderListItem = (row) => {
      const iconName = ParamsTypeInfoMap[row.paramType]?.icon;

      return (
        <div class="list-item" onDblclick={() => handleItemDbClick(row)}>
          <div class="item-left">
            <div class="line">
              {iconName && <SvgIcon name={iconName} />}
              <Tooltip class="name" content={row.paramName} />
              <Tooltip content={row.description} class="description" />
            </div>
            <div class="line">
              <div class="default-value">{row.defaultValue}</div>
            </div>
          </div>
          {!row.isSystemParam && (
            <div class="operations">
              <kui-tooltip content={t("reportSubject.paramsList.edit")}>
                <kui-icon
                  size={14}
                  icon={Edit}
                  onClick={() => onDialogOpen(false, row)}
                />
              </kui-tooltip>
              <kui-tooltip content={t("reportSubject.paramsList.delete")}>
                <kui-icon
                  size={14}
                  color="#f45e6c"
                  icon={Delete}
                  onClick={() => deleteParam(row)}
                />
              </kui-tooltip>
            </div>
          )}
        </div>
      );
    };
    const renderList = (name, list) => {
      return (
        <div class="rs-param-list-wrapper">
          <el-divider content-position="left">{name}</el-divider>
          {list.length ? (
            <div class="list-main">{list.map(renderListItem)}</div>
          ) : (
            <kui-empty />
          )}
        </div>
      );
    };

    const renderDefaultValue = () => {
      switch (formModel.value.paramType) {
        case ParamsType.TEXT:
          return <kui-input v-model={formModel.value.defaultValue}></kui-input>;
        case ParamsType.INTEGER:
          return (
            <kui-number
              v-model={formModel.value.defaultValue}
              step={1}
              step-strictly
              controls-position="right"
            />
          );
        case ParamsType.NUMBER:
          return (
            <kui-number
              v-model={formModel.value.defaultValue}
              controls-position="right"
            />
          );
        case ParamsType.DATE:
          return (
            <kui-date
              v-model={formModel.value.defaultValue}
              type="date"
              format={formModel.value.format || "YYYY-MM-DD"}
            />
          );
        case ParamsType.OBJECT:
          return (
            <kui-json-editor
              v-model={formModel.value.defaultValue}
              type="json"
              height="200"
            ></kui-json-editor>
          );
        case ParamsType.ARRAY:
          return (
            <kui-json-editor
              v-model={formModel.value.defaultValue}
              type="json"
              height="100"
            ></kui-json-editor>
          );
        default:
          return <div>{t("reportSubject.paramsList.pleaseSelectType")}</div>;
      }
    };

    return () => {
      const { systemParams, customParams } = unref(subjectInstance)!;

      return (
        <div class="rs-param-list">
          <div class="header">
            <div class="title">
              {t("reportSubject.paramsList.title")}
              {props.enableDbClick && (
                <kui-tooltip
                  effect="dark"
                  content={t("reportSubject.paramsList.dblclickTip")}
                  placement="right-start"
                >
                  <SvgIcon name="help" />
                </kui-tooltip>
              )}
            </div>

            <SvgIcon
              class="add-btn"
              name="add"
              onClick={() => onDialogOpen(true)}
            />
          </div>
          <div class="main">
            {renderList(t("reportSubject.paramsList.systemParams"), systemParams)}
            {renderList(t("reportSubject.paramsList.customParams"), customParams)}
            <kui-dialog
              v-model={formVisible.value}
              width="660px"
              title={formTitle.value}
              ok-callback={confirmAddEdit}
              destroy-on-close
            >
              <kui-form
                ref={formRef}
                model={formModel.value}
                items={formItems.value}
                label-width="100px"
                col-num={1}
              >
                {{
                  defaultValue() {
                    return renderDefaultValue();
                  },
                }}
              </kui-form>
            </kui-dialog>
          </div>
        </div>
      );
    };
  },
});
