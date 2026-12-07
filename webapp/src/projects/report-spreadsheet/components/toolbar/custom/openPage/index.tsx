import { defineComponent } from "vue";

const OpenPage = defineComponent({
  name: "OpenPage",
  props: {
    config: { type: Object, default: () => ({}) },
  },
  setup(props) {
    return () => {
      return (
        <div class="open-page">
          <kui-form></kui-form>
        </div>
      );
    };
  },
});
