import { computed, defineComponent, reactive, ref } from "vue";
import { Codemirror } from "vue-codemirror";
import { javascript } from "@codemirror/lang-javascript";
import { keymap } from "@codemirror/view";
import "./index.scss";
import { debounce } from "lodash-es";
import { CircleCloseFilled, SuccessFilled, WarningFilled } from "@szkingdom.koca/icons-vue";
import { useExpression } from "../expression";

export default defineComponent({
  name: "ExprEditor",
  props: [],
  setup(props, { expose }) {
    const codeView = ref();
    const expression = useExpression()!;
    const state = reactive({
      lintResult: {
        type: "success",
        msg: "",
      },
    });

    // 格式化代码
    function formatCode() {
      expression.formatter(expression.expr).then((ret) => {
        state.lintResult = ret;
      });
      return false;
    }

    const debounceFormat = debounce(formatCode, 2000);

    const extensions = computed(() => {
      return [javascript(), keymap.of([{ key: "shift-alt-f", run: formatCode }])];
    });
    const insertChar = (text: string) => {
      codeView.value.dispatch(codeView.value.state.replaceSelection(text));
      formatCode();
      codeView.value.focus();
    };
    const onChange = () => {
      debounceFormat();
    };
    const height = computed(() => {
      const expr = "";
      const lineCount = expr?.split("\n").length || 1;

      console.log("2----- lineCount", lineCount, expr);
      return lineCount * 23 + 10 + "px";
    });
    expose({
      insertChar,
    });
    return () => {
      return (
        <div class="expr-editor">
          <div class="code-place">
            <div class="fx">
              <lc-icon name="lc-icon-fx" font-size="24px"></lc-icon>
            </div>

            <Codemirror
              v-model={expression.expr}
              extensions={extensions.value}
              style={{ height: height.value, fontSize: "16px" }}
              onReady={({ view }) => {
                codeView.value = view;
              }}
              onChange={onChange}
              class="editor"
            />
          </div>

          <div class={["status", state.lintResult.type]}>
            {state.lintResult.type == "success" ? (
              <kui-icon>
                <SuccessFilled />
              </kui-icon>
            ) : state.lintResult.type === "warning" ? (
              <kui-icon>
                <WarningFilled />
              </kui-icon>
            ) : (
              <kui-icon>
                <CircleCloseFilled />
              </kui-icon>
            )}
            <span>{state.lintResult.msg}</span>
          </div>
        </div>
      );
    };
  },
});
