import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import { ElButton, ElMessage } from "element-plus";
import { defineComponent, ref } from "vue";
import styles from "./data-input.module.scss";

export default defineComponent({
  name: "DataInput",
  emits: ["applyJson"],
  setup(props, { emit }) {
    const jsonRef = ref();
    const jsonValue = ref("[]");
    const tips = ref("请输入json格式的数组");

    const handleUseJson = () => {
      if (jsonRef.value) {
        const jsonStr = jsonRef.value.getData();
        try {
          const jsonArr = JSON.parse(jsonStr);
          if (Array.isArray(jsonArr)) {
            emit("applyJson", jsonArr);
          } else {
            ElMessage.warning("请输入数组");
          }
        } catch (err) {
          ElMessage.error("JSON解析报错");
        }
      }
    };

    return () => {
      return (
        <div class={styles.jsonInputContainer}>
          <KuiJsonEditor
            ref={jsonRef}
            modelValue={jsonValue.value}
            height={60}
            tips={tips.value}
          ></KuiJsonEditor>
          <ElButton onClick={handleUseJson}>应用json数据</ElButton>
        </div>
      );
    };
  },
});
