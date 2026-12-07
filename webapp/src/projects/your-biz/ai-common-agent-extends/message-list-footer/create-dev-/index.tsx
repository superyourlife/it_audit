import { defineComponent } from "vue";

export default defineComponent({
  name: "JavaScriptRender",
  props: {
    raw: {
      type: Object,
      required: true,
    },
  },
  setup(props) {
    return () => <div class="javascript-render mt-2"></div>;
  },
});
