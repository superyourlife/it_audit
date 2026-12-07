import { defineComponent, onActivated, provide } from "vue";
import {
  init,
  schemaExport,
  schemaImport,
  Workbench,
  WorkflowFormPreview,
} from "@szkingdom.koca/lowcode-engine";
import { useRoute } from "vue-router";
import pickFromTemplateList from "./components/pick-template";
import { useInitFormDesigner, transSchemaToMobileH5 } from "./extend";
import { useGlobalContent } from "../form-lib/global-contents";
import { useAPI } from "../form-lib/api";
import { useAutosave } from "./hooks/useHistory";
import styles from "./index.module.scss";
import { merge } from "lodash-es";
import { SectionComponents } from "./extend/section-components";
export default defineComponent({
  name: "Designer",
  props: {
    formDesignerConfig: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const globalContent = useGlobalContent();
    const { query } = useRoute();
    const { initFormDesigner } = useInitFormDesigner();
    const api = useAPI(query.from);
    const designerConfig = merge(
      {
        business: {
          api,
          globalContent,
        },
        design: {
          autoSaveInterval: 30 * 1000,
        },
        withHighCode: {
          enable: true,
          label: "业务组件",
        }, // 高码组件开关
      },
      props.formDesignerConfig?.designer ?? {},
    );

    const skeletonConfig = merge(
      {
        topArea: {
          page: {
            showOnly: true,
            pageName: (query.componentName || query.metatitle || "") as string,
          },
          history: false,
          preview: false,
        },
        leftArea: {
          basicCompPane: {
            enable: true,
            defaultCollapseKeys: [
              // "custom",
              "wfLayout",
              "wfDataEntry",
              "wfProcessDataField",
              "wfProComponents",
              "wfEnter",
              "wfDisplay",
              "wfCommon",
              "wfDeprecated",
            ],
          },
          bizCompPane: false,
          fieldCompPane: false,
          // withHighCode: true,
          useOldCodePane: true,
          compPaneSlots:
            query.from === "component"
              ? []
              : [
                  {
                    label: "复用区块",
                    name: "section",
                    com: SectionComponents,
                  },
                ],
        },
        customRenderer: {
          // SettingPane,
        },
      },
      props.formDesignerConfig?.skeleton ?? {},
    );

    const { skeleton, editor, EditorKey } = initFormDesigner(() =>
      init(designerConfig, skeletonConfig),
    );

    useAutosave(() => {
      const designer = editor.get("designer");
      designer.project?.trigglePageSave?.();
    });

    // 设置缓存式api，此处可直接使用api key value 式注册
    editor.Cacher.setApis({
      ...api,
    });

    WorkflowFormPreview.setMobileFormSchemaTransfer(transSchemaToMobileH5);

    const btns = [WorkflowFormPreview, schemaExport, schemaImport];
    if (query.from === "form") {
      btns.push(pickFromTemplateList);
    }

    skeleton.add("FncBtns", btns);

    provide(EditorKey, editor);

    const setPageInfo = () => {
      let pageInfo = {};
      if (query.from === "component") {
        pageInfo = {
          pageId: query.componentId,
          pageName: decodeURIComponent(query.componentName as string),
        };
      } else if (query.pageId) {
        pageInfo = {
          pageId: query.pageId,
          pageName: decodeURIComponent((query.pageName || query.metatitle) as string),
        };
      }
      editor.set("pageInfo", pageInfo);
    };

    setPageInfo();
    onActivated(() => {
      setPageInfo();
    });

    onMounted(() => {
      if (query.from === "template") {
        const designer = editor.get("designer");
        designer.project?.trigglePageSave?.();
      }
    });

    return () => <Workbench class={styles["designer-app"]} skeleton={skeleton} editor={editor} />;
  },
});
