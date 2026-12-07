import { Plus, Menu, Integral } from "@szkingdom.koca/icons-vue";
import { defineComponent, ref } from "vue";
import RangePanel from "./range-panel";
import SubjectPanel from "./subject-panel";
import { useUniver, useUniverAPI } from "/@/projects/report-spreadsheet/hooks/use-univer";
import { useProvideSettingContext } from "./context";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

enum SettingPanelTab {
  RANGE = "range",
  SUBJECT = "subject",
}

export default defineComponent({
  name: "SettingPanel",
  setup(_, { slots }) {
    const univerAPI = useUniverAPI();
    const univer = useUniver();
    const { t } = useI18n();

    const title = ref("");
    const activeTab = ref("range");
    const subjectPanelRef = ref();
    const { selectionsInfo, isSelecting } = useProvideSettingContext({ univerAPI, univer });

    const togglePanel = (val) => {
      activeTab.value = val;
      updateTitle(val, selectionsInfo.value?.title);
    };

    const updateTitle = (tab, newTitle) => {
      if (tab === SettingPanelTab.SUBJECT) {
        title.value = t("attr.dataSubject.label");
        return;
      }

      title.value = newTitle;
    };

    watch(
      () => selectionsInfo.value,
      (val) => {
        updateTitle(activeTab.value, val?.title);
      },
    );

    onMounted(() => {
      togglePanel(SettingPanelTab.SUBJECT);
    });

    const renderRangePanel = () => {
      if (activeTab.value !== SettingPanelTab.RANGE) return;

      return isSelecting.value ? (
        <div class="content">
          <header>
            <div class="title">
              <kui-icon size={12}>
                <Integral />
              </kui-icon>
              {title.value}
            </div>
          </header>
          <main>
            <RangePanel />
          </main>
        </div>
      ) : (
        <div class="not-select">{t("attr.noSelect")}</div>
      );
    };

    const renderSubjectPanel = () => {
      return (
        activeTab.value === SettingPanelTab.SUBJECT && (
          <div class="content">
            <header>
              <div class="title">
                <kui-icon size={12}>
                  <Integral />
                </kui-icon>
                {title.value}
              </div>
              <kui-icon class="add-icon" size={12} onClick={() => subjectPanelRef.value?.add()}>
                <Plus />
              </kui-icon>
            </header>
            <main>
              <SubjectPanel ref={subjectPanelRef} />
            </main>
          </div>
        )
      );
    };

    return () => {
      return (
        <div class="setting-pane">
          <div class="bar">
            <div class="top-icon">{slots.barIcon?.()}</div>
            <kui-icon
              class={["nav-icon", activeTab.value === SettingPanelTab.RANGE ? "is-active" : ""]}
              onClick={() => togglePanel(SettingPanelTab.RANGE)}
            >
              <Menu />
            </kui-icon>
            <kui-icon
              class={["nav-icon", activeTab.value === SettingPanelTab.SUBJECT ? "is-active" : ""]}
              onClick={() => togglePanel(SettingPanelTab.SUBJECT)}
            >
              <Integral />
            </kui-icon>
          </div>

          {renderRangePanel()}
          {renderSubjectPanel()}
        </div>
      );
    };
  },
});
