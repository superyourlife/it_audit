import { defineComponent, onMounted, provide } from "vue";
import InputButton from "../input-button";
import { useBeanList } from "./useBeanList";
import { cloneDeep, pick, isFunction } from "lodash-es";
import "./index.scss";
import type { CallbackValue, CallbackType } from "./type";
import ParamItem from "./ParamItem";
export default defineComponent({
  name: "CallbackItemContent",
  components: { InputButton, ParamItem },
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
    // 操作触发时机
    operations: {
      type: Array,
      default: () => [],
    },
    // 回调时机：前置/后置
    timing: {
      type: String,
      default: "after",
    },
  },
  setup(props, { emit, expose }) {
    const operations = ref([]); // 接口触发时机
    const timing = ref(props.timing || "after"); // 回调时机
    const callbackType = ref(props.type || "bean");
    const { beanList, getBeanList } = useBeanList(props);

    const typeOpts: CallbackType[] = [
      { label: "Bean", value: "bean" },
      { label: "Url", value: "url" },
      ...props.extendTypes,
    ];

    const formRef = ref(null);

    const paramItemRef = ref(null);

    const extendModel = Object.keys(props.extendModel).reduce((acc, cur: string) => {
      return { ...props.extendModel[cur], ...acc };
    }, {});
    const defaultFormModel: CallbackValue = {
      bean: "",
      addressType: "ip",
      url: "",
      path: "",
      serviceName: "",
      retryCount: 0,
      param: [],
      ...extendModel,
    };

    const formModel = ref<CallbackValue>(cloneDeep(defaultFormModel));

    provide("CALLBACK_ITEM_COMP", {
      formModel,
      formRef,
    });

    const allItems = reactive({
      bean: [
        {
          mold: "select",
          label: "回调接口",
          prop: "bean",
          colspan: 2,
          filterable: true,
          clearable: true,
          options: beanList.value,
          required: true,
          labelKey: "beanName",
          valueKey: "beanId",
        },
      ],
      url: [
        {
          mold: "radioGroup",
          prop: "addressType",
          label: "调用方式",
          onChange: changeAddressType,
          options: [
            { label: "IP地址", value: "ip" },
            { label: "服务名称", value: "serviceName" },
          ],
        },
        {
          prop: "url",
          label: "调用地址",
          colspan: 2,
          required: true,
        },
        {
          prop: "path",
          label: "API",
          colspan: 2,
          required: true,
        },
        {
          prop: "serviceName",
          label: "服务名称",
          colspan: 2,
          required: true,
        },
        {
          mold: "number",
          prop: "retryCount",
          moldProps: {
            controlsPosition: "",
            min: 0,
          },
          label: "重复次数",
          colspan: 2,
        },
        {
          prop: "param",
          label: "回调参数",
          colspan: 2,
        },
      ],
    });

    const formItems = computed(() => allItems[callbackType.value]);

    watch(
      () => beanList.value,
      () => {
        allItems.bean[0].options = beanList.value;
      },
    );

    function handleChangeType() {
      if (callbackType.value === "url") {
        nextTick(changeAddressType);
      }
      const cb = typeOpts.find((opt) => opt.value === callbackType.value)?.change;
      if (isFunction(cb)) {
        cb({ value: callbackType.value, formModel: formModel.value, formRef: formRef.value });
      }
    }
    function changeAddressType() {
      const { addressType } = formModel.value;
      if (addressType === "ip") {
        formRef.value?.showFields(["url"]);
        formRef.value?.hideFields(["path", "serviceName"]);
      } else if (addressType === "serviceName") {
        formRef.value?.showFields(["path", "serviceName"]);
        formRef.value?.hideFields(["url"]);
      }
    }

    async function formSubmit() {
      await formRef.value?.validate();
      await paramItemRef.value?.validate();
      const { addressType, retryCount, url, path, serviceName, bean, param } = formModel.value;
      let modelValue: any;
      switch (callbackType.value) {
        case "bean":
          modelValue = bean;
          break;
        case "url":
          modelValue = {
            addressType,
            retryCount,
            param,
            url: addressType === "ip" ? url : "",
            path: addressType === "ip" ? "" : path,
            serviceName: addressType === "ip" ? "" : serviceName,
          };
          break;
        default:
          modelValue = pick(formModel.value, Object.keys(props.extendModel?.[callbackType.value]));
      }
      // 兼容细分场景
      if (props.operationOpts?.length) {
        modelValue = {
          operations: operations.value,
          timing: timing.value,
          type: callbackType.value,
          config: modelValue,
        };
      }
      return {
        modelValue,
        callbackType: callbackType.value,
      };
    }

    function formReset() {
      operations.value = [];
      timing.value = "after";
      callbackType.value = "bean";
      formRef.value?.resetFields();
    }

    onMounted(() => {
      formInit();
    });

    async function formInit() {
      if (!beanList.value?.length) {
        await getBeanList();
      }
      callbackType.value = props.type || "bean";
      operations.value = props.operations || [];
      timing.value = props.timing || "after";
      nextTick(() => {
        if (props.type === "bean") {
          formModel.value = Object.assign({}, defaultFormModel, {
            bean: props.modelValue || "",
          });
        } else {
          let _modelValue = props.modelValue;
          try {
            if (typeof props.modelValue === "string") {
              _modelValue = JSON.parse(props.modelValue as string);
            } else if (props.modelValue?.config) {
              _modelValue = props.modelValue.config;
            }
          } catch (error) {}
          formModel.value = Object.assign({}, defaultFormModel, _modelValue || {});
        }
        changeAddressType();
      });
    }

    expose({
      formSubmit,
      formReset,
      formInit,
    });

    return () => (
      <div class="callback-item-body">
        <div class="content">
          {props.operationOpts?.length ? (
            <kui-form-item label-width={85} label="接口触发时机" required>
              <kui-checkbox-group
                v-model={operations.value}
                options={props.operationOpts}
                onChange={handleChangeType}
              />
            </kui-form-item>
          ) : null}

          {props.operationOpts?.length ? (
            <kui-form-item label-width={85} label="回调时机" required>
              <kui-radio-group
                v-model={timing.value}
                options={[
                  { label: "前置", value: "before" },
                  { label: "后置", value: "after" },
                ]}
                border
              />
            </kui-form-item>
          ) : null}

          <kui-form-item label-width={85} label="回调类型">
            <kui-radio-group
              v-model={callbackType.value}
              options={typeOpts}
              onChange={handleChangeType}
              border
            ></kui-radio-group>
          </kui-form-item>
          {["bean", "url"].includes(callbackType.value) ? (
            <kui-form
              ref={formRef}
              items={formItems.value}
              model={formModel.value}
              col-num={2}
              inline={false}
            >
              {{
                param: () => (
                  <param-item ref={paramItemRef} v-model={formModel.value.param}></param-item>
                ),
                // ...props.extendSlots,
              }}
            </kui-form>
          ) : (
            props.extendForm?.({
              callbackType: callbackType.value,
              // formModel: formModel.value,
            })
          )}
        </div>
      </div>
    );
  },
});
