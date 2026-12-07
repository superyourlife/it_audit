import { defineComponent } from "vue";

export default defineComponent({
  name: "KuiWfForm",
  props: {},
  setup(props, { slots }) {
    return () => <kui-form></kui-form>;
  },
});
