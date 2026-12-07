import { defineComponent, ref } from "vue";
import s from "./index.module.scss";
import FunctionDialog from "./FunctionDialog.vue";
import InputButton from "../input-button";
import OrgDialog from "./OrgDialog2.vue";
import { isObject, isString } from "lodash-es";
export default defineComponent({
  name: "UserSelect",
  components: { FunctionDialog, OrgDialog, InputButton },
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: [Array, null],
      required: true,
    },
    placeholder: String,
    formId: String,
    // type: 1 为 组织架构选人  2 为 公式选人
    type: {
      type: Number,
      default: 1,
    },
    variant: {
      type: String,
      default: "default",
    },
  },
  setup(props, { emit }) {
    const CUSTOMVAR_MAP = {
      starter: "流程发起人",
      lastUserTaskAssignee: "上一节点处理人",
    };

    const orgDialogVisible = ref(false);

    const functionDialogVisible = ref(false);

    const displayValue = computed(() => {
      let result = [];
      if (props.type === 1) {
        result = (props.modelValue || []).map((user) => user.name);
      } else {
        result = (props.modelValue || []).reduce((cur, next) => {
          return next.args.reduce((cur2, next2) => {
            if (next2.value) {
              if (isObject(next2.value) && next2.value.name) {
                cur2.push(next2.value.name);
              } else if (isString(next2.value)) {
                if (next2.type === "CUSTOMVAR") {
                  CUSTOMVAR_MAP[next2.value] && cur2.push(CUSTOMVAR_MAP[next2.value]);
                } else if (next2.type === "VAR") {
                  cur2.push(next2.value);
                }
              }
            }
            return cur2;
          }, cur);
        }, result);
      }

      return result.join(",");
    });

    const modelValue = computed({
      get() {
        return props.modelValue || [];
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    function handleOpenDialog() {
      if (props.type === 1) {
        orgDialogVisible.value = true;
      } else {
        functionDialogVisible.value = true;
      }
    }

    const clear = () => {
      emit("update:modelValue", []);
    };

    return () => (
      <div class={s["user-select"]}>
        <input-button
          icon="kui-icon-group"
          mold-props={{ modelValue: displayValue.value, showTooltip: true, variant: props.variant }}
          onBtnClick={handleOpenDialog}
          onClear={clear}
        />
        <function-dialog
          v-model={modelValue.value}
          v-model:visible={functionDialogVisible.value}
          formId={props.formId}
        ></function-dialog>
        <org-dialog
          v-model={modelValue.value}
          v-model:visible={orgDialogVisible.value}
        ></org-dialog>
      </div>
    );
  },
});
