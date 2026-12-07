import { Codemirror } from "vue-codemirror";
import { defineComponent, computed, ref, PropType } from "vue";
import { javascript } from "@codemirror/lang-javascript";
import { oneDark } from "@codemirror/theme-one-dark";
import {
  WidgetType,
  EditorView,
  Decoration,
  ViewUpdate,
  ViewPlugin,
  DecorationSet,
  MatchDecorator,
} from "@codemirror/view";

export default defineComponent({
  name: "AdvancedConfigure",
  props: {
    modelValue: {
      type: String,
      default: "",
    },

    extensions: {
      type: Array as PropType<any[]>,
      default: () => [oneDark],
    },
    lcNode: {
      type: Object,
      default: () => ({}),
    },
    propsValue: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {

    const fullscreen = ref(false);
    const editor = ref();
    const value = ref("");
    const height = computed(() => {
      return fullscreen.value ? "100%" : props.height || "180px";
    });

    const view = shallowRef();
    const handleReady = (payload) => {
      view.value = payload.view;
    };

    class PlaceholderWidget extends WidgetType {
      constructor(readonly text: string) {
        super();
      }

      eq(other: CheckboxWidget) {
        return other.text == this.text;
      }

      toDOM() {
        let wrap = document.createElement("span");
        wrap.className = "cm-boolean-toggle";
        wrap.textContent = `[${this.text}]`;
        return wrap;
      }

      ignoreEvent() {
        return false;
      }
    }

    const placeholderMatcher = new MatchDecorator({
      regexp: /\[\[(\w+)\]\]/g,
      decoration: (match) =>
        Decoration.replace({
          widget: new PlaceholderWidget(match[1]),
        }),
    });

    const placeholders = ViewPlugin.fromClass(
      class {
        placeholders: DecorationSet;
        constructor(view: EditorView) {
          this.placeholders = placeholderMatcher.createDeco(view);
        }
        update(update: ViewUpdate) {
          this.placeholders = placeholderMatcher.updateDeco(
            update,
            this.placeholders
          );
        }
      },
      {
        decorations: (instance) => instance.placeholders,
        provide: (plugin) =>
          EditorView.atomicRanges.of((view) => {
            return view.plugin(plugin)?.placeholders || Decoration.none;
          }),
      }
    );

    const defaultTheme = EditorView.baseTheme({
      ".cm-boolean-toggle": { color: "#1890FF", backgroundColor: "black" },
    });
    const extensions = [
      defaultTheme,
      ...props.extensions,
      javascript(),
      placeholders.extension,
    ];


    onMounted(() => {
      // 添加拖动事件监听器
      const dragDiv = document.getElementById("drag-box");
      document
        .getElementById("drag-box")
        ?.addEventListener("dragstart", function (event) {
          event.dataTransfer?.setData("text/plain", dragDiv?.innerText);
        });
      document
        .getElementById("editor")
        .addEventListener("dragover", function (event) {
          event.preventDefault(); // 允许放置
        });
      document
        .getElementById("editor")!
        .addEventListener("drop", function (event) {
          event.preventDefault();
          var data = event.dataTransfer.getData("text/plain");

          // 获取光标位置
          const state = view.value.state;
          state.replaceSelection("dragDivdragDivdragDiv");
          // const cm = editor.value;

          // var doc = state.doc;
          // debugger;
          // var cursor = doc.getCursor();

          // // 在光标位置插入拖动的内容
          // doc.replaceRange(data, cursor);
        });
    });

    return () => {
      return (
        <Codemirror
          id="editor"
          ref={editor}
          v-model={value.value}
          extensions={extensions}
          style={{ height: height.value }}
          onReady={handleReady}
        ></Codemirror>
      );
    };
  },
});
