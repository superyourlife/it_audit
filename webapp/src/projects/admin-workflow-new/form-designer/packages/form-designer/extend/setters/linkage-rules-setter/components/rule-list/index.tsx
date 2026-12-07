import { defineComponent } from "vue";
import type { PropType } from "vue";
import RuleEditor from "../rule-editor";
import type { Rule } from "../../type";
import s from "./index.module.scss";
import { emptySvg as empty } from "/@/projects/admin-workflow-new/assets/icons";

export default defineComponent({
  name: "LinkageRules",
  components: {
    RuleEditor,
  },
  emits: ["add", "update", "delete"],
  props: {
    // 规则的列表
    data: {
      type: Object as PropType<Rule[]>,
      default: () => [],
    },
    linkageDesc: {
      type: String,
      default: "",
    },
  },
  setup(props, { emit }) {
    console.log("props.data", props.data);

    function handleAddRule() {
      emit("add");
    }

    function handleUpdateRule(rule: Rule, index: number) {
      emit("update", rule);
    }

    function handleDeleteRule(rule: Rule, index: number) {
      emit("delete", rule);
    }

    return () => {
      function renderRuleList() {
        return (
          <>
            <div class={s["add-btn-in-rule-list"]}>
              <kui-button onClick={handleAddRule}>新建规则</kui-button>
            </div>
            <div class={s["rule-list"]}>
              {props.data?.map((rule, index) => (
                <div class={s["rule-item"]} key={index}>
                  <div>
                    <div class={s["rule-name"]}>{rule.name}</div>
                    <div class={s["rule-actions"]}>
                      <kui-button type="text" onClick={() => handleUpdateRule(rule, index)}>
                        编辑
                      </kui-button>
                      <kui-button type="text" onClick={() => handleDeleteRule(rule, index)}>
                        删除
                      </kui-button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </>
        );
      }
      function renderEmpty() {
        return (
          <div class={s["empty-wrap"]}>
            <div class={s["empty-img"]}>
              <kui-svg-icon data={empty} original width={68} height={68}></kui-svg-icon>
            </div>
            {/* <div class={s["empty-desc"]}>表单项数据之间的联动规则</div> */}
            <div class={s["empty-desc"]}>{props.linkageDesc}</div>
            <kui-button onClick={handleAddRule}>新建规则</kui-button>
          </div>
        );
      }
      return (
        <div class={s["linkage-rules"]}>
          {props.data?.length ? renderRuleList() : renderEmpty()}
        </div>
      );
    };
  },
});
