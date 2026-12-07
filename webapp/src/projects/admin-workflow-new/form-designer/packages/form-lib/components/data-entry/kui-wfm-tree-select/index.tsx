/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2025-07-01 13:17:57
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, ref, withModifiers } from "vue";
import s from "./index.module.scss";
import { CommonDataEntryProps } from "../../../config/index";
import KuiWfFormItem from "../../common/kui-wf-form-item";

import {
  Field as VanField,
  Popup as VanPopup,
  RadioGroup as VanRadioGroup,
  Radio as VanRadio,
  CheckboxGroup as VanCheckboxGroup,
  Checkbox as VanCheckbox,
  CellGroup as VanCellGroup,
  Cell as VanCell,
  Button as VanButton,
  Icon as VanIcon,
  Search as VanSearch,
} from "vant";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { useTreeSelect } from "./hooks";

export default defineComponent({
  name: "KuiWfmTreeSelect",
  components: {
    KuiWfFormItem,
    VanField,
    VanRadioGroup,
    VanRadio,
    VanCheckboxGroup,
    VanCheckbox,
    VanPopup,
    VanCellGroup,
    VanCell,
    VanButton,
    VanIcon,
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
    data: {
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
    checkStrictly: Boolean,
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
    const { $message } = getCurrentInstance()?.proxy!;
    const show = ref(false);

    const instance = getCurrentInstance();
    const {
      clearLevelRecords,
      options,
      currentLevel,
      recordLevel,
      backLevel,
      selectRecord,
      selectRecordLabel,
      keyword,
      search,
    } = useTreeSelect(instance, props);

    const onShow = () => {
      if (props.disabled) {
        return;
      }
      selectRecord.value = props.model[props.prop] || "";
      show.value = true;
      keyword.value = "";
      search();
    };

    const onClear = () => {
      clearTimer();
      if (props.disabled) {
        return;
      }
      selectRecord.value = "";
      props.model[props.prop] = "";
      temp.value = "";
      clearLevelRecords();
    };

    const onConfirm = () => {
      clearTimer();
      if (!selectRecord.value.length) {
        $message.info("请选择");
        return;
      }
      props.model[props.prop] = selectRecord.value;
      temp.value = selectRecordLabel.value;
      show.value = false;
    };

    const temp = ref();

    const getLabel = () => {
      if (attrs.formatter) {
        return attrs.formatter(props.model, props.model[props.prop]);
      } else {
        return selectRecordLabel.value;
      }
    };

    let timer: any = null;
    const formatLabelIfNeed = () => {
      temp.value = getLabel();
      if (attrs.formatter && !temp.value) {
        timer = setTimeout(() => {
          formatLabelIfNeed();
        }, 1000);
      }
    };
    formatLabelIfNeed();

    const clearTimer = () => {
      if (timer) {
        clearTimeout(timer);
        timer = null;
      }
    };

    return () => (
      <div class={s["form-m-select"]}>
        <van-field
          {...transToFieldProps(props)}
          // {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          placeholder={props.disabled ? "--" : props.placeholder}
          v-model={temp.value}
          is-link={!props.disabled}
          readonly
          label-width={Math.min(120, props.labelWidth || 0)}
          right-icon={!props.disabled && props.clearable && temp.value.length && "clear"}
          type={props.disabled ? "textarea" : attrs._pd || ""}
          autosize={true}
          rows={1}
          onClick={onShow}
          onClickRightIcon={withModifiers(onClear, ["stop", "prevent"])}
        ></van-field>
        <van-popup v-model:show={show.value} position="bottom" style={{ padding: "32px 12px" }}>
          <div class="flex flex-justify-between mb-4">
            <div class="flex">
              {currentLevel.value && (
                <van-button
                  hairline={false}
                  size="small"
                  icon="arrow-left"
                  onClick={() => {
                    backLevel();
                  }}
                >
                  返回上一级
                </van-button>
              )}
              {currentLevel.value && <div class="w-16px"></div>}
              <van-button hairline={false} size="small" onClick={() => (show.value = false)}>
                取消
              </van-button>
            </div>
            <van-button hairline={false} size="small" type="primary" onClick={onConfirm}>
              确定
            </van-button>
          </div>
          <div style="height: 50vh; overflow-y: scroll;">
            {props.filterable && (
              <div>
                <van-search
                  v-model={keyword.value}
                  placeholder="请输入搜索关键词"
                  onSearch={search}
                  clearable={false}
                  right-icon={"clear"}
                  onClickRightIcon={withModifiers(() => {
                    keyword.value = "";
                    search();
                  }, ["stop", "prevent"])}
                />
              </div>
            )}
            {(props.checkStrictly || props.multiple) && (
              <div class="font-size-13px pb-2">当前选择: {selectRecordLabel.value}</div>
            )}
            <van-radio-group v-model={selectRecord.value}>
              <van-cell-group>
                {options.value.map((item: any) => {
                  return (
                    <van-cell
                      title={item[props.labelKey]}
                      clickable
                      onClick={() => {
                        recordLevel(item[props.valueKey]);
                      }}
                      v-slots={{
                        "right-icon": () => {
                          return item.children && item.children.length && !props.checkStrictly ? (
                            <van-icon name="arrow" />
                          ) : (
                            <van-radio name={item[props.valueKey]} />
                          );
                        },
                      }}
                    ></van-cell>
                  );
                })}
                {options.value.length === 0 && (
                  <div class="font-size-13px text-center pt-2 pb-2">无数据</div>
                )}
              </van-cell-group>
            </van-radio-group>
          </div>
        </van-popup>
      </div>
    );
  },
});
