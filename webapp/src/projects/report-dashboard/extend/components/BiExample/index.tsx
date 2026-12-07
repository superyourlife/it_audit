import { defineComponent } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { useBiProvider } from "/@/projects/report-dashboard/utils/useBiProvider";

export default defineComponent({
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
  setup(props, { emit, expose }) {
    const { t } = useI18n();
    const { data } = useBiProvider(
      props,
      { emit, expose },
      {
        showLoading: false,
      },
    );

    return () => {
      return (
        <div
          class="bi-example"
          style={{
            height: `${props.height}px`,
            width: `${props.width}px`,
          }}
        >
          {t("reportDashboard.componentsList.labels.exampleComponent")} {props.config.exampleText}
        </div>
      );
    };
  },
});
