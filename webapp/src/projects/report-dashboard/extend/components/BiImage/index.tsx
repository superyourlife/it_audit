import { defineComponent, computed } from "vue";
import { getUrl } from "/@/projects/report-dashboard/utils";

export default defineComponent({
  name: "BiImage",
  props: {
    isDesign: {
      type: Boolean,
      default: false,
    },
    config: {
      type: Object,
      default: () => ({}),
    },
    id: {
      type: String,
      default: "",
    },
    width: {
      type: Number,
      default: 0,
    },
    height: {
      type: Number,
      default: 0,
    },
  },
  setup(props) {
    const src = computed(() => {
      return getUrl(props.config.img) || getUrl("static:border4.png");
    });

    return () => {
      return (
        <img
          class="bi-image"
          draggable="false"
          src={src.value}
          style={{ height: `${props.height}px`, width: `${props.width}px`, userDrag: "none" }}
        />
      );
    };
  },
});
