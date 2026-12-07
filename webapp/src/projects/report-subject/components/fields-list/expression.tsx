import { defineComponent, ref } from "vue";
import CommonQueryEditor from "../common-query-editor";
import "./expression.scss";
import {
  WidgetType,
  EditorView,
  Decoration,
  ViewUpdate,
  ViewPlugin,
  DecorationSet,
  MatchDecorator,
} from "@codemirror/view";
import { SvgIcon } from "..";
import { useI18n } from "@szkingdom.koca/template/hooks";

function createPlaceholderPlugin(
  uniqueKey,
  matchRegx,
  themeConfig,
  textFormatter = (t) => t
) {
  class PlaceholderWidget extends WidgetType {
    constructor(readonly text: string) {
      super();
    }

    eq(other) {
      return other.text == this.text;
    }

    toDOM() {
      let wrap = document.createElement("span");
      wrap.className = uniqueKey;
      wrap.textContent = `${textFormatter(this.text)}`;
      return wrap;
    }

    ignoreEvent() {
      return false;
    }
  }

  const placeholderMatcher = new MatchDecorator({
    regexp: matchRegx,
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

  const theme = {
    [`.${uniqueKey}`]: themeConfig,
  };
  return {
    extension: placeholders.extension,
    theme,
  };
}

export default defineComponent({
  name: "Expression",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const editorRef = ref();
    const content = computed({
      get() {
        return props.modelValue;
      },
      set(val: string) {
        emit("update:modelValue", val);
      },
    });

    const addTextToEditor = (content) => {
      editorRef.value?.addTextToEditor(content);
    };

    const OPERATORS = ["+", "-", "*", "/", "%", "(", ")", "||"];
    const onOperatorDblclick = (content) => {
      addTextToEditor(content);
    };

    const fieldPlaceholderExtension = createPlaceholderPlugin(
      "cm-field",
      /\$\{([^\}]+)\}/g,
      {
        color: "#0066FF",
        backgroundColor: "rgba(231, 238, 250, 1)",
      },
      (text) => text.split(".")[1]
    );

    const customParamPlaceholderExtension = createPlaceholderPlugin(
      "cm-custom-param",
      /\$\[([^\]]+)\]/g,
      {
        color: "#0FC16D",
        backgroundColor: "rgba(231, 250, 249, 1)",
      }
    );

    const defaultTheme = EditorView.baseTheme({
      ...fieldPlaceholderExtension.theme,
      ...customParamPlaceholderExtension.theme,
    });

    const extensions = [
      defaultTheme,
      fieldPlaceholderExtension.extension,
      customParamPlaceholderExtension.extension,
    ];

    expose({
      addTextToEditor,
    });

    return () => {
      return (
        <div class="rs-field-expression">
          <div class="operator-list">
            {OPERATORS.map((i) => (
              <div
                class="operator-item"
                onDblclick={() => onOperatorDblclick(i)}
              >
                {i}
              </div>
            ))}
            <kui-tooltip
              effect="dark"
              content={t("reportSubject.expression.dblclickTip")}
              placement="right-start"
            >
              <SvgIcon name="help" />
            </kui-tooltip>
          </div>
          <CommonQueryEditor
            ref={editorRef}
            v-model={content.value}
            extensions={extensions}
            style={{ width: "370px", height: "270px" }}
          />
        </div>
      );
    };
  },
});
