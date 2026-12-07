import { defineComponent } from "vue";

export default defineComponent({
  name: "Export",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    return () => {
      const { item } = props;
      return (
        <div>
          {item.icon && <i class={item.icon} style="margin-right:4px;" />}
          {item.label && <span>{item.label}</span>}
          <i class="kui-icon-arrow-down" style="margin-left: 4px;"></i>
        </div>
      );
    };
  },
});
