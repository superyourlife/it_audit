import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, ref, reactive } from "vue";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { SetWatermarkOperation, UNIVER_SHEET_WATERMARK_DIALOG_ID } from "../../commands/watermark";

export default defineComponent({
  name: "Watermark",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive({
      model: {
        enabled: false,
        content: "",
        spacingX: 200,
        spacingY: 100,
        fontSize: 20,
        rotate: -30,
        color: "rgb(230, 28, 132)",
        opacity: 0.3,
      },
    });
    const formRef = ref();
    const items = computed(() => {
      return [
        {
          label: t("menu.watermark.enabled"),
          prop: "enabled",
          mold: "switch",
          size: "small",
        },
        {
          label: t("menu.watermark.text"),
          prop: "content",
          mold: "input",
          itemVisible: state.model.enabled,
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("menu.watermark.spacingX"),
          prop: "spacingX",
          mold: "number",
          itemVisible: state.model.enabled,
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("menu.watermark.spacingY"),
          prop: "spacingY",
          mold: "number",
          itemVisible: state.model.enabled,
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("menu.watermark.rotate"),
          prop: "rotate",
          mold: "number",
          itemVisible: state.model.enabled,
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("menu.watermark.fontsize"),
          prop: "fontSize",
          mold: "number",
          itemVisible: state.model.enabled,
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("menu.watermark.color"),
          prop: "color",
          mold: "color-picker",
          itemVisible: state.model.enabled,
          size: "small",
          required: true,
          moldProps: {
            colorModes: ["colorModes"],
            format: "RGB",
          },
        },
        {
          label: t("menu.watermark.opacity"),
          prop: "opacity",
          mold: "slider",
          itemVisible: state.model.enabled,
          required: true,
          min: 0,
          max: 1,
          size: "small",
          step: 0.01,
        },
      ];
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.watermark) {
        state.model = custom.watermark;
      }
    });
    const handleOk = () => {
      formRef.value.validate((res) => {
        if (res) {
          const { accessor } = props;
          const commandService = accessor.get(ICommandService);
          commandService.syncExecuteCommand(SetWatermarkOperation.id, state.model);
          handleCancel();
        }
      });
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_WATERMARK_DIALOG_ID);
    };
    return () => {
      return (
        <div class="watermark">
          <kui-form
            ref={formRef}
            model={state.model}
            items={items.value}
            itemWidth="100%"
            labelWidth={160}
            size="small"
          ></kui-form>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
