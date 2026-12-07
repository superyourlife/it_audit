import { defineComponent } from "vue";
import "./setter-item.scss";

export const SetterItem = defineComponent({
  name: "SetterItem",
  props: {
    title: {
      type: String,
      default: "",
    },
  },
  setup(props, { slots }) {
    return () => {
      return (
        <div class="setter-item">
          <div class="title" style={{ color: "#797979", fontSize: "12px" }}>
            {props.title}
          </div>
          <div class="controller">{slots.default?.()}</div>
        </div>
      );
    };
  },
});
