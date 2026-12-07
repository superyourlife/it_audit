import { computed, defineComponent, ref } from "vue";
import { Search } from "@element-plus/icons-vue";
import ExprEditor from "./expr-editor";
import QuickKey from "./quick-key";
import OptionTree from "./option-tree";
import "./index.scss";
import { useExpression } from "./expression";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ExpressionModal",
  props: [],
  setup(props) {
    const exprDom = ref();
    const filterStr = ref();
    const { t } = useI18n();
    const expression = useExpression()!;
    const clickKey = (key) => {
      exprDom.value.insertChar(key);
    };
    const okCallback = () => {
      expression.bind();
    };
    const visible = computed({
      get() {
        return expression?.visible;
      },
      set(value) {
        expression.visible = value;
      },
    });

    const cancel = () => {
      expression.close();
    };
    return () => {
      return (
        <kui-dialog
          class="expression-dialog"
          v-model={visible.value}
          title={t("expression.dialogTitle")}
          width={945}
          height={649}
          v-slots={{
            footer() {
              return (
                <div class="footer-box">
                  <div class="right">
                    <kui-button
                      type="null"
                      text={t("expression.cancel")}
                      onClick={cancel}
                    ></kui-button>
                    <kui-button text={t("expression.confirm")} onClick={okCallback}></kui-button>
                  </div>
                </div>
              );
            },
          }}
        >
          <div class="expression-wrapper">
            <div class="expr-editor">
              <ExprEditor ref={exprDom} />
            </div>
            <div class="quick-box">
              <QuickKey onClick={clickKey} />
            </div>
            <div class="suggestion">
              <div class="banner">
                <span style="margin-right: 20px;">{t("expression.insert")}</span>
                <kui-input
                  prefixIcon={Search}
                  placeholder={t("expression.search")}
                  size="small"
                  v-model={filterStr.value}
                />
              </div>
              <OptionTree onDbClick={clickKey} filterStr={filterStr.value} />
            </div>
          </div>
        </kui-dialog>
      );
    };
  },
});
