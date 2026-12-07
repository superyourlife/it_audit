import { defineComponent, ref } from "vue";
import { insertCellImage } from "../../../../../utils/insert-cell";
import { insertFloatImage } from "./insert-float";
import { IDialogService } from "@univerjs/ui";
import { INSERT_IMAGE_DIALOG_ID } from "../../commands/insertImage";
import "./index.scss";
import { uploadFile } from "/@/projects/report-spreadsheet/views/designer/apis";
import ImageList from "/@/projects/report-spreadsheet/views/designer/components/image-list";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { ElMessage } from "element-plus";
import { useI18n } from "@szkingdom.koca/template/hooks";

const ImageSelector = defineComponent({
  name: "ImageSelector",
  props: ["accessor"],
  emits: ["close"],
  setup(props, { emit }) {
    const imageType = ref<"float" | "cell">("cell");
    const imageUrl = ref<string>("");
    const { t } = useI18n();

    const handleUpload = async ({ raw: file }) => {
      const formData = new FormData();
      formData.append("file", file);
      const { data } = await uploadFile(formData);

      imageUrl.value = data;
    };

    const handleOk = () => {
      if (imageUrl.value) {
        if (imageType.value === "float") {
          insertFloatImage(imageUrl.value, props.accessor);
        } else {
          insertCellImage(imageUrl.value, props.accessor);
        }
        handleCancel();
      } else {
        ElMessage.warning(t("attr.picture.noPicture"));
      }
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(INSERT_IMAGE_DIALOG_ID);
      emit("close");
    };

    const handleChange = (url) => {
      imageUrl.value = url;
    };

    return () => (
      <div class="image-selector">
        {/* <kui-radio-group v-model={imageType.value}>
          <kui-radio label="float">{t("attr.picture.float")}</kui-radio>
          <kui-radio label="cell">{t("attr.picture.cell")}</kui-radio>
        </kui-radio-group> */}
        <div class="local-upload">
          <kui-upload
            ref="uploadRef"
            class="upload-demo"
            accept=".jpg,.png"
            auto-upload={false}
            multiple={false}
            show-file-list={true}
            file-size-unit="MB"
            max-file-size="20"
            limit="1"
            onChange={handleUpload}
          >
            {{
              default() {
                return (
                  <kui-button type="primary" size="small" stop-click={false}>
                    {t("attr.picture.upload")}
                  </kui-button>
                );
              },
            }}
          </kui-upload>
        </div>
        <div class="oss-list">
          <ImageList onSelectChange={handleChange} />
        </div>
        <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
      </div>
    );
  },
});

export default ImageSelector;
