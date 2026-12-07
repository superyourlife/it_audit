import { defineComponent } from "vue";
import InputButton from "../input-button";
import "./index.scss";
import ParamItem from "./ParamItem";
import CallbackItemContent from "./content";
export default defineComponent({
  name: "CallbackItem",
  components: { InputButton, ParamItem, CallbackItemContent },
  emits: ["update:type", "update:modelValue"],
  props: {
    type: {
      type: String,
      required: true,
    },
    title: String,
    modelValue: {
      type: [String, Object],
      default: "",
    },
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
    // extendItems: {
    //   type: Array as PropType<CallbackType[]>,
    //   default: () => ({}),
    // },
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
  setup(props, { emit }) {
    const { $confirm } = getCurrentInstance()?.proxy!;
    const formContentRef = ref(null);
    const dialogVisible = ref(false);

    const dialogBtns = [
      {
        text: "重置",
        type: "default",
        click: handleReset,
      },
    ];

    const displayValue = computed(() => {
      if (!props.type) return "";
      let displayText = "";
      switch (props.type) {
        case "bean":
          displayText = props.modelValue ? `bean: ${props.modelValue}` : "";
          break;
        case "url":
          let _modelValue: any = props.modelValue;
          try {
            _modelValue = JSON.parse(props.modelValue as string);
          } catch (error) {}
          if (_modelValue.addressType === "ip") {
            displayText = `ip: ${_modelValue.url}`;
          } else {
            displayText = `{serviceName:${_modelValue.serviceName},path:${_modelValue.path}}`;
          }
          break;
        default:
          displayText = props.getDisplayText?.(props.type, props.modelValue);
      }
      return displayText ?? "";
    });

    async function handleConfirm() {
      const { modelValue, callbackType } = await formContentRef.value?.formSubmit();
      emit("update:type", callbackType);
      emit("update:modelValue", modelValue);
      dialogVisible.value = false;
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

    async function handleOpenDialog() {
      dialogVisible.value = true;
    }

    return () => (
      <>
        <input-button
          icon="kui-icon-operation"
          mold-props={{ modelValue: displayValue.value, showTooltip: true, variant: props.variant }}
          onBtnClick={handleOpenDialog}
          onClear={handleReset}
        />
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
          <CallbackItemContent ref={formContentRef} {...props} />
        </kui-dialog>
      </>
    );
  },
});
