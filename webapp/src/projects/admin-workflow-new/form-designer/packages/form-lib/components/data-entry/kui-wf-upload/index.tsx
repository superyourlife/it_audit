import { defineComponent } from "vue";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../../config/index";
import { omit, pick, isFunction } from "lodash-es";
import KuiWfFormItem from "../../common/kui-wf-form-item";
import styles from "./index.module.scss";
import { kuiFormKey, type KuiFormContext, getByPath, setByPath } from "@szkingdom.koca/ui";
import { getEditor } from "@szkingdom.koca/lowcode-engine";
import { isFileSizeCompliant, downloadByUrl } from "../../../utils";
import { ElMessage } from "element-plus";

export default defineComponent({
  name: "KuiWfUpload",
  components: { KuiWfFormItem },
  props: {
    ...CommonDataEntryProps,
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
    const form = inject(kuiFormKey, {} as KuiFormContext);

    const fileList = computed({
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

    const isUploading = ref(false);

    const handleAddFile = async (file, _fileList) => {
      // 文件的大小限制
      const { minSize, maxSize } = props;
      if (!isFileSizeCompliant(file.size, { minSize, maxSize })) {
        return;
      }
      isUploading.value = true;
      const params = new FormData();
      params.append("file", file.raw);
      try {
        let res = await handleUpload(file.raw);
        if (isFunction(props.successCallback)) {
          res = props.successCallback(res) ?? {};
          if (res === false) {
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

    const handleUpload = async (file) => {
      const formData = new FormData();
      formData.append("file", file);
      return await api.handleUploadFile(formData, props.uploadUrl);
    };

    function handleRemoveFile(_file, index) {
      fileList.value.splice(index, 1);
    }

    async function handleDownloadFile(file) {
      if (isFunction(props.customDownload)) {
        props.customDownload(file);
        return;
      }
      if (file.url) {
        // 通过 a 链接下载文件
        downloadByUrl({ url: file.url });
      } else if (file.code) {
        // 通过code下载
        await api.downloadFile(file.code);
      }
    }

    function handleExceed() {
      ElMessage.warning("超出文件上传个数限制");
    }

    return () => (
      <>
        <kui-wf-form-item
          class={[attrs.class, styles["kui-wf-upload"]]}
          {...omit(attrs, ["class"])}
          {...pick(props, Object.keys(KuiWfFormItemProps))}
        >
          {!props.disabled ? (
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
                    <kui-button
                      type=""
                      icon="kui-icon-upload"
                      loading={isUploading.value}
                      stop-click={false}
                    >
                      {props.drag ? "点击或拖拽上传" : "点击上传"}
                    </kui-button>
                    {props.drag && props.tips ? <div class={styles.tip}>{props.tips}</div> : null}
                  </>
                ),
                tip:
                  props.tips && !props.drag
                    ? () => <div class={styles.tip}>{props.tips}</div>
                    : null,
              }}
            </kui-upload>
          ) : null}
          <ul class={styles["file-list"]}>
            {fileList.value?.map((file, index) => (
              <li class={styles["file-item"]}>
                <span class="kui-icon-document-default"></span>
                <span class={styles["file-item-name"]}>{file.name}</span>
                <div class="file-action">
                  <kui-button type="text" onClick={() => handleDownloadFile(file)}>
                    下载
                  </kui-button>
                  {!props.disabled ? (
                    <kui-button type="text" onClick={() => handleRemoveFile(file, index)}>
                      删除
                    </kui-button>
                  ) : null}
                </div>
              </li>
            ))}
          </ul>
        </kui-wf-form-item>
      </>
    );
  },
});
