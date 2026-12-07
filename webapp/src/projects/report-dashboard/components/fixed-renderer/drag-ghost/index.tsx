import { defineComponent, watch, computed } from "vue";
import "./index.scss";
import { realSizeToScaleSize } from "../sketch-ruler/utils";

export default defineComponent({
  name: "DragGhost",
  props: {
    pos: {
      type: Object,
      default: () => ({}),
    },
    dragTarget: {
      type: Object,
      default: null,
    },
    renderLocateLine: {
      type: Function,
      default: () => {},
    },
    parentState: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    watch([() => props.pos, () => props.dragTarget], () => {
      if (props.dragTarget) {
        props.renderLocateLine(true);
      } else {
        props.renderLocateLine(false);
      }
    });

    const scale = computed(() => props.parentState?.scale ?? 1);

    const rawSize = computed(() => {
      let widthPx = 360;
      let heightPx = 360;
      const t = props.dragTarget || {};
      if (t?.fixedRect && (t.fixedRect.w || t.fixedRect.h)) {
        if (t.fixedRect.w) widthPx = t.fixedRect.w;
        if (t.fixedRect.h) heightPx = t.fixedRect.h + 30; // 与新增节点逻辑对齐
      } else if (t?.rect && (t.rect.w || t.rect.h)) {
        const htoPx = (h: number) => 40 * h - 10;
        if (t.rect.w) widthPx = htoPx(t.rect.w);
        if (t.rect.h) heightPx = htoPx(t.rect.h) + 30; // 与新增节点逻辑对齐
      }
      return { widthPx, heightPx };
    });

    const scaledSize = computed(() => ({
      width: realSizeToScaleSize(rawSize.value.widthPx, scale.value),
      height: realSizeToScaleSize(rawSize.value.heightPx, scale.value),
    }));

    const ghostStyle = computed(() => ({
      left: `${props.pos.x}px`,
      top: `${props.pos.y}px`,
      width: `${scaledSize.value.width}px`,
      height: `${scaledSize.value.height}px`,
    }));

    return () => {
      if (!props.dragTarget) {
        return null;
      }
      return (
        <div class="bi-absolute-dragghost" style={ghostStyle.value}>
          {props.dragTarget.label || ""}
        </div>
      );
    };
  },
});
