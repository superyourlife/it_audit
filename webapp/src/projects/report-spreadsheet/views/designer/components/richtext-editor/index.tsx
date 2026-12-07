import { defineComponent } from "vue";
import { KuiRichtext } from "@szkingdom.koca.pro/richtext";
import { useUniver } from "/@/projects/report-spreadsheet/hooks";
import { useContextParam } from "../expression/hooks/useContext";
import { useSysParams } from "../../hooks/param";
import { useReportParam } from "../../hooks/useReportParam";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

export default defineComponent({
  name: "RichtextEditor",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    scope: {
      type: Number,
      default: 3,
    },
    config: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const model = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });
    const univer = useUniver();

    const { contextParam } = useContextParam(props);
    const { sysParamList } = useSysParams();
    const { reportParamList } = useReportParam(univer);

    const treeData = computed(() => {
      return [
        {
          code: "context",
          name: t("expression.context"),
          children: contextParam.value,
          disabled: true,
        },
        {
          code: "report",
          name: t("expression.report"),
          children: reportParamList.value,
          disabled: true,
        },
        {
          code: "system",
          name: t("expression.system"),
          children: sysParamList.value,
          disabled: true,
        },
      ];
    });

    let tinyMce: any = null;

    const onInit = (editor) => {
      tinyMce = editor;
    };
    const handleNodeDbClick = (data) => {
      if (data.disabled) {
        return;
      }
      tinyMce.selection.setContent(`{{${data.code}}}`);
      tinyMce.selection.setRng(tinyMce.selection.getRng());
      tinyMce.focus();
    };

    const renderNode = (h: any, { data }: any) => {
      return (
        <div class="expr-option-node" onDblclick={() => handleNodeDbClick(data)}>
          <div class="label">
            <span class="name"> {data.name}</span>
          </div>
        </div>
      );
    };

    return () => {
      return (
        <div class="richtext-editor">
          <KuiRichtext v-model={model.value} onInit={onInit} config={props.config}></KuiRichtext>
          <div class="params">
            <div>
              <span class="title">{t("expression.var")}</span>
              <span class="tips">({t("expression.dbInsert")})</span>
            </div>
            <kui-tree
              class="expr-tree"
              data={treeData.value}
              node-key="code"
              highlight-current={true}
              default-expand-all={true}
              expand-on-click-node={false}
              render-content={renderNode}
            />
          </div>
        </div>
      );
    };
  },
});
