import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import ExpressionInput from "../expression-input";

export default defineComponent({
  name: "FormatPanel",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    formatter: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue", "save"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const formRef = ref(null);

    const vis = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const items = computed(() => {
      return [
        {
          label: t("attr.property.type"),
          prop: "type",
          mold: "select",
          options: [
            {
              label: t("attr.property.number"),
              value: "number",
            },
            {
              label: t("attr.property.date"),
              value: "date",
            },
          ],
          required: true,
          size: "small",
          width: "100%",
        },
        props.formatter.type == "number" && {
          label: t("attr.property.precision"),
          prop: "precision",
        },
        props.formatter.type == "number" && {
          label: t("attr.property.thousandth"),
          prop: "thousandth",
          mold: "switch",
          size: "small",
          width: "100%",
        },
        props.formatter.type == "date" && {
          label: t("attr.property.pattern"),
          prop: "pattern",
          required: true,
          size: "small",
          width: "100%",
        },
        {
          label: t("attr.property.prefix"),
          prop: "prefix",
          size: "small",
          width: "100%",
        },
        {
          label: t("attr.property.suffix"),
          prop: "suffix",
          size: "small",
          width: "100%",
        },
      ].filter(Boolean);
    });

    const handleOk = () => {
      formRef.value?.validate((flag) => {
        if (flag) {
          if (props.formatter.type == "number") {
            let pattern = "";
            if (props.formatter.prefix) {
              pattern += props.formatter.prefix;
            }
            if (props.formatter.thousandth) {
              pattern += "1,234";
            } else {
              pattern += "1234";
            }
            if (props.formatter.precision > 0) {
              pattern += ".";
              for (let i = 0; i < props.formatter.precision; i++) {
                pattern += "0";
              }
            }
            if (props.formatter.suffix) {
              pattern += props.formatter.suffix;
            }
            props.formatter.preset = pattern;
          } else {
            props.formatter.preset = props.formatter.pattern;
          }
          emit("save", props.formatter);
          handleClose();
        }
      });
    };
    const handleClose = () => {
      vis.value = false;
    };

    return () => {
      return (
        <kui-dialog
          v-model={vis.value}
          title={t("attr.property.format")}
          okCallback={handleOk}
          cancelCallback={handleClose}
          width="600"
        >
          <kui-form
            ref={formRef}
            model={props.formatter}
            items={items.value}
            itemWidth="95%"
            v-slots={{
              precision() {
                return (
                  <ExpressionInput
                    v-model={props.formatter.precision}
                    showDataSubject
                  ></ExpressionInput>
                );
              },
            }}
          ></kui-form>
        </kui-dialog>
      );
    };
  },
});
