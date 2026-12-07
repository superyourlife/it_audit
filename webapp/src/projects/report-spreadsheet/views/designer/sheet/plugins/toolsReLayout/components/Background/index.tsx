import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, reactive } from "vue";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import {
  SetBackgroundOperation,
  UNIVER_SHEET_BACKGROUND_DIALOG_ID,
} from "../../commands/background";
import { uploadFile } from "/@/projects/report-spreadsheet/views/designer/apis";
import ImageList from "/@/projects/report-spreadsheet/views/designer/components/image-list";

export default defineComponent({
  name: "Background",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive({
      model: {
        image: "",
        renderType: "default",
        opacity: 0.3,
      },
    });
    const items = computed(() => {
      return [
        {
          label: t("menu.background.image"),
          prop: "image",
          width: "100%",
        },
        {
          label: t("menu.background.renderType"),
          prop: "renderType",
          mold: "select",
          width: "100%",
          options: [
            {
              label: t("menu.background.default"),
              value: "default",
            },
            {
              label: t("menu.background.repeat"),
              value: "repeat",
            },
            {
              label: t("menu.background.contain"),
              value: "contain",
            },
            {
              label: t("menu.background.cover"),
              value: "cover",
            },
          ],
        },
        {
          label: t("menu.background.opacity"),
          prop: "opacity",
          mold: "slider",
          min: 0,
          max: 1,
          step: 0.01,
          tips: t("menu.background.tips"),
        },
      ];
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.worksheet.getCustomMetadata();
      if (custom?.background) {
        state.model = { ...custom.background };
      }
    });
    const handleOk = () => {
      const { accessor } = props;

      const commandService = accessor.get(ICommandService);
      commandService.syncExecuteCommand(SetBackgroundOperation.id, state.model);

      handleCancel();
    };

    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_BACKGROUND_DIALOG_ID);
    };

    const handleUpload = async ({ raw: file }) => {
      const formData = new FormData();
      formData.append("file", file);
      const { data } = await uploadFile(formData);

      console.log(data);

      state.model.image = data;
    };

    const handleChange = (url) => {
      state.model.image = url;
    };

    const removeBackground = () => {
      const { accessor } = props;
      const commandService = accessor.get(ICommandService);
      commandService.syncExecuteCommand(SetBackgroundOperation.id, null);

      handleCancel();
    };

    return () => {
      return (
        <div class="background">
          <kui-form
            model={state.model}
            items={items.value}
            itemWidth="100%"
            labelWidth={140}
            size="small"
            v-slots={{
              image() {
                return (
                  <kui-upload
                    class="upload-demo"
                    accept=".jpg,.png"
                    auto-upload={false}
                    multiple={false}
                    file-size-unit="MB"
                    max-file-size="20"
                    limit="1"
                    size="small"
                    onChange={handleUpload}
                  >
                    {{
                      default() {
                        return (
                          <div>
                            <kui-button type="primary" size="small" stop-click={false}>
                              {t("menu.background.upload")}
                            </kui-button>
                            {/* <div style="word-break: break-all;">{state.model.image}</div> */}
                          </div>
                        );
                      },
                    }}
                  </kui-upload>
                );
              },
            }}
          ></kui-form>
          <div class="oss-list">
            <ImageList onSelectChange={handleChange} selectImgUri={state.model.image} />
          </div>
          <DialogFooter
            okCallback={handleOk}
            cancelCallback={handleCancel}
            v-slots={{
              left() {
                return (
                  <kui-button type="text" size="small" onClick={removeBackground}>
                    {t("menu.background.removeBackground")}
                  </kui-button>
                );
              },
            }}
          />
        </div>
      );
    };
  },
});
