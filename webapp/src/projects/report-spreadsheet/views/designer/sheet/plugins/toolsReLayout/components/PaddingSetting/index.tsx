import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { ICommandService, IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import {
  PagePaddingOperation,
  UNIVER_SHEET_PAGE_PADDING_DIALOG_ID,
} from "../../commands/pagepadding";

export default defineComponent({
  name: "PaddingSetting",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive({
      model: {
        paddingTop: 0,
        paddingLeft: 0,
        paddingRight: 0,
        paddingBottom: 0,
        presetPadding: "",
      },
    });
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return false;
      const custom = target.worksheet.getCustomMetadata();
      if (custom?.page?.presetPadding == "custom") {
        state.model.presetPadding = custom.page?.presetPadding;
        state.model.paddingTop = custom.page?.paddingTop;
        state.model.paddingLeft = custom.page?.paddingLeft;
        state.model.paddingRight = custom.page?.paddingRight;
        state.model.paddingBottom = custom.page?.paddingBottom;
      }
    });
    const items = [
      {
        label: t("menu.page.padding.top") + "(cm)",
        prop: "paddingTop",
        mold: "number",
        size: "small",
        min: 0,
        step: 0.01,
      },
      {
        label: t("menu.page.padding.left") + "(cm)",
        prop: "paddingLeft",
        mold: "number",
        size: "small",
        min: 0,
        step: 0.01,
      },
      {
        label: t("menu.page.padding.right") + "(cm)",
        prop: "paddingRight",
        mold: "number",
        size: "small",
        min: 0,
        step: 0.01,
      },
      {
        label: t("menu.page.padding.bottom") + "(cm)",
        prop: "paddingBottom",
        mold: "number",
        size: "small",
        min: 0,
        step: 0.01,
      },
    ];
    const handleOk = () => {
      const { accessor } = props;
      const commandService = accessor.get(ICommandService);
      commandService.executeCommand(PagePaddingOperation.id, {
        ...state.model,
        presetPadding: "custom",
      });

      handleCancel();
    };

    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_PAGE_PADDING_DIALOG_ID);
    };

    return () => {
      return (
        <div class="padding-setting">
          <kui-form
            model={state.model}
            items={items}
            itemWidth="95%"
            labelWidth={150}
            size="small"
          ></kui-form>
          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
