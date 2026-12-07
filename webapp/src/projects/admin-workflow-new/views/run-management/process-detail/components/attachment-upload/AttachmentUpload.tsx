import { defineComponent, type PropType } from "vue";
import { getCurrentInstance } from "vue";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import type { FormInfo } from "../../../../types/Process";
import { Upload } from "@szkingdom.koca/icons-vue";
import s from "./Attachment.module.scss";
type Attachment = {
  id: string;
  fileName: string;
  fileSize: number;
};

export default defineComponent({
  name: "AttachmentUpload",
  props: {
    formInfo: {
      type: Object as PropType<FormInfo>,
      required: true,
    },
  },
  setup(props) {
    const { $http, $message } = getCurrentInstance()?.proxy!;

    const taskId = computed(() => props.formInfo?.id);

    const processInstanceId = computed(() => props.formInfo?.processInstanceId);

    const fileUploadDialogVisible = ref(false);
    const fileUploadDialogLoading = ref(false);
    const attachmentList = ref<Attachment[]>([]);

    async function getAttachmentList() {
      const { data } = await $http.post(ApiList.getAttachmentIdsList, {
        taskId: taskId.value,
      });
      attachmentList.value = data ?? [];
    }

    async function addAttachment(file) {
      if (file.size > 20 * 1024 * 1024) {
        $message.warning("文件大小不能超过20MB");
        return;
      }
      fileUploadDialogLoading.value = true;
      try {
        const res = await fileUpload(file);
        if (!res) {
          $message.warning("上传失败");
        } else {
          await getAttachmentList();
          $message.success("上传成功");
        }
      } catch (error) {}
      fileUploadDialogLoading.value = false;
    }

    async function fileUpload(file) {
      const formData = new FormData();
      formData.append("attachmentFiles", file.raw);
      formData.append("processInstanceId", processInstanceId.value!);
      formData.append("taskId", taskId.value!);
      const { data } = await $http.post(ApiList.uploadAttachment, formData, { timeout: 60 * 1000 });
      return !!data.successAttachmentIds.length;
    }

    async function delAttachment(attachment) {
      fileUploadDialogLoading.value = true;
      try {
        await $http.post(ApiList.deleteAttachment, {
          attachmentIds: [attachment.id],
          taskId: taskId.value,
        });
        await getAttachmentList();
        $message.success("删除成功");
      } catch (error) {}
      fileUploadDialogLoading.value = false;
    }

    async function previewAttachment(attachment) {
      await $http.post(
        ApiList.getAttachment,
        { attachmentId: attachment.id },
        { downloadFile: true },
      );
    }

    onMounted(async () => {
      await getAttachmentList();
    });

    const renderFileUploadDialog = () => (
      <kui-dialog
        v-model={fileUploadDialogVisible.value}
        loading={fileUploadDialogLoading.value}
        show-cancel-btn={false}
        show-close={false}
        title="上传附件"
        class="file-upload-dialog"
        teleport
      >
        <div>
          <kui-upload
            drag
            multiple
            file-list={attachmentList.value}
            show-file-list={false}
            auto-upload={false}
            on-change={addAttachment}
            accept=".jpg,.png,.doc,.docx,.pdf,.xlsx,.xls,.csv"
          >
            {{
              default: () => (
                <>
                  <kui-icon class="kui-icon--upload">
                    <Upload />
                  </kui-icon>
                  <div class="el-upload__text">
                    拖入文件 或者 <em>点击上传</em>
                  </div>
                </>
              ),
              tip: () => <div class="el-upload__tip">只能上传wrod,excel,pdf,jpg,png格式的文件</div>,
            }}
          </kui-upload>
          <ul class="attachment-list">
            {attachmentList.value.toReversed().map((attachment) => (
              <li class="attachment-item" key={attachment.id}>
                <div>{attachment.fileName}</div>
                <div class="btn-list">
                  <kui-button type="text" onClick={() => previewAttachment(attachment)}>
                    下载
                  </kui-button>
                  <kui-divider direction="vertical" margin="0"/>
                  <kui-button type="text" onClick={() => delAttachment(attachment)}>
                    删除
                  </kui-button>
                </div>
              </li>
            ))}
          </ul>
        </div>
      </kui-dialog>
    );
    return () => (
      <>
        <kui-tooltip
          effect="light"
          tabindex="1"
          placement="bottom"
          show-arrow={false}
          popperClass="file-upload-popper"
          hide-after={300}
        >
          {{
            default: () => (
              <kui-button
                is-text
                type="plain"
                icon="kui-icon-upload"
                show-file-list={false}
                onClick={() => (fileUploadDialogVisible.value = true)}
              >
                <span>
                  上传附件
                  <span
                    class={s["attachment-file-length"]}
                  >{`（${attachmentList.value.length}）`}</span>
                </span>
              </kui-button>
            ),
            content: () => (
              <div class="attachment-list-wrap">
                {attachmentList.value.length ? (
                  <ul>
                    {attachmentList.value?.map((attachment) => (
                      <li class="attachment-item">
                        <kui-icon class="kui-icon-file" />
                        {/* <span class="kui-icon-file"></span> */}
                        <span class="attachment-name">{attachment.fileName}</span>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <div class="no-attachment">无附件</div>
                )}
              </div>
            ),
          }}
        </kui-tooltip>
        {renderFileUploadDialog()}
      </>
    );
  },
});
