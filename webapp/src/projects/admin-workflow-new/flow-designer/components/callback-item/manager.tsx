import { defineComponent } from "vue";
import CallbackItem from "./index.tsx";
import CallbackItemContent from "./content";
import InputButton from "../input-button";
import { pick, omit } from "lodash-es";
export default defineComponent({
  name: "CallbackItemManager",
  components: {
    CallbackItem,
    InputButton,
  },
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    type: {
      type: String,
      required: true,
    },
    title: String,
    variant: {
      type: String,
      default: "fill",
    },
    getBeanListParam: {
      type: Object,
      default: () => ({}),
    },
    extendTypes: {
      type: Array,
      default: () => [],
    },
    extendModel: {
      type: Object,
      default: () => ({}),
    },
    getDisplayText: {
      type: Function,
      default: undefined,
    },
    extendForm: {
      type: Function,
      default: undefined,
    },
    operationOpts: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { $confirm } = getCurrentInstance()?.proxy!;
    const formContentRef = ref(null);
    const dialogVisible = ref(false);
    const isNew = ref(false); // 是否是新增
    const defaultCallbackContentProps = {
      operations: [],
    };
    const callbackContentProps = ref(defaultCallbackContentProps);

    const dialogBtns = [
      {
        text: "重置",
        type: "default",
        click: handleReset,
      },
    ];

    async function handleConfirm() {
      const { modelValue, callbackType } = await formContentRef.value?.formSubmit();
      if (isNew.value) {
        emit("update:modelValue", [modelValue, ...props.modelValue]);
        dialogVisible.value = false;
        return;
      }
    }

    function remove(index: number) {
      emit(
        "update:modelValue",
        props.modelValue.filter((_, i) => i !== index),
      );
    }

    function handleCancel() {
      formContentRef.value?.formReset();
      dialogVisible.value = false;
    }

    function handleReset() {
      $confirm("确定重置吗？", "提示", {
        type: "warning",
      })
        .then(() => {
          formContentRef.value?.formReset();
          emit("update:type", "");
          emit("update:modelValue", "");
        })
        .catch(() => {});
    }

    function transLabel(value: string) {
      return props.operationOpts.find((item) => item.value === value)?.label || value;
    }

    function getDisplayValue(modelValue) {
      const type = modelValue?.type;
      if (!type) return "";
      const timingLabel = modelValue?.timing === "before" ? "[前置]" : "[后置]";
      let displayText = timingLabel + "[" + modelValue.operations.map((op) => transLabel(op)).join(",") + "] ";
      switch (type) {
        case "bean":
          displayText += modelValue ? `bean: ${modelValue.config}` : "";
          break;
        case "url":
          let _modelValue: any = modelValue.config;
          if (_modelValue.addressType === "ip") {
            displayText += `ip: ${_modelValue.url}`;
          } else {
            displayText = `{serviceName:${_modelValue.serviceName},path:${_modelValue.path}}`;
          }
          break;
        default:
          displayText = props.getDisplayText?.(type, modelValue);
      }
      return displayText ?? "";
    }

    async function handleOpenDialog(flag = true, editContent = {}) {
      isNew.value = flag;
      dialogVisible.value = true;
      console.log(editContent);
      if (!flag) {
        callbackContentProps.value = pick(editContent, ["operations", "timing", "config", "type"]);
      } else {
        callbackContentProps.value = defaultCallbackContentProps;
      }
    }

    return () => (
      <div style="width: 100%;">
        <kui-button
          icon="kui-icon-plus"
          type="default"
          width="100%"
          block={true}
          onClick={() => handleOpenDialog(true)}
        >
          新增
        </kui-button>
        <kui-dialog
          v-model={dialogVisible.value}
          class="callback-item-dialog"
          title={props.title}
          append-to-body
          destroy-on-close
          show-close={false}
          ok-callback={handleConfirm}
          cancel-callback={handleCancel}
          btns={dialogBtns}
        >
          <CallbackItemContent
            ref={formContentRef}
            {...omit(props, ["modelValue"])}
            {...callbackContentProps.value}
            modelValue={callbackContentProps.value.config || {}}
          />
        </kui-dialog>
        <kui-space style="width: 100%;margin-top: 16px;" direction="vertical">
          {(props.modelValue || []).map((item, index) => {
            const displayValue = getDisplayValue(item);
            return (
              <div style="display: flex;gap: 8px">
                <input-button
                  icon="kui-icon-operation"
                  mold-props={{
                    modelValue: displayValue,
                    showTooltip: true,
                    variant: props.variant,
                  }}
                  style="flex:1"
                  onBtnClick={() => handleOpenDialog(false, item)}
                  onClear={handleReset}
                />
                <kui-button
                  icon="kui-icon-delete"
                  type="default"
                  onClick={() => remove(index)}
                ></kui-button>
              </div>
            );
          })}
        </kui-space>
      </div>
    );
  },
});
