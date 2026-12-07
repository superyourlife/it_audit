import { defineComponent } from "vue";
import { useI18n } from "vue-i18n";
import "./index.scss";
import { useAppStoreWithOut } from "/@/projects/report-renderer/store";

export default defineComponent({
  name: "Pagi",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const appStore = useAppStoreWithOut();
    const { t } = useI18n();

    const handlePre = () => {
      if (appStore.pageNum > 1) {
        appStore.pageChange(appStore.pageNum - 1);
      }
    };

    const handleFirst = () => {
      if (appStore.pageNum >= 1) {
        appStore.pageChange(1);
      }
    };

    const handleNext = () => {
      if (appStore.pageNum < appStore.totalPage) {
        appStore.pageChange(appStore.pageNum + 1);
      }
    };

    const handleLast = () => {
      if (appStore.pageNum <= appStore.totalPage) {
        appStore.pageChange(appStore.totalPage);
      }
    };

    const handleJump = (val) => {
      appStore.pageChange(val);
    };

    return () => {
      const config = props.item?.config;
      return (
        appStore.showPagi && (
          <div class="pagi tool-item">
            {config.first && (
              <i
                class={["kui-icon-d-arrow-left", appStore.pageNum == 1 && "disabled"]}
                onClick={handleFirst}
              />
            )}
            {config.pre && (
              <i
                class={["kui-icon-arrow-left", appStore.pageNum == 1 && "disabled"]}
                style="margin-right: 2px;"
                onClick={handlePre}
              />
            )}
            {config.jumper ? (
              <kui-number
                v-model={appStore.pageNum}
                size="small"
                width="80"
                controls={false}
                min={1}
                max={appStore.totalPage}
                onChange={handleJump}
              ></kui-number>
            ) : (
              <span>{appStore.pageNum}</span>
            )}
            /<span>{appStore.totalPage}</span>
            {config.next && (
              <i
                class={[
                  "kui-icon-arrow-right",
                  appStore.pageNum == appStore.totalPage && "disabled",
                ]}
                style="margin-left: 2px;"
                onClick={handleNext}
              />
            )}
            {config.last && (
              <i
                class={[
                  "kui-icon-d-arrow-right",
                  appStore.pageNum == appStore.totalPage && "disabled",
                ]}
                onClick={handleLast}
              />
            )}
            {config.total && (
              <span style="margin-left: 2px">
                {appStore.total}
                {t("menu.toolbar.pagiConfig.unit")}
              </span>
            )}
          </div>
        )
      );
    };
  },
});
