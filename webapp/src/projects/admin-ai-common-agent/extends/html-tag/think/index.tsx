import { defineComponent } from "vue";

export default defineComponent({
  name: "Think",
  props: ["message", "children"],
  setup(props) {
    return () => {
      const isThinkEnd = props.message.content?.includes?.("</think>");
      return (
        <thinking
          status={isThinkEnd ? "end" : "thinking"}
          content={props.children()}
          buttonWidth="200px"
          class="mb-4!"
        >
          {{
            label({ status }) {
              if (status === "thinking") {
                return "思考中...";
              }
              return "已深度思考";
            },
            content() {
              return props.children();
            },
          }}
        </thinking>
      );
    };
  },
});
