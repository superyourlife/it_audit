import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, computed } from "vue";
import { getOpenDialogServiceIns } from "./service";

const OpenDialog = defineComponent({
  name: "OpenDialog",
  props: {
    config: { type: Object, default: () => ({}) },
  },
  setup(props) {
    const { t } = useI18n();
    const ins = getOpenDialogServiceIns();
    const items = computed(() => [
      {
        label: t("menu.toolbar.openDialog.openType.label"),
        prop: "openType",
        mold: "select",
        options: [
          {
            label: t("menu.toolbar.openDialog.openType.dialog"),
            value: "dialog",
          },
          {
            label: t("menu.toolbar.openDialog.openType.fullDialog"),
            value: "fullDialog",
          },
          {
            label: t("menu.toolbar.openDialog.openType.drawer"),
            value: "drawer",
          },
        ],
        width: "100%",
      },
      {
        label: t("menu.toolbar.openDialog.component"),
        prop: "component",
        mold: "select",
        options: ins.getComponentList(),
        width: "100%",
      },
      {
        label: t("menu.toolbar.openDialog.width"),
        prop: "width",
        width: "100%",
        itemVisible: props.config.openType == "dialog" || props.config.openType == "drawer",
      },
      {
        label: t("menu.toolbar.openDialog.direction"),
        prop: "direction",
        mold: "select",
        options: [
          {
            label: t("menu.toolbar.openDialog.ltr"),
            value: "ltr",
          },
          {
            label: t("menu.toolbar.openDialog.rtl"),
            value: "rtl",
          },
          {
            label: t("menu.toolbar.openDialog.ttb"),
            value: "ttb",
          },
          {
            label: t("menu.toolbar.openDialog.btt"),
            value: "btt",
          },
        ],
        itemVisible: props.config.openType == "drawer",
        width: "100%",
      },
    ]);
    return () => {
      return (
        <div class="open-page">
          <kui-form
            model={props.config}
            items={items.value}
            item-width="100%"
            label-width="140px"
          ></kui-form>
        </div>
      );
    };
  },
});

const { t } = useI18n();

const action = {
  label: t("menu.toolbar.openDialog.label"),
  value: "OpenDialog",
};

export { OpenDialog, action };
