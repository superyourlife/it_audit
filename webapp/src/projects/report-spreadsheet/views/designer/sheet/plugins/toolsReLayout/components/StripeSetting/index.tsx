import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import { IDialogService } from "@univerjs/ui";
import { StripeOperation, UNIVER_SHEET_STRIPE_DIALOG_ID } from "../../commands/stripe";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import {
  getSheetCommandTarget,
} from "@univerjs/sheets";
import { uid } from "/@/projects/report-spreadsheet/views/designer/utils/uid";

export default defineComponent({
  name: "StripeSetting",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive({
      model: {
        type: "row",
        firstRowColor: "",
        secondRowColor: "",
        startRow: 0,
        firstColumnColor: "",
        secondColumnColor: "",
        startColumn: 0,
      },
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return false;
      const custom = target.worksheet.getCustomMetadata();
      if (custom?.stripe) {
        state.model.startRow = (custom.stripe.startRow || 0) + 1;
        state.model.startColumn = (custom.stripe.startColumn || 0) + 1;
        state.model.type = custom.stripe.type || "row";
        if (state.model.type == "row") {
          state.model.firstRowColor = custom.stripe.firstColor;
          state.model.secondRowColor = custom.stripe.scondColor;
        } else {
          state.model.firstColumnColor = custom.stripe.firstColor;
          state.model.secondColumnColor = custom.stripe.scondColor;
        }
      }
    });
    const items = computed(() =>
      [
        {
          label: t("menu.stripe.type"),
          prop: "type",
          mold: "radio-group",
          size: "small",
          options: [
            {
              label: t("menu.stripe.row"),
              value: "row",
            },
            {
              label: t("menu.stripe.col"),
              value: "col",
            },
          ],
        },
        state.model.type == "row" && {
          label: t("menu.stripe.firstRowColor"),
          prop: "firstRowColor",
          mold: "color-picker",
          size: "small",
          clearable: true,
          colorModes: ["monochrome"],
          enableAlpha: false,
          width: "100%",
          format: "RGB",
        },
        state.model.type == "row" && {
          label: t("menu.stripe.secondRowColor"),
          prop: "secondRowColor",
          mold: "color-picker",
          size: "small",
          clearable: true,
          colorModes: ["monochrome"],
          enableAlpha: false,
          width: "100%",
        },
        state.model.type == "row" && {
          label: t("menu.stripe.startRow"),
          prop: "startRow",
          mold: "number",
          controls: false,
          width: "100%",
          min: 1,
        },
        state.model.type == "col" && {
          label: t("menu.stripe.firstColumnColor"),
          prop: "firstColumnColor",
          mold: "color-picker",
          size: "small",
          clearable: true,
          colorModes: ["monochrome"],
          enableAlpha: false,
          width: "100%",
        },
        state.model.type == "col" && {
          label: t("menu.stripe.secondColumnColor"),
          prop: "secondColumnColor",
          mold: "color-picker",
          size: "small",
          clearable: true,
          colorModes: ["monochrome"],
          enableAlpha: false,
          width: "100%",
        },
        state.model.type == "col" && {
          label: t("menu.stripe.startColumn"),
          prop: "startColumn",
          mold: "number",
          controls: false,
          width: "100%",
          min: 1,
        },
      ].filter(Boolean),
    );
    const handleOk = () => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const commandService = accessor.get(ICommandService);
      const themeName = uid(10);
      const { model } = state;
      commandService.syncExecuteCommand(StripeOperation.id, {
        value: themeName,
        type: model.type,
        startRow: model.type == "row" ? model.startRow - 1 : 0,
        startColumn: model.type == "col" ? model.startColumn - 1 : 0,
        secondColor: model.type == "row" ? model.secondRowColor : model.secondColumnColor,
        firstColor: model.type == "row" ? model.firstRowColor : model.firstColumnColor,
      });
      handleCancel();
    };

    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_STRIPE_DIALOG_ID);
    };

    return () => {
      return (
        <div class="background">
          <kui-form
            model={state.model}
            items={items.value}
            itemWidth="95%"
            labelWidth={160}
            size="small"
          ></kui-form>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
