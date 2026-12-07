import { defineComponent, ref, computed, PropType } from "vue";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { VueDraggable } from "vue-draggable-plus";
import { Delete, MoreFilled } from "@element-plus/icons-vue";
import { IField } from "/@/projects/report-dashboard/types";
import IconFiledText from "/@/assets/icons/field-text.svg";
import IconFiledValue from "/@/assets/icons/field-value.svg";
import DropdownMenu from "./dropdown-menu";
import FormatDialog from "./format-dialog";
import DisplayNameDialog from "./display-name-dialog";
import "./index.scss";

export default defineComponent({
  name: "FieldDropZone",
  props: {
    type: {
      type: Array,
      default: () => ["METRIC"],
    },
    modelValue: {
      type: Array as PropType<IField[]>,
      default: () => [],
    },
    limitCheck: {
      type: Function as any,
      default: () => ({
        valid: true,
      }),
    },
    dropdownOptions: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const temp = ref<any>({});
    const formatDialogVisible = ref(false);
    const displayNameDialogVisible = ref(false);
    const val = computed({
      get() {
        return props.modelValue as IField[];
      },
      set(v) {
        setValue(v);
      },
    });

    const setValue = (v: IField[]) => {
      const result = props.limitCheck ? props.limitCheck?.(v) : true;
      if (!result.valid) {
        ElMessage.warning(result.msg);
        return;
      }
      // 去重 + 忽略 label 字段
      const uniqueV = v.reduce((acc: any[], curr) => {
        if (!acc.some((item) => item.id === curr.id) && props.type.includes(curr.fieldCategory)) {
          acc.push({
            id: curr.id,
            fieldName: curr.fieldName,
            fieldCategory: curr.fieldCategory,
            formatter: curr.formatter || undefined,
            sort: curr.sort || undefined,
            displayName: curr.displayName || undefined,
            // 混合图
            isLine: curr.isLine || undefined,
            isRight: curr.isRight || undefined,
          });
        }
        return acc;
      }, [] as IField[]);
      emit("update:modelValue", uniqueV);
    };

    const onDelete = (item: IField) => {
      emit(
        "update:modelValue",
        props.modelValue.filter((i) => i.id !== item.id),
      );
    };

    const handleCmd = (cmd, field) => {
      if (cmd === "format") {
        temp.value = field;
        formatDialogVisible.value = true;
      } else if (cmd === "displayName") {
        temp.value = field;
        displayNameDialogVisible.value = true;
      }
    };

    const setFormatter = (model) => {
      const t = val.value.find((i) => i.id === temp.value.id);
      if (t) {
        t.formatter = model;
      }
    };

    const setDisplayName = (displayName) => {
      const t = val.value.find((i) => i.id === temp.value.id);
      if (t) {
        t.displayName = displayName;
      }
    };

    const renderItem = (field: IField) => {
      const icon = field.fieldCategory === "METRIC" ? IconFiledValue : IconFiledText;
      const color = field.fieldCategory === "METRIC" ? "#26bf59" : "2e74ff";
      return (
        <div class="bi-field-dropzone-list-item" key={field.id || field.fieldName}>
          <kui-svg-icon class="icon" data={icon} color={color} />
          <span class="label" style={{ color }}>
            {field.displayName || field.fieldName}
          </span>
          <kui-icon class="del-btn" onClick={() => onDelete(field)}>
            <Delete />
          </kui-icon>
          {props.dropdownOptions?.length > 0 && (
            <DropdownMenu
              options={props.dropdownOptions}
              field={field}
              onCommand={(cmd) => handleCmd(cmd, field)}
            >
              <kui-icon class="more-btn">
                <MoreFilled />
              </kui-icon>
            </DropdownMenu>
          )}
        </div>
      );
    };

    return () => {
      return (
        <div class="bi-field-dropzone">
          <VueDraggable v-model={val.value} class="bi-field-dropzone-list" group="field">
            {!props.modelValue.length && (
              <span class="dropzone-tip ignore-elements">
                {t("reportDashboard.settingsPane.fieldsDropzone.dragFieldsHere")}
              </span>
            )}
            {props.modelValue.map((field) => renderItem(field))}
          </VueDraggable>
          <FormatDialog
            v-model={formatDialogVisible.value}
            field={temp.value}
            onSubmit={setFormatter}
          />
          <DisplayNameDialog
            v-model={displayNameDialogVisible.value}
            field={temp.value}
            onSubmit={setDisplayName}
          />
        </div>
      );
    };
  },
});
