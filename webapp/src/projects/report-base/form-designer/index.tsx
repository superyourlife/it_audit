import { defineComponent } from "vue";
import {
  Editor,
  init,
  schemaExport,
  schemaImport,
  Workbench,
} from "@szkingdom.koca/lowcode-engine";
import * as api from "./api";
import { useInitFormDesigner } from "./extend";
import { useGlobalContent } from "./global-local";
import { useInitReportSubject } from "./extend/utils";

export default defineComponent({
  name: "FormDesigner",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    extendApi: {
      type: Function,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const outerEditor = new Editor();
    const globalContent = useGlobalContent();
    const { initFormDesigner } = useInitFormDesigner();
    useInitReportSubject();

    const { skeleton, editor, EditorKey } = initFormDesigner(() =>
      init(
        {
          editor: outerEditor,
          business: {
            api: {
              ...api,
              ...(props.extendApi?.(emit) || {}),
            },
            globalContent,
          },
        },
        {
          leftArea: {
            outlineTree: false,
            useOldCodePane: true,
            basicCompPane: {
              enable: true,
              defaultCollapseKeys: ["sheetForm"],
            },
          },
        },
      ),
    );
    editor.set("pageInfo", {
      pageId: 1,
    });
    skeleton.add("FncBtns", [schemaExport, schemaImport]);
    provide(EditorKey, editor);
    return () => {
      return <Workbench skeleton={skeleton} editor={editor} />;
    };
  },
});
