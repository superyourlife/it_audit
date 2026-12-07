import { defineComponent, ref } from "vue";
import { Codemirror } from "vue-codemirror";
import { sql } from "@codemirror/lang-sql";
import { oneDark } from "@codemirror/theme-one-dark";
import { ParamList } from "/@/projects/report-subject/components";
import { useQueryContext } from "../query-context-provider";
import { EditorSelection } from "@codemirror/state";
import NL2SQL from "./nl2sql";

export default defineComponent({
  name: "MainTop",
  props: {},
  emits: [],
  setup(_, { expose }) {
    const { detail } = useQueryContext();
    const view = shallowRef();
    const insertPointer = ref();

    const handleReady = (payload) => {
      view.value = payload.view;
    };

    const handleFocus = () => {};

    const handleBlur = () => {
      const editorState = view.value.state;
      insertPointer.value = editorState.selection.ranges[0].from;
    };

    const addTextToEditor = (content) => {
      if (!content) return;

      const editorState = view.value.state;

      const from = insertPointer.value ?? editorState.doc.length;

      view.value.dispatch({
        changes: { from, insert: content },
        selection: EditorSelection.create([
          EditorSelection.range(from, from + content.length),
        ]),
      });
    };

    const onUpdateFromNL2SQL = (dataSourceId, sql) => {
      if (dataSourceId) {
        detail.sqlDetail.dataSourceId = dataSourceId;
      }
      addTextToEditor(sql);
    };

    expose({ addTextToEditor });

    return () => {
      return (
        <div class="top">
          <div class="left">
            {/* @ts-ignore */}
            <Codemirror
              id="editor"
              class="sql-editor"
              v-model={detail.sqlDetail.sql}
              extensions={[sql(), oneDark]}
              onReady={handleReady}
              onBlur={handleBlur}
              onFocus={handleFocus}
            />
            <NL2SQL onUpdate={onUpdateFromNL2SQL} />
          </div>
          <div class="right">
            <ParamList onDbclick={(text) => addTextToEditor(`#{${text}}`)} />
          </div>
        </div>
      );
    };
  },
});
