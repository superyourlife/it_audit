/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2025-06-25 10:07:18
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, ref, reactive, withModifiers, computed } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import { intersectionBy } from "lodash-es";
import { useDict } from "../kui-wfm-select/dict";

import {
  Field as VanField,
  Popup as VanPopup,
  CheckboxGroup as VanCheckboxGroup,
  Checkbox as VanCheckbox,
  CellGroup as VanCellGroup,
  Cell as VanCell,
  Button as VanButton,
} from "vant";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";

export default defineComponent({
  name: "KuiWfmSelectMultiple",
  components: {
    VanField,
    VanCheckboxGroup,
    VanCheckbox,
    VanPopup,
    VanCellGroup,
    VanCell,
    VanButton,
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

    const target = reactive<any>({
      values: props.model[props.prop] || [],
      _values: [],
    });

    const showLabel = computed(() => {
      return intersectionBy(
        defaultOptions.value,
        target.values.map((item) => {
          return { [computedValueKey.value]: item };
        }),
        computedValueKey.value,
      )
        .map((item) => item[computedLabelKey.value])
        .join(",");
    });

    const onShow = () => {
      if (props.disabled) {
        return;
      }
      target._values = target.values;
      show.value = true;
    };

    const onClear = () => {
      if (props.disabled) {
        return;
      }
      target.values = [];
      target._values = [];
      props.model[props.prop] = [];
    };

    const checkboxRefs = ref<any[]>([]);

    const toggle = (index: number) => {
      checkboxRefs.value[index].toggle();
    };

    const onConfirm = () => {
      target.values = target._values;
      props.model[props.prop] = target._values;
      show.value = false;
    };

    return () => (
      <div class={s["form-m-select-multiple"]}>
        <van-field
          {...transToFieldProps(props)}
          {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={showLabel.value}
          is-link={!props.disabled}
          readonly
          label-width={Math.min(120, props.labelWidth || 0)}
          right-icon={!props.disabled && props.clearable && target.values.length && "clear"}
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
          <div style="max-height: 50vh; overflow-y: scroll;">
            <van-checkbox-group v-model={target._values}>
              <van-cell-group>
                {defaultOptions.value.map((item: any, index: number) => {
                  return (
                    <van-cell
                      title={item[computedLabelKey.value]}
                      key={item[computedValueKey.value]}
                      clickable
                      onClick={() => {
                        toggle(index);
                      }}
                      v-slots={{
                        "right-icon": () => {
                          return (
                            <van-checkbox
                              ref={(el) => {
                                checkboxRefs.value[index] = el;
                              }}
                              name={item[computedValueKey.value]}
                              onClick={withModifiers(() => {
                                toggle(index);
                              }, ["stop", "prevent"])}
                            />
                          );
                        },
                      }}
                    ></van-cell>
                  );
                })}
              </van-cell-group>
            </van-checkbox-group>
          </div>
        </van-popup>
      </div>
    );
  },
});
