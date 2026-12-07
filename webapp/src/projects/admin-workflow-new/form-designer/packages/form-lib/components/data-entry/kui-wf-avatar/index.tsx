import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick, isFunction } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import { Plus, Delete } from "@szkingdom.koca/icons-vue";
import styles from "./index.module.scss";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { ElMessage } from "element-plus";
import { kuiFormKey, type KuiFormContext, getByPath, setByPath } from "@szkingdom.koca/ui";
import { isFileSizeCompliant } from "../../../utils";
export default defineComponent({
  name: "KuiWfAvatar",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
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
  },
  setup(props, attrs) {
    const editor = getEditor();
    const { api } = editor.get("business");
    const form = inject(kuiFormKey, {} as KuiFormContext);

    const avatarUrl = ref();

    const modelValue = computed({
      get() {
        if (props.prop && form.model) {
          const p = props.prop as string;
          if (p.includes(".")) {
            const v = getByPath(form.model, p);
            return v === undefined ? props.modelValue : v;
          }
          return form.model![p] ?? "";
        }
      },
      set(val) {
        if (props.prop && form.model) {
          const p = props.prop as string;
          if (p.includes(".")) {
            setByPath(form.model, p, val);
          } else {
            form.model[p] = val;
          }
          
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
        let res = await handleUpload(file.raw);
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

    const handleUpload = async (file) => {
      const formData = new FormData();
      formData.append("file", file);
      return await api.handleUploadFile(formData, props.uploadUrl);
    };

    async function getAvatar(str) {
      if (str.startsWith("http")) {
        return str;
      }
      const res = await api.getFileData(str);
      return await blobToBase64(res.response.data);
    }

    return () => (
      <kui-wf-form-item
        {...pick(props, Object.keys(KuiWfFormItemProps))}
        {...pick(attrs, ["class"])}
        class={[attrs.class, styles["avatar-uploader"]]}
      >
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
                <span class="el-upload-list__item-delete" onClick="handleRemove(file)">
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
        {props.tips ? <div class={styles.tips}>{props.tips}</div> : null}
      </kui-wf-form-item>
    );
  },
});
