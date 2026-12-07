import { defineComponent } from "vue";
import {
  getColorByFirstChar,
  getFirstCharacter,
} from "/@/projects/admin-workflow-new/utils/common";
import "./index.scss";
export default defineComponent({
  name: "CcUserList",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const handleRemove = (user) => {
      modelValue.value = modelValue.value.filter((item) => item.userId !== user.userId);
    };

    const modelValue = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    return () => (
      <div class="cc-user-list">
        {modelValue.value.map((user) => (
          <div class="cc-user" key={user.userId}>
            <div class="icon" style={{ background: getColorByFirstChar(user.userName) }}>
              {getFirstCharacter(user.userName)}
            </div>
            <div class="name">{user.userName}</div>
            <div class={["kui-icon-close"]} onClick={() => handleRemove(user)}></div>
          </div>
        ))}
      </div>
    );
  },
});
