import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, isFunction } from "lodash-es";
import { Plus, Delete } from "@szkingdom.koca/icons-vue";
import styles from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { ElMessage } from "element-plus";
import { isFileSizeCompliant } from "../../../utils";

import s from "./index.module.scss";
import { transToFieldProps, transRules } from "../kui-wfm-input/utils";
import { Field as VanField } from "vant";
import { useFileProvider } from "../kui-wfm-upload/useFileProvider";

export default defineComponent({
  name: "KuiWfmAvatar",
  components: { VanField },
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
    customDownload: Function,
    clearable: {
      type: Boolean,
      default: true,
    },
  },
  setup(props, { attrs }) {
    const editor = getEditor();
    const { api } = editor.get("business");
    const { download, upload, chooseFile, isThirdProvider } = useFileProvider(api);

    const avatarUrl = ref();

    const modelValue = computed({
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

    watch(
      () => modelValue.value,
      async () => {
        if (avatarUrl.value || !modelValue.value) return;
        avatarUrl.value = await getAvatar(modelValue.value);
      },
      {
        immediate: true,
      },
    );

    function blobToBase64(blob) {
      return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = function (event) {
          resolve(event.target.result);
        };
        reader.onerror = function (error) {
          reject(error);
        };
        // 读取 blob 为 DataURL
        reader.readAsDataURL(blob);
      });
    }

    const lastAvatarUrl = ref("");
    const handleAddFile = async (file) => {
      const { minSize, maxSize } = props;
      if (!isFileSizeCompliant(file.size, { minSize, maxSize })) {
        return;
      }
      blobToBase64(file.raw).then((res) => {
        avatarUrl.value = res;
      });
      try {
        let res = await fileUpload(file);
        if (isFunction(props.successCallback)) {
          res = props.successCallback(res);
          if (res === false) return;
        } else {
          res = res.data;
        }
        modelValue.value = res;
      } catch (e) {
        avatarUrl.value = lastAvatarUrl.value;
        ElMessage.warning("上传失败");
      }
    };

    const handleRemove = () => {};

    const thirdUpload = async () => {
      try {
        const res = await chooseFile(props.accept || "");
        const { data } = await fileUpload(res.file, res);
        if (data) {
          modelValue.value = data;
        } else {
          ElMessage.warning("上传失败");
        }
      } catch (error) {
        ElMessage.warning("上传失败");
      }
    };

    const fileUpload = async (file, extra?) => {
      return await upload(props.uploadUrl, { file }, extra);
    };

    async function getAvatar(str) {
      if (str.startsWith("http")) {
        return str;
      }
      const res = await api.getFileData(str);
      return await blobToBase64(res.response.data);
    }

    return () => (
      <van-field
        class={s["form-m-input"]}
        {...transToFieldProps(props)}
        {...transToFieldProps(attrs)}
        rules={transRules(props, attrs)}
        v-model={modelValue.value}
        label-width={Math.min(120, props.labelWidth || 0)}
        clearable={false}
        v-slots={{
          input: () => {
            return (
              <>
                {!isThirdProvider ? (
                  <kui-upload
                    {...omit(attrs, ["class"])}
                    {...omit(props, Object.keys(OnlyFormItemPropKeys))}
                    auto-upload={false}
                    show-file-list={false}
                    onChange={handleAddFile}
                    onRemove={handleRemove}
                    disabled={props.disabled}
                  >
                    {avatarUrl.value ? (
                      <div class={styles["avatar-wrapper"]}>
                        <img
                          class="el-upload-list__item-thumbnail"
                          width="100%"
                          height="auto"
                          src={avatarUrl.value}
                        />
                        <span class="el-upload-list__item-actions">
                          <span class="el-upload-list__item-delete">
                            <el-icon>
                              <Delete />
                            </el-icon>
                          </span>
                        </span>
                      </div>
                    ) : (
                      <el-icon class={styles["avatar-uploader-icon"]}>
                        <Plus />
                      </el-icon>
                    )}
                  </kui-upload>
                ) : (
                  <div onClick={thirdUpload}>
                    {avatarUrl.value ? (
                      <div class={styles["avatar-wrapper"]}>
                        <img
                          class="el-upload-list__item-thumbnail"
                          width="100%"
                          height="auto"
                          src={avatarUrl.value}
                        />
                        <span class="el-upload-list__item-actions">
                          <span class="el-upload-list__item-delete">
                            <el-icon>
                              <Delete />
                            </el-icon>
                          </span>
                        </span>
                      </div>
                    ) : (
                      <el-icon class={styles["avatar-uploader-icon"]}>
                        <Plus />
                      </el-icon>
                    )}
                  </div>
                )}
              </>
            );
          },
        }}
      ></van-field>
    );
  },
});
