import { defineComponent, computed } from "vue";

const SvgIcon = defineComponent({
  name: "SvgIcon",
  props: {
    prefix: {
      type: String,
      default: "icon",
    },
    name: {
      type: String,
      required: true,
    },
    color: {
      type: String,
      default: "#333",
    },
  },
  setup(props) {
    const symbolId = computed(() => `#${props.prefix}-${props.name}`);
    return () => {
      return (
        <svg aria-hidden="true" width="1em" height="1em" style="display:inline-block;">
          <use href={symbolId.value} fill={props.color} />
        </svg>
      );
    };
  },
});

// 快速定义图标组件
export const defineIcon = (name, iconName) => {
  return defineComponent({
    name,
    setup() {
      return () => {
        return <SvgIcon name={iconName}></SvgIcon>;
      };
    },
  });
};

export default SvgIcon;
