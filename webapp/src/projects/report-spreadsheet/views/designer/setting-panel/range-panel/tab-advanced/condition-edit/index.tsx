import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import ExpressionInput from "../../../../components/expression-input";
import { FontFormatSetter } from "../../../setters";
import RichtextEditor from "../../../../components/richtext-editor";

export default defineComponent({
  name: "ConditionEdit",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    data: {
      type: Object,
      default: () => ({}),
    },
    hyperlink: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue", "save"],
  setup(props, { emit }) {
    const vis = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const { t } = useI18n();

    const items = computed(() => [
      {
        label: t("attr.condition.title"),
        prop: "label",
        required: true,
        size: "small",
        width: "100%",
      },
      {
        label: t("attr.condition.rule"),
        prop: "rule.expr",
        width: "100%",
        required: true,
      },
      {
        label: t("attr.condition.scope"),
        prop: "scope",
        mold: "radio-group",
        width: "100%",
        size: "small",
        options: [
          {
            label: t("attr.condition.range.cell"),
            value: "cell",
          },
          {
            label: t("attr.condition.range.row"),
            value: "row",
          },
          {
            label: t("attr.condition.range.col"),
            value: "column",
          },
        ],
      },
      {
        label: t("attr.condition.style"),
        prop: "style",
      },
      {
        label: t("attr.condition.hideRow"),
        prop: "hideRow",
        size: "small",
        mold: "switch",
        itemWidth: "45%",
      },
      {
        label: t("attr.condition.hideCol"),
        prop: "hideCol",
        size: "small",
        mold: "switch",
        itemWidth: "45%",
      },
      {
        label: t("attr.condition.pagi"),
        prop: "pagi",
        size: "small",
        mold: "radio-group",
        options: [
          {
            label: t("attr.condition.pagiOption.none"),
            value: "none",
          },
          {
            label: t("attr.condition.pagiOption.rowBefore"),
            value: "rowBefore",
          },
          {
            label: t("attr.condition.pagiOption.rowAfter"),
            value: "rowAfter",
          },
          {
            label: t("attr.condition.pagiOption.colBefore"),
            value: "colBefore",
          },
          {
            label: t("attr.condition.pagiOption.colAfter"),
            value: "colAfter",
          },
        ],
        width: "100%",
      },
      {
        label: t("attr.condition.hideLink"),
        prop: "hideLink",
        mold: "select",
        multiple: true,
        options: props.hyperlink,
        valueKey: "hi",
        size: "small",
        width: "100%",
      },
      {
        label: t("menu.conditionPopup.style"),
        prop: "popupStyle",
        mold: "radio-group",
        options: [
          {
            label: t("menu.conditionPopup.message"),
            value: "message",
          },
          {
            label: t("menu.conditionPopup.dialog"),
            value: "dialog",
          },
        ],
        size: "small",
        width: "100%",
        required: !!props.data.popupContent,
      },
      {
        label: t("menu.conditionPopup.type"),
        prop: "type",
        mold: "radio-group",
        options: [
          {
            label: t("menu.conditionPopup.info"),
            value: "info",
          },
          {
            label: t("menu.conditionPopup.success"),
            value: "success",
          },
          {
            label: t("menu.conditionPopup.warning"),
            value: "warning",
          },
          {
            label: t("menu.conditionPopup.error"),
            value: "error",
          },
        ],
        size: "small",
        width: "100%",
        required: !!props.data.popupContent && props.data.popupStyle == "message",
      },

      {
        label: t("attr.condition.popup"),
        prop: "popupContent",
        size: "small",
      },
    ]);

    const handleOk = () => {
      emit("save");
    };

    return () => {
      const { data } = props;
      return (
        <kui-dialog
          title={data?.label}
          v-model={vis.value}
          width="1000"
          z-index={1000}
          okCallback={handleOk}
        >
          <kui-form
            model={data}
            items={items.value}
            itemWidth="95%"
            v-slots={{
              ["rule.expr"]() {
                return <ExpressionInput v-model={data.rule.expr}></ExpressionInput>;
              },
              style() {
                return <FontFormatSetter v-model={data.style} showBg={true} showVa={false} />;
              },
              popupContent() {
                return <RichtextEditor v-model={data.popupContent} scope={3} />;
              },
            }}
          ></kui-form>
        </kui-dialog>
      );
    };
  },
});
