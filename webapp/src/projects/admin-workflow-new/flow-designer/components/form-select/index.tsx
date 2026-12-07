/*
 * @Author: penghq <penghq@szkingdom.com>
 * @Date: 2024-05-20 14:46:15
 * @LastEditors: penghq <penghq@szkingdom.com>
 * @LastEditTime: 2024-07-25 15:01:12
 * @Description:
 * @FilePath: /web/src/projects/admin-workflow-new/flow-designer/components/form-select/index.tsx
 */
import { defineComponent, ref, watch, h, resolveComponent } from "vue";
import "./index.scss";
import FormSelectPage from "../form-select-page/index";
import InputButton from "../input-button";
export default defineComponent({
  name: "FormSelect",
  components: {
    FormSelectPage,
    InputButton,
  },
  props: {
    // 格式为code:version
    modelValue: {
      type: String,
      default: "",
    },
    formName: {
      type: String,
      default: "",
    },
    title: {
      type: String,
      default: "设置表单",
    },
    dialogProps: {
      type: Object,
      default: () => {},
    },
    variant: {
      type: String,
      default: "default",
    },
  },
  emits: ["update:modelValue", "update:formName", "form-selected"],
  setup(props, { emit }) {
    const dialogRef = ref(null);
    const visible = ref(false);
    const templateId = ref("");
    const templateName = ref("");

    watch(
      [() => props.modelValue, () => props.formName],
      () => {
        templateId.value = props.modelValue;
        templateName.value = props.formName;
      },
      { immediate: true },
    );

    const openDialog = () => {
      visible.value = true;
    };

    const onClear = () => {
      emit("update:modelValue", "");
    };

    function handleClickOk() {
      emit("form-selected");
      emit("update:modelValue", templateId.value ?? "");
      emit("update:formName", templateName.value ?? "");
      if (typeof props.dialogProps?.okCallback === "function") props.dialogProps.okCallback();
      visible.value = false;
    }

    const renderContent = () => (
      <div class="content-wrap">
        {h(resolveComponent("FormSelectPage"), {
          modelValue: templateId.value,
          "onUpdate:modelValue": (val) => (templateId.value = val),
          "onUpdate:formName": (val) => (templateName.value = val),
        })}
      </div>
    );
    return () => (
      <>
        <InputButton
          icon="kui-icon-search"
          mold-props={{ modelValue: props.modelValue, showTooltip: true, variant: props.variant }}
          model-value={props.modelValue}
          onBtnClick={openDialog}
          onClear={onClear}
        />
        <kui-dialog
          ref={dialogRef}
          class="input-dialog"
          v-model={visible.value}
          title={props.title}
          {...props.dialogProps}
          ok-callback={handleClickOk}
        >
          {{
            default: renderContent,
          }}
        </kui-dialog>
      </>
    );
  },
});
