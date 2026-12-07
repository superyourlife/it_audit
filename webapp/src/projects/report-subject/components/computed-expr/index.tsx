import { Codemirror } from "vue-codemirror";
import { defineComponent, computed, ref, PropType } from "vue";
import { javascript } from "@codemirror/lang-javascript";
import { oneDark } from "@codemirror/theme-one-dark";
import { EditorSelection } from "@codemirror/state";
import {
  WidgetType,
  EditorView,
  Decoration,
  ViewUpdate,
  ViewPlugin,
  DecorationSet,
  MatchDecorator,
} from "@codemirror/view";
import { syntaxTree } from "@codemirror/language";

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

    function checkboxes(view: EditorView) {
      let widgets = [];
      for (let { from, to } of view.visibleRanges) {
        syntaxTree(view.state).iterate({
          from,
          to,
          enter: (node) => {
            if (node.name == "BooleanLiteral") {
              let isTrue =
                view.state.doc.sliceString(node.from, node.to) == "true";
              let deco = Decoration.widget({
                widget: new CheckboxWidget(isTrue),
                side: 1,
              });
              widgets.push(deco.range(node.to));
            }
          },
        });
      }
      return Decoration.set(widgets);
    }

    const checkboxPlugin = ViewPlugin.fromClass(
      class {
        decorations: DecorationSet;

        constructor(view: EditorView) {
          this.decorations = checkboxes(view);
        }

        update(update: ViewUpdate) {
          if (
            update.docChanged ||
            update.viewportChanged ||
            syntaxTree(update.startState) != syntaxTree(update.state)
          )
            this.decorations = checkboxes(update.view);
        }
      },
      {
        decorations: (v) => v.decorations,

        eventHandlers: {
          mousedown: (e, view) => {
            let target = e.target as HTMLElement;
            if (
              target.nodeName == "INPUT" &&
              target.parentElement!.classList.contains("cm-boolean-toggle")
            )
              return toggleBoolean(view, view.posAtDOM(target));
          },
        },
      }
    );

    function toggleBoolean(view: EditorView, pos: number) {
      let before = view.state.doc.sliceString(Math.max(0, pos - 5), pos);
      let change;
      if (before == "false")
        change = { from: pos - 5, to: pos, insert: "true" };
      else if (before.endsWith("true"))
        change = { from: pos - 4, to: pos, insert: "false" };
      else return false;
      view.dispatch({ changes: change });
      return true;
    }
    const defaultTheme = EditorView.baseTheme({
      ".cm-boolean-toggle": { color: "#1890FF", backgroundColor: "black" },
    });
    const extensions = [
      defaultTheme,
      ...props.extensions,
      javascript(),
      placeholders.extension,
    ];

    const renderMain = () => {
      return (
        <div class="code-box">
          <Codemirror
            id="editor"
            ref={editor}
            v-model={value.value}
            extensions={extensions}
            style={{ height: height.value }}
            onReady={handleReady}
          ></Codemirror>
          <div id="drag-box" draggable={true}>
            codemirrorcodemirrorcodemirrorcodemirror
          </div>
          <el-button onClick={handleAdd}>handleAdd</el-button>
        </div>
      );
    };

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
          var data = event.dataTransfer.loadData("text/plain");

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

    const handleAdd = () => {
      const state = view.value.state;

      const xx = "dragDivdragDivdragDiv";
      debugger;
      const { from } = state.selection.ranges[0];

      view.value.dispatch({
        changes: { from, insert: xx },
        selection: EditorSelection.create([
          EditorSelection.range(from, from + xx.length),
        ]),
      });
    };

    return () => {
      return renderMain();
    };
  },
});
