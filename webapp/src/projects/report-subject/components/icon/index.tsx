import { defineComponent, computed } from "vue";
import "./svg-icon.scss";

export default defineComponent({
  name: "SvgIcon",
  props: ["name", "color"],
  setup(props, { attrs }) {
    const iconName = computed(() => `#icon-${props.name}`);
    const svgClass = computed(() => {
      if (props.name) return `rs-svg-icon icon-${props.name}`;

      return "rs-svg-icon";
    });

    return () => {
      const { color } = props;

      return (
        <svg class={svgClass.value} {...attrs} style={{ color: color }}>
          <use xlink:href={iconName.value}></use>
        </svg>
      );
    };
  },
});
