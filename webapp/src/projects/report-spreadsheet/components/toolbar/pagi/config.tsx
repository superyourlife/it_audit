import { useI18n } from "@szkingdom.koca/template/hooks";

import { defineComponent } from "vue";

export default defineComponent({
  name: "PagiConfig",
  props: {
    config: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const { t } = useI18n();
    return () => {
      const { config } = props;
      return (
        <div class="pagi-config">
          <div>
            <kui-checkbox
              v-model={config.first}
              label={t("menu.toolbar.pagiConfig.first")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={config.pre}
              label={t("menu.toolbar.pagiConfig.pre")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={config.jumper}
              label={t("menu.toolbar.pagiConfig.jumper")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={config.next}
              label={t("menu.toolbar.pagiConfig.next")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={config.last}
              label={t("menu.toolbar.pagiConfig.last")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={config.total}
              label={t("menu.toolbar.pagiConfig.total")}
              size="small"
            ></kui-checkbox>
          </div>
        </div>
      );
    };
  },
});
