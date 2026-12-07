/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2025-07-11 16:14:36
 * @LastEditors: luoguo
 * @Description:
 */
import {
  defineComponent,
  ref,
  reactive,
  withModifiers,
  watch,
  nextTick,
  computed,
} from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import {
  Field as VanField,
  Popup as VanPopup,
  RadioGroup as VanRadioGroup,
  Radio as VanRadio,
  CellGroup as VanCellGroup,
  Cell as VanCell,
  Button as VanButton,
  Search as VanSearch,
} from "vant";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { useDict } from "./dict";

export default defineComponent({
  name: "KuiWfmSelect",
  components: {
    KuiWfFormItem,
    VanField,
    VanRadioGroup,
    VanRadio,
    VanPopup,
    VanCellGroup,
    VanCell,
    VanButton,
    VanSearch,
  },
  props: {
    ...CommonDataEntryProps,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
    placeholder: {
      type: String,
      default: "请选择",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
    options: {
      type: Array,
      default: () => [],
    },
    labelKey: {
      type: String,
      default: "label",
    },
    valueKey: {
      type: String,
      default: "value",
    },
    dict: {
      type: String,
      default: "",
    },
    multiple: {
      type: Boolean,
      default: false,
    },
    multipleLimit: Number,
    filterable: {
      type: Boolean,
      default: false,
    },
    collapseTags: Boolean,
    collapseTagsTooltip: Boolean,
    autoSelect: Boolean,
    fitInputWidth: Boolean,
    allowCreate: Boolean,
    remote: Boolean,
    remoteMethod: Function,
    remoteDelay: Number,
    noMatchText: String,
    noDataText: String,
    useVirtual: Boolean,
    checkAll: Boolean,
    checkAllBtnPosition: String,
    formatSelectOption: Function,
    rules: Array,

    loadFilter: {
      type: [String, Array, Function] as PropType<string | any[] | (<T>(options: T) => T) | null>,
      default: null,
    },
    formatSelectOptionLabel: {
      type: Function,
      default: undefined,
    },
    labelSeparator: {
      type: String,
      default: "-",
    },
  },
  setup(props, { attrs }) {
    const show = ref(false);

    const instance = getCurrentInstance();
    const { computedLabelKey, computedValueKey, defaultOptions } = useDict(instance, props);

    // 支持搜索，最多展示100个；项目上可以一次返1万多个数据，页面直接卡死
    const searchTxt = ref("");
    const displayOptions = computed(() => {
      let res = defaultOptions.value;
      if (searchTxt.value) {
        res = defaultOptions.value.filter((item) => {
          return (
            `${item[computedLabelKey.value]}`.indexOf(searchTxt.value) != -1 ||
            `${item[computedValueKey.value]}`.indexOf(searchTxt.value) != -1
          );
        });
      }
      return res.length > 100 ? res.slice(0, 100) : res;
    });

    const getLabel = () => {
      if (attrs.formatter) {
        return attrs.formatter(props.model, props.model[props.prop]);
      } else {
        return (
          defaultOptions.value.find(
            (opt) => opt[computedValueKey.value] === props.model[props.prop],
          )?.[computedLabelKey.value] || ""
        );
      }
    };

    const target = reactive<any>({
      label: getLabel(),
      value: props.model[props.prop],
      _label: "",
      _value: "",
    });

    watch([defaultOptions, () => props.model], () => {
      nextTick(() => {
        target.label = getLabel();
      });
    });

    watch(
      () => props.model,
      () => {
        nextTick(() => {
          target.label = getLabel();
        });
      },
      { deep: true },
    );

    let timer: any = null;
    const formatLabelIfNeed = () => {
      if (attrs.formatter) {
        target.label = getLabel();
        if (!target.label) {
          timer = setTimeout(() => {
            formatLabelIfNeed();
          }, 1000);
        }
      }
    };
    formatLabelIfNeed();

    const clearTimer = () => {
      if (timer) {
        clearTimeout(timer);
        timer = null;
      }
    };

    const onShow = () => {
      if (props.disabled) {
        return;
      }
      target._label = target.label;
      target._value = target.value;
      show.value = true;
    };

    const onClear = () => {
      clearTimer();
      if (props.disabled) {
        return;
      }
      target.label = "";
      target.value = "";
      target._label = "";
      target._value = "";
      props.model[props.prop] = "";
    };

    const onConfirm = () => {
      clearTimer();
      target.label = target._label;
      target.value = target._value;
      props.model[props.prop] = target._value;
      show.value = false;
    };

    return () => (
      <div class={s["form-m-select"]}>
        <van-field
          {...transToFieldProps(props)}
          // {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={target.label}
          is-link={!props.disabled}
          readonly
          label-width={Math.min(120, props.labelWidth || 0)}
          right-icon={!props.disabled && props.clearable && target.value && "clear"}
          type={props.disabled ? "textarea" : attrs._pd || ""}
          autosize={true}
          rows={1}
          onClick={onShow}
          onClickRightIcon={withModifiers(onClear, ["stop", "prevent"])}
        ></van-field>
        <van-popup v-model:show={show.value} position="bottom" style={{ padding: "32px 12px" }}>
          <div class="flex flex-justify-between mb-4">
            <van-button hairline={false} size="small" onClick={() => (show.value = false)}>
              取消
            </van-button>
            <van-button hairline={false} size="small" type="primary" onClick={onConfirm}>
              确定
            </van-button>
          </div>
          <div>
            <van-search v-model={searchTxt.value} placeholder="请输入搜索关键词" />
          </div>
          <div style="max-height: 50vh; overflow-y: scroll;">
            <van-radio-group v-model={target._value}>
              <van-cell-group>
                {displayOptions.value.map((item: any) => {
                  return (
                    <van-cell
                      title={item[computedLabelKey.value] || item[props.labelKey]}
                      clickable
                      onClick={() => {
                        target._label = item[computedLabelKey.value] || item[props.labelKey];
                        target._value = item[computedValueKey.value] || item[props.valueKey];
                      }}
                      v-slots={{
                        "right-icon": () => {
                          return (
                            <van-radio
                              name={item[computedValueKey.value] || item[props.valueKey]}
                              onClick={withModifiers(() => {
                                target._label =
                                  item[computedLabelKey.value] || item[props.labelKey];
                                target._value =
                                  item[computedValueKey.value] || item[props.valueKey];
                              }, ["stop", "prevent"])}
                            />
                          );
                        },
                      }}
                    ></van-cell>
                  );
                })}
              </van-cell-group>
            </van-radio-group>
          </div>
        </van-popup>
      </div>
    );
  },
});
