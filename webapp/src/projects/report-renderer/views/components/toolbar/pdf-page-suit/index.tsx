import { defineComponent } from "vue";
import SvgIcon from "@/projects/report-spreadsheet/components/svg-icon";
import { useToolbarStoreWithOut } from "@/projects/report-renderer/store/modules/Toolbar";
import "./index.scss";
import { useI18n } from "vue-i18n";

export default defineComponent({
  name: "PdfPageSuit",
  setup(props, ctx) {
    const toolbarStore = useToolbarStoreWithOut();
    const { t } = useI18n();

    const scale = computed({
      get() {
        return typeof toolbarStore.pdfPage == "number" ? toolbarStore.pdfPage : 100;
      },
      set(val) {
        toolbarStore.setPdfPage(val);
      },
    });

    const slider = ref(100);

    const handleChange = (val) => {
      scale.value = val;
    };

    return () => {
      return (
        <div class="pdfPageSuit">
          <kui-tooltip
            effect="light"
            v-slots={{
              content() {
                return (
                  <div class="pdf-content">
                    <div class="title">{t("menu.toolbar.origin")}</div>
                    <div class="description">{t("menu.toolbar.originTips")}</div>
                  </div>
                );
              },
            }}
          >
            <div
              class={["btn", toolbarStore.pdfPage == "origin" ? "active" : ""]}
              onClick={() => toolbarStore.setPdfPage("origin")}
            >
              <SvgIcon name="origin"></SvgIcon>
            </div>
          </kui-tooltip>

          <kui-tooltip
            effect="light"
            v-slots={{
              content() {
                return (
                  <div class="pdf-content">
                    <div class="title">{t("menu.toolbar.suitPage")}</div>
                    <div class="description">{t("menu.toolbar.suitPageTips")}</div>
                  </div>
                );
              },
            }}
          >
            <div
              class={["btn", toolbarStore.pdfPage == "suitPage" ? "active" : ""]}
              onClick={() => toolbarStore.setPdfPage("suitPage")}
            >
              <SvgIcon name="suitPage"></SvgIcon>
            </div>
          </kui-tooltip>

          <kui-tooltip
            effect="light"
            v-slots={{
              content() {
                return (
                  <div class="pdf-content">
                    <div class="title">{t("menu.toolbar.suitWidth")}</div>
                    <div class="description">{t("menu.toolbar.suitWidthTips")}</div>
                  </div>
                );
              },
            }}
          >
            <div
              class={["btn", toolbarStore.pdfPage == "suitWidth" ? "active" : ""]}
              onClick={() => toolbarStore.setPdfPage("suitWidth")}
            >
              <SvgIcon name="suitWidth"></SvgIcon>
            </div>
          </kui-tooltip>

          <kui-slider
            v-model={slider.value}
            size="small"
            min={1}
            max={500}
            onChange={handleChange}
          ></kui-slider>
          <kui-number v-model={scale.value} size="small"></kui-number>
        </div>
      );
    };
  },
});
