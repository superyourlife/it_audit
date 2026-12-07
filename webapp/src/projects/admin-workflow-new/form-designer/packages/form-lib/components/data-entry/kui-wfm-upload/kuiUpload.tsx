import { defineComponent, watch, ref } from "vue";
import {
  CommonDataEntryProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, isFunction, isString } from "lodash-es";
import styles from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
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


    const model = ref();

    watch(props.model, (n) => {
      model.value = n[props.prop]?.length === 0 ? "" : n;
    });

    const onSuccess = (res: any, uploadFile: any, uploadFiles: any) => {
      fileList.value = [
        ...(fileList.value ?? []),
        isString(res)
          ? { name: uploadFile.name, uid: uploadFile.uid, code: res }
          : { name: uploadFile.name, uid: uploadFile.uid, ...res },
      ];
      const cb =
        props.successCallback ||
        props["onSuccess"] ||
        props["on-success"] ||
        attrs["onSuccess"] ||
        attrs["on-success"];
      if (cb) {
        cb(res, uploadFile, uploadFiles);
      }
    };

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
                      {...attrs}
                      auto-upload={true}
                      fileList={fileList.value}
                      show-file-list={false}
                      onSuccess={onSuccess}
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
