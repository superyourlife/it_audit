import { defineComponent, watch, ref } from "vue";
import {
  CommonDataEntryProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, isFunction } from "lodash-es";
import styles from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { isFileSizeCompliant } from "../../../utils";
import { ElMessage } from "element-plus";

import s from "./index.module.scss";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField, Cell as VanCell, CellGroup as VanCellGroup } from "vant";
import { useFileProvider } from "./useFileProvider";

export default defineComponent({
  name: "KuiWfmUpload",
  components: { VanField, VanCell, VanCellGroup },
  props: {
    ...CommonDataEntryProps,
    model: {
      type: Object,
      default: function () {
        return {};
      },
    },
    uploadUrl: {
      type: String,
    },
    limit: Number,
    multiple: {
      type: Boolean,
      default: false,
    },
    drag: {
      type: Boolean,
      default: false,
    },
    accept: String,
    maxSize: Number,
    minSize: Number,
    disabled: Boolean,
    /**
     * 上传成功的回调，入参上上传文件的返回值，出参是一个对象，包含code和url（如果有）
     */
    successCallback: Function,
    /**
     * 自定义下载方法，入参是文件信息对象，包含code和url，出参是无
     */
    // customDownload: Function,
  },
  setup(props, { attrs }) {
    const editor = getEditor();
    const { api } = editor.get("business");

    const { download, upload, chooseFile, isThirdProvider } = useFileProvider(api);

    const fileList = computed({
      get() {
        if (props.prop && props.model) {
          return props.model![props.prop] ?? "";
        }
      },
      set(val) {
        if (props.prop && props.model) {
          props.model[props.prop] = val;
        }
      },
    });

    const isUploading = ref(false);

    const thirdUpload = async () => {
      try {
        isUploading.value = true;
        const res = await chooseFile(props.accept || "");
        const { data } = await fileUpload(res.file, res);
        if (data) {
          fileList.value = [...(fileList.value ?? []), { name: res.name, code: data }];
          ElMessage.success("上传成功");
        } else {
          ElMessage.warning("上传失败");
        }
      } catch (error) {
        ElMessage.warning("上传失败");
      }
      isUploading.value = false;
    };

    const fileUpload = async (file, extra?) => {
      return await upload(props.uploadUrl, { file }, extra);
    };

    const handleAddFile = async (file, _fileList) => {
      // 文件的大小限制
      const { minSize, maxSize } = props;
      if (!isFileSizeCompliant(file.size, { minSize, maxSize })) {
        return;
      }
      isUploading.value = true;
      try {
        let res = await fileUpload(file);
        if (isFunction(props.successCallback)) {
          res = props.successCallback(res) ?? {};
          if (res === false) {
            ElMessage.warning("上传失败");
            return;
          }
        } else {
          res = {
            code: res.data,
          };
        }
        const data = Object.assign(res, { uid: file.uid, name: file.name });
        fileList.value = [...(fileList.value ?? []), data];
        ElMessage.success("上传成功");
      } catch (error) {
        ElMessage.warning("上传失败");
      }
      isUploading.value = false;
    };

    function handleRemoveFile(_file, index) {
      fileList.value.splice(index, 1);
    }

    async function handleDownloadFile(file) {
      if (!isThirdProvider && isFunction(props.customDownload)) {
        props.customDownload(file);
        return;
      }
      download(file);
    }

    function handleExceed() {
      ElMessage.warning("超出文件上传个数限制");
    }

    const model = ref();

    watch(props.model, (n) => {
      model.value = n[props.prop]?.length === 0 ? "" : n;
    });

    return () => (
      <>
        <van-field
          class={s["form-m-input"]}
          {...transToFieldProps(props)}
          // {...transToFieldProps(attrs)}
          rules={transRules(props, attrs)}
          v-model={model.value}
          clearable={false}
          v-slots={{
            input: () => {
              return (
                <>
                  {!isThirdProvider ? (
                    <kui-upload
                      {...omit(props, Object.keys(OnlyFormItemPropKeys))}
                      auto-upload={false}
                      fileList={fileList.value}
                      onChange={handleAddFile}
                      show-file-list={false}
                      on-exceed={handleExceed}
                    >
                      {{
                        default: () => (
                          <>
                            {!props.disabled && (
                              <kui-button
                                type=""
                                icon="kui-icon-upload"
                                size="small"
                                loading={isUploading.value}
                                disabled={props.disabled}
                                stop-click={false}
                              >
                                {"点击上传"}
                              </kui-button>
                            )}
                            {props.drag && props.tips ? (
                              <div class={styles.tip}>{props.tips}</div>
                            ) : null}
                          </>
                        ),
                        tip:
                          props.tips && !props.drag
                            ? () => <div class={styles.tip}>{props.tips}</div>
                            : null,
                      }}
                    </kui-upload>
                  ) : (
                    <kui-button
                      v-else
                      type=""
                      icon="kui-icon-upload"
                      size="small"
                      loading={isUploading.value}
                      disabled={props.disabled}
                      onClick={thirdUpload}
                    >
                      {"点击上传"}
                    </kui-button>
                  )}
                </>
              );
            },
          }}
        ></van-field>
        {fileList.value.length > 0 && (
          <div class="pt-2 pb-2" style="background-color: #f7f8fa">
            <van-cell-group inset>
              {fileList.value?.map((file, index) => {
                return !attrs.formatter ? (
                  <van-cell
                    title={file.name}
                    v-slots={{
                      value() {
                        return (
                          <div>
                            <kui-button
                              size="small"
                              text
                              onClick={() => {
                                handleDownloadFile(file);
                              }}
                            >
                              下载
                            </kui-button>
                            {!props.disabled && (
                              <kui-button
                                type="danger"
                                size="small"
                                text
                                onClick={() => {
                                  handleRemoveFile(file, index);
                                }}
                              >
                                删除
                              </kui-button>
                            )}
                          </div>
                        );
                      },
                    }}
                  ></van-cell>
                ) : (
                  <van-cell
                    v-slots={{
                      title() {
                        return attrs.formatter(props.model);
                      },
                    }}
                  ></van-cell>
                );
              })}
            </van-cell-group>
          </div>
        )}
      </>
    );
  },
});
