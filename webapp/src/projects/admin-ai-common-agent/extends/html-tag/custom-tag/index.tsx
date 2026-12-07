import { defineComponent } from "vue";

export default defineComponent({
  name: "Think",
  props: ["message", "children"],
  setup(props) {
    return () => {
      const isThinkEnd = props.message.content?.includes?.("</think>");
      return <files-card ref="filesCardRef" name="测试文件" />;
    };
  },
});
