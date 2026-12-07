import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, ref } from "vue";
import ArgvSetting from "./argv-setting";
import CodeEditor from "../code-editor";
import RedirectTreeSelect from "/@/projects/report-base/redirect/tree-select";

export default defineComponent({
  name: "HyperlinkEdit",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    data: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue", "save"],
  setup(props, { emit }) {
    const selectOptions = ref<any[]>([]);
    const inited = ref<any>(false);
    const visible = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });
    const { t } = useI18n();
    const formItems = computed(() => {
      return [
        {
          label: t("attr.hyperlink.label"),
          prop: "label",
          required: true,
          size: "small",
          width: "100%",
        },
        props.data.type == "url" && {
          label: t("attr.hyperlink.url"),
          prop: "url",
          required: true,
          rules: [{ valid: "url" }],
          width: "100%",
        },
        props.data.type == "url" && {
          label: t("attr.hyperlink.target"),
          prop: "target",
          required: true,
          mold: "select",
          options: [
            {
              label: t("attr.hyperlink.self"),
              value: "_self",
            },
            {
              label: t("attr.hyperlink.blank"),
              value: "_blank",
            },
          ],
          width: "100%",
        },
        props.data.type == "router" && {
          label: t("attr.hyperlink.menu"),
          prop: "menuCode",
          width: "100%",
          mold: "RedirectTreeSelect",
          required: true,
        },
      ].filter(Boolean);
    });

    const handleParamsChange = (v) => {
      selectOptions.value = v;
      if (inited.value || props.data.menuCode != props.data.oldMenuCode) {
        props.data.args = v;
      } else {
        inited.value = true;
      }
    };

    const handleOk = () => {
      emit("save");
    };

    return () => {
      const { data } = props;
      return (
        <kui-dialog v-model={visible.value} title={data?.label} width="800px" okCallback={handleOk}>
          {data?.type !== "function" && (
            <kui-form model={data} items={formItems.value} size="small" itemWidth="98%">
              {{
                menuCode: () => {
                  return (
                    <RedirectTreeSelect
                      v-model={data.menuCode}
                      onParamsChange={handleParamsChange}
                      width="100%"
                    />
                  );
                },
              }}
            </kui-form>
          )}
          <ArgvSetting argList={data.args} />
          {data?.type == "function" && <CodeEditor v-model={data.body} />}
        </kui-dialog>
      );
    };
  },
});
