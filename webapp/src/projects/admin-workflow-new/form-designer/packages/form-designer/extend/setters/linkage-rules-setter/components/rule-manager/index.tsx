import { defineComponent } from "vue";
import type { PropType } from "vue";
import type { Rule } from "../../type";
import "./index.scss";
import { emptySvg as empty } from "/@/projects/admin-workflow-new/assets/icons";
import { v4 as uuidv4 } from "uuid";
export default defineComponent({
  name: "RuleManager",
  components: {},
  emits: ["add", "update", "delete"],
  props: {
    // 规则的列表
    modelValue: {
      type: Object as PropType<Rule[]>,
      default: () => [],
    },
    linkageDesc: {
      type: String,
      default: "",
    },
    ruleType: {
      type: String,
      required: true,
    },
    RuleEditorComponent: {
      type: Object as PropType<any>,
      // required: true,
      default: null,
    },
  },
  setup(props, { emit }) {
    // console.log("props.data", props.data);
    const ruleEditorRef = ref(null);
    const ruleInDialog = ref(null);

    const modelValue = useVModel(props, "modelValue", emit);

    function handleAddRule() {
      operate = "A";
      ruleInDialog.value = {
        name: "",
        id: uuidv4(),
        type: props.ruleType,
        criteria: {
          logic: "and",
          conditions: [
            {
              field: "",
              operator: "==",
              value: "",
            },
          ],
        },
        actions: [{}],
      };
      ruleEditorRef.value?.open(ruleInDialog.value);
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
            <div class="add-btn-in-rule-list">
              <kui-button onClick={handleAddRule}>新建规则</kui-button>
            </div>
            <div class="rule-list">
              {modelValue.value?.map((rule, index) => (
                <div class="rule-item" key={index}>
                  <div>
                    <div class="rule-name">{rule.name}</div>
                    <div class="rule-actions">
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
          <div class="empty-wrap">
            <div class="empty-img">
              <kui-svg-icon data={empty} original width={68} height={68}></kui-svg-icon>
            </div>
            {/* <div class={s["empty-desc"]}>表单项数据之间的联动规则</div> */}
            <div class="empty-desc">{props.linkageDesc}</div>
            <kui-button onClick={handleAddRule}>新建规则</kui-button>
          </div>
        );
      }
      return (
        <div class="linkage-rules">
          {modelValue.value?.length ? renderRuleList() : renderEmpty()}
        </div>
      );
    };
  },
});
