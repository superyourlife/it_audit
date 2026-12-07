import { defineComponent } from "vue";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "Pagi",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const currentPage = ref(1);
    const { t } = useI18n();
    return () => {
      const { item } = props;
      const config = item.config;
      return (
        <div class="pagi">
          {config.first && <i class="kui-icon-d-arrow-left" />}
          {config.pre && <i class="kui-icon-arrow-left" style="margin-right: 2px;" />}
          {config.jumper ? (
            <kui-input v-model={currentPage.value} size="small" width="50" disabled></kui-input>
          ) : (
            <span>1</span>
          )}
          /<span>5</span>
          {config.next && <i class="kui-icon-arrow-right" style="margin-left: 2px;" />}
          {config.last && <i class="kui-icon-d-arrow-right" />}
          {config.total && (
            <span style="margin-left: 2px">100{t("menu.toolbar.pagiConfig.unit")}</span>
          )}
        </div>
      );
    };
  },
});
