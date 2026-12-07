import { defineComponent, getCurrentInstance } from "vue";
import s from "./Decision.module.scss";
import { pick } from "lodash-es";
export default defineComponent({
  name: "Decision",
  emits: ["update:modelValue"],
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
    formInfo: {
      type: Object,
      required: true,
    },
    allTaskList: {
      type: Array,
      required: true,
    },
  },
  setup(props, { emit, expose }) {
    // 拿到全部要选择的走向的节点
    const { $message } = getCurrentInstance()?.proxy!;
    // const allDecisions = computed(() => props.formInfo.activityConfig.decideActivities);
    const allDecisions = ref([]);

    onMounted(() => {
      allDecisions.value = props.formInfo.activityConfig.decideActivities.map((item) => {
        return {
          targetActivityId: item.defaultTargetActivityId ?? "",
          ...item,
        };
      });
      const newModelValue = allDecisions.value.map((item) => ({
        activityId: item.activityId,
        targetActivityId: item.targetActivityId ?? "",
      }));
      emit("update:modelValue", newModelValue);
    });

    function getActivityAssignee(id) {
      const task = props.allTaskList?.find((task) => task.activityId === id);
      return task && task.assignee ? task.assignee?.map((item) => item.name).join(",") : "";
    }

    function handleChangeDecision(decision, val) {
      decision.targetActivityId = val;
      const newModelValue = props.modelValue.filter(
        (item) => item.activityId !== decision.activityId,
      );
      emit("update:modelValue", [
        ...newModelValue,
        pick(decision, ["activityId", "targetActivityId"]),
      ]);
      validate(decision);
    }

    function validate(items = []) {
      if (items && !Array.isArray(items)) {
        items = [items];
      }
      items = items.length ? items : allDecisions.value;
      const valid = items.every((decision) => {
        decision.error = !decision.targetActivityId;
        return !decision.error;
      });
      // TODO: 暂时不要这个提示，kui-radio-group 会重复提示
      // if (!valid) $message.error("请选择流程走向");
      return valid;
    }

    expose({
      validate,
    });

    return () =>
      allDecisions.value.map((decision) => (
        <>
          <div class={[s.decision, decision.error && s["is-error"]]}>
            <div class={s["decision-desc"]}>
              <span>{decision.activityName}</span>
            </div>
            {
              <kui-radio-group
                modelValue={decision.targetActivityId}
                onUpdate:modelValue={(val) => handleChangeDecision(decision, val)}
                validate-event={false}
              >
                {decision.choices.map((item) => (
                  <kui-radio label={item.activityId} validate-event={false}>
                    {item.activityName}

                    {getActivityAssignee(item.activityId)
                      ? `-${getActivityAssignee(item.activityId)}`
                      : ""}
                  </kui-radio>
                ))}
              </kui-radio-group>
            }
          </div>
          {/* {decision.error ? <div class={s["error-text"]}>请选择走向</div> : null} */}
        </>
      ));
  },
});
