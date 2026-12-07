import { defineComponent, getCurrentInstance, reactive, nextTick, onMounted, watch } from "vue";
import s from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import {
  CommonDataEntryProps,
} from "../../../config/index";

import { Field as VanField, Cell as VanCell, CellGroup as VanCellGroup } from "vant";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";

export default defineComponent({
  name: "FileUpload",
  components: {
    VanField,
    VanCellGroup,
    VanCell,
  },
  props: {
    ...CommonDataEntryProps,
    label: {
      type: String,
      default: "上传附件",
    },
    modelValue: {
      type: Array,
      default: () => [],
    },
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
    action: {
      type: String,
      default: "/workflow/page/file/upload",
    },
    contractUrl: {
      type: String,
      default: "",
    },
    clearable: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { attrs, emit }) {
    const { $confirm, $message } = getCurrentInstance()?.proxy!;
    const { api } = getEditor()?.get("business");
    const tableData = ref([]);

    const items = reactive([
      {
        prop: "fileName",
        label: "文件名称",
      },
      {
        prop: "creator",
        label: "上传人",
      },
      {
        prop: "operateTime",
        label: "上传时间",
        formatter: (row, column, value, index) => {
          return formatToDateTime(value);
        },
      },
      {
        prop: "fileSize",
        label: "大小（Kb）",
        formatter: (row, column, value, index) => {
          return Math.round((value / 1024) * 100) / 100;
        },
      },
      {
        type: "button",
        btns: [
          {
            text: "删除",
            click: handleRemoveFile,
          },
          {
            text: "替换",
            click: handleReplaceFile,
          },
        ],
      },
    ]);

    watch(
      () => props.modelValue,
      async () => {
        await nextTick();
        updateTableData();
      },
      {
        immediate: true,
      },
    );

    async function updateTableData() {
      if (!props.modelValue?.length) {
        tableData.value = [];
        return;
      }
      const { data } = await api.getFileListDetail({ fileCodeList: props.modelValue });
      tableData.value = data;
    }

    function formatToDateTime(dateStr) {
      const parts = dateStr.split(" ");
      // 将年月日时分秒分别提取出来
      const year = parts[0].slice(0, 4);
      const month = parts[0].slice(4, 6);
      const day = parts[0].slice(6, 8);
      const hour = parts[1].slice(0, 2);
      const minute = parts[1].slice(2, 4);
      const second = parts[1].slice(4, 6);
      // 创建一个新的日期对象
      const date = new Date();
      // 设置日期对象的年份、月份、日期、小时、分钟和秒数
      date.setFullYear(year);
      date.setMonth(parseInt(month) - 1); // 月份从0开始计数
      date.setDate(day);
      date.setHours(hour);
      date.setMinutes(minute);
      date.setSeconds(second);
      return date.toLocaleString();
    }

    function handleRemoveFile(file) {
      $confirm(`确认删除文件【${file.fileName}】吗`, "提示", {
        type: "warning",
        confirmButtonText: "确认",
        cancelButtonText: "取消",
      })
        .then((_) => {
          const fileCodeList = props.modelValue.filter((code) => code !== file.fileCode);
          emit("update:modelValue", fileCodeList);
        })
        .catch((_) => {});
    }

    const uploadBtnRef = ref();
    const uploadRef = ref();
    const fileReplaced = ref(null);
    function handleReplaceFile(file) {
      fileReplaced.value = file.fileCode;
      uploadRef.value?.$el?.querySelector(".el-upload__input")?.click();
    }

    async function uploadRequest(options) {
      const formData = new FormData();
      formData.append("file", options.file);
      const { data } = await api.handleUploadFile(formData);
      if (fileReplaced.value) {
        const newFileCodeList = [...props.modelValue];
        const index = newFileCodeList.findIndex((code) => code === fileReplaced.value);
        newFileCodeList.splice(index, 1, data);
        emit("update:modelValue", newFileCodeList);
        return;
      }
      emit("update:modelValue", [...props.modelValue, data]);
    }

    async function queryContract() {
      $message.info("需要自定义开发此功能");
    }
    onMounted(() => {
      // props.modelValue.length && updateTableData();
    });

    return () => (
      <div class={s["wf-file-upload"]}>
        <van-field
          {...transToFieldProps(props)}
          {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          v-model={props.modelValue}
          clearable={false}
          v-slots={{
            input: () => {
              return (
                <kui-upload ref={uploadRef} show-file-list={false} http-request={uploadRequest}>
                  {{
                    trigger: () => (
                      <kui-button
                        size="small"
                        ref={uploadBtnRef}
                        stop-click={false}
                        disabled={attrs.disabled}
                      >
                        上传
                      </kui-button>
                    ),
                    default: () => (
                      <kui-button
                        size="small"
                        class={s["custom-btn"]}
                        onClick={queryContract}
                        disabled={attrs.disabled}
                      >
                        自动抓取合同
                      </kui-button>
                    ),
                  }}
                </kui-upload>
              );
            },
          }}
        />

        {/* <div
          class="flex flex-justify-between pl-4 pr-4 pt-3 pb-3"
          style={{ borderBottom: "1px solid #eeeeee" }}>
          <div class="flex flex-items-center"><span>{props.label}</span></div>
          <div>
            <kui-upload ref={uploadRef} show-file-list={false} http-request={uploadRequest}>
              {{
                trigger: () => (
                  <kui-button size="small" ref={uploadBtnRef} stop-click={false} disabled={attrs.disabled}>
                    上传
                  </kui-button>
                ),
                default: () => (
                  <kui-button size="small" class={s["custom-btn"]} onClick={queryContract} disabled={attrs.disabled}>
                    自动抓取合同
                  </kui-button>
                ),
              }}
            </kui-upload>
          </div>
        </div> */}

        {/* {<kui-table class={s["file-list-table"]} items={items} data={tableData.value}></kui-table>} */}

        {tableData.value.map((data, index) => {
          return (
            <div class="flex pb-2" style="background-color: #f7f8fa">
              <van-cell-group class="flex-1" style={{ marginTop: "8px !important" }} inset>
                {items.map((item) => {
                  return (
                    <div>
                      {item.prop && (
                        <van-cell
                          title={item.label}
                          value={
                            item.formatter
                              ? item.formatter(data, item.prop, data[item.prop], index)
                              : data[item.prop]
                          }
                        ></van-cell>
                      )}
                      {!item.prop && item.type == "button" && !attrs.disabled && (
                        <van-cell
                          title="操作"
                          v-slots={{
                            value() {
                              return (
                                <div>
                                  <kui-button
                                    type="danger"
                                    size="small"
                                    text
                                    onClick={() => {
                                      handleRemoveFile(data);
                                    }}
                                  >
                                    删除
                                  </kui-button>
                                  <kui-button
                                    size="small"
                                    text
                                    onClick={() => {
                                      handleReplaceFile(data);
                                    }}
                                  >
                                    替换
                                  </kui-button>
                                </div>
                              );
                            },
                          }}
                        ></van-cell>
                      )}
                    </div>
                  );
                })}
              </van-cell-group>
            </div>
          );
        })}
      </div>
    );
  },
});
