import { defineComponent, ref, shallowRef } from "vue";
import { Codemirror } from "vue-codemirror";
import { EditorSelection } from "@codemirror/state";

/**
 * 基于vue-codemirror封装: 添加字符串到指定光标位置、字数限制逻辑
 */
export default defineComponent({
  name: "CommonQueryEditor",
  props: {
    extensions: {
      type: Array,
      default: () => [],
    },
    lengthLimit: {
      type: Number,
    },
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, expose }) {
    const view = shallowRef();
    const insertPointer = ref();
    const content = computed({
      get() {
        return props.modelValue;
      },
      set(val: string) {
        const isMoreThen = props.lengthLimit && val.length > props.lengthLimit;
        if (isMoreThen) {
          return;
        }

        emit("update:modelValue", val);
      },
    });

    const handleReady = (payload) => {
      view.value = payload.view;
    };

    const handleFocus = () => {};

    const handleBlur = () => {
      const editorState = view.value.state;
      insertPointer.value = editorState.selection.ranges[0].from;
    };

    const addTextToEditor = (content = "dragDivdragDivdragDiv") => {
      const editorState = view.value.state;

      const from = insertPointer.value ?? editorState.doc.length;

      view.value.dispatch({
        changes: { from, insert: content },
        selection: EditorSelection.create([
          EditorSelection.range(from, from + content.length),
        ]),
      });
    };

    expose({ addTextToEditor });

    return () => {
      return (
        /** @ts-ignore */
        <Codemirror
          id="editor"
          class="sql-editor"
          style={{
            width: "300px",
            maxWidth: "100%",
          }}
          v-model={content.value}
          extensions={props.extensions}
          onReady={handleReady}
          onBlur={handleBlur}
          onFocus={handleFocus}
        />
      );
    };
  },
});
