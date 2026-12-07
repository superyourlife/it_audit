import { defineComponent } from "vue";

export const SetterGroup = defineComponent({
  name: "SetterGroup",
  props: {
    title: {
      type: String,
      default: "",
    },
    name: {
      type: String,
      default: "",
    },
  },
  setup(props, { slots }) {
    return () => {
      return (
        <kui-collapse-item
          title={props.title}
          class="setter-group"
          name={props.name}
          v-slots={{
            default: slots.default,
            title: slots.title,
          }}
        >
          {/* {slots.default?.()} */}
        </kui-collapse-item>
      );
    };
  },
});
