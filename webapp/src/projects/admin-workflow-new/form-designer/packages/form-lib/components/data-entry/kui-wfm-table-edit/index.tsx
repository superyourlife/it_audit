/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2025-07-08 14:35:49
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent, watch } from "vue";
import s from "./index.module.scss";

import {
  CellGroup as VanCellGroup,
  Cell as VanCell,
  Button as VanButton,
  Field as VanField,
} from "vant";
import KuiWfmInput from "../kui-wfm-input";
import KuiWfmSelect from "../kui-wfm-select";
import KuiWfmSelectMultiple from "../kui-wfm-select-multiple";
import KuiWfmSwitch from "../kui-wfm-switch";
import KuiWfmTextarea from "../kui-wfm-textarea";
import KuiWfmDate from "../kui-wfm-date";
import KuiWfmTime from "../kui-wfm-time";
import KuiWfmNumberFormat from "../kui-wfm-number-format";
import KuiWfmTreeSelect from "../kui-wfm-tree-select";
import KuiWfmCascader from "../kui-wfm-cascader";
import KuiWfmUpload from "../kui-wfm-upload/kuiUpload";
import { transRules } from "../kui-wfm-input/utils";

export default defineComponent({
  name: "KuiWfmTableEdit",
  components: {
    VanCellGroup,
    VanCell,
    VanButton,
    VanField,
    KuiWfmInput,
    KuiWfmSelect,
    KuiWfmSelectMultiple,
    KuiWfmSwitch,
    KuiWfmTextarea,
    KuiWfmDate,
    KuiWfmTime,
    KuiWfmNumberFormat,
    KuiWfmTreeSelect,
    KuiWfmCascader,
    KuiWfmUpload,
  },
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    label: String,
    items: {
      type: Array,
      default: () => [],
    },
    data: {
      type: Array,
      default: () => [],
    },
    addable: {
      type: Boolean,
      default: true,
    },
    editable: {
      type: Boolean,
      default: true,
    },
    deletable: {
      type: Boolean,
      default: true,
    },
    disabled: {
      type: Boolean,
      default: false,
    },
    required: {
      type: Boolean,
      default: false,
    },
  },
  emits: ["onAdd", "addData", "rowSave", "afterDelete"],
  setup(props, { attrs, emit }) {
    const onAdd = () => {
      props.data.push({});
      emit("onAdd");
      emit("addData"); // 只是为了和PC端事件统一
    };


    const onRemove = (idx) => {
      props.data.splice(idx, 1);
      emit("afterDelete");
    };

    const temp = ref<any>(props.data?.length);

    watch(
      () => props.data,
      (n) => {
        temp.value = n ? props.data?.length : "";
      },
    );

    return () => {
      return (
        <van-field
          rules={transRules(props, attrs)}
          v-model={temp.value}
          v-slots={{
            input: () => (
              <div
                class={s["form-m-table-edit"]}
                style={{ backgroundColor: "#f7f8fa", paddingBottom: "8px" }}
              >
                <div
                  class="flex flex-justify-between pl-4 pr-4 pt-3 pb-3"
                  style={{ borderBottom: "1px solid #eeeeee" }}
                >
                  <span>
                    {props.required && (
                      <span
                        style={{ color: "var(--van-field-required-mark-color)", padding: "0 2px" }}
                      >
                        *
                      </span>
                    )}
                    {props.label}
                  </span>
                  {!props.disabled && props.addable && (
                    <van-button icon="plus" type="primary" size="mini" onClick={onAdd} />
                  )}
                </div>
                {props.data?.map((data, index) => {
                  return (
                    <div class="flex">
                      <van-cell-group class="flex-1" style={{ marginTop: "8px !important" }} inset>
                        {props.items.map((item) => {
                          if (
                            item.mold === "select" ||
                            item.mold === "uSelect" ||
                            item.mold === "radio" ||
                            item.mold === "radio-group"
                          ) {
                            return (
                              <kui-wfm-select
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-select>
                            );
                          } else if (item.mold === "checkbox" || item.mold === "checkbox-group") {
                            return (
                              <kui-wfm-select-multiple
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-select-multiple>
                            );
                          } else if (item.mold === "switch") {
                            return (
                              <kui-wfm-switch
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-switch>
                            );
                          } else if (item.mold === "textarea") {
                            return (
                              <kui-wfm-textarea
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-textarea>
                            );
                          } else if (item.mold === "date") {
                            return (
                              <kui-wfm-date
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-date>
                            );
                          } else if (item.mold === "time") {
                            return (
                              <kui-wfm-time
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-time>
                            );
                          } else if (item.mold === "number-format") {
                            return (
                              <kui-wfm-number-format
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-number-format>
                            );
                          } else if (item.mold === "tree-select") {
                            return (
                              <kui-wfm-tree-select
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-tree-select>
                            );
                          } else if (item.mold === "cascader") {
                            return (
                              <kui-wfm-cascader
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-cascader>
                            );
                          } else if (item.mold === "upload") {
                            return (
                              <kui-wfm-upload
                                model={data}
                                {...item}
                                {...item.props}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-upload>
                            );
                          } else {
                            return (
                              <kui-wfm-input
                                model={data}
                                {...item}
                                {...item.props}
                                type={item.mold == "number" ? "number" : "text"}
                                disabled={!props.editable || props.disabled}
                              ></kui-wfm-input>
                            );
                          }
                        })}
                      </van-cell-group>
                      {!props.disabled && props.deletable && (
                        <div class="mr-4 flex flex-col flex-items-center flex-justify-center">
                          <van-button
                            icon="minus"
                            type="danger"
                            size="mini"
                            onClick={() => onRemove(index)}
                          />
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            ),
          }}
        ></van-field>
      );
    };
  },
});
