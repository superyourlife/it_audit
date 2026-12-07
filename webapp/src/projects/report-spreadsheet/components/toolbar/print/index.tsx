import { defineComponent } from "vue";

export default defineComponent({
  name: "Print",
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
        <div class="print">
          {item.icon && <i class={item.icon} style="margin-right:4px;" />}
          {item.label && <span>{item.label}</span>}
        </div>
      );
    };
  },
});
