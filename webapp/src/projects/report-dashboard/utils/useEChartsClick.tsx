import { ref, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";

const COMMAND_LINK = "link";
const COMMAND_DRILL = "drill";
const COMMAND_REDIRECT = "redirect";
const COMMAND_DETAIL = "detail";

export function useEChartsClick(config, cb: any) {
  const { t } = useI18n();
  const dropdownRef = ref<any>(null);
  const pos = ref<any>({
    clientX: 0,
    clientY: 0,
  });
  let lastEvent: any = null;

  const dropdownItems = computed(() => {
    const hasControl = Object.keys(config.controls || {}).length > 0;
    const hasDrill = config.drillList?.length > 0;
    const hasRedirect = !!config.redirects?.find((i) => i.value === "chart");
    const hasDetail = !!config.dialog?.enable;
    return [
      hasControl && {
        label: t("reportDashboard.settingsPane.stats.actionLabels.link"),
        value: COMMAND_LINK,
      },
      hasDrill && {
        label: t("reportDashboard.settingsPane.stats.actionLabels.drill"),
        value: COMMAND_DRILL,
      },
      hasRedirect && {
        label: t("reportDashboard.settingsPane.stats.actionLabels.redirect"),
        value: COMMAND_REDIRECT,
      },
      hasDetail && {
        label: t("reportDashboard.settingsPane.stats.actionLabels.detail"),
        value: COMMAND_DETAIL,
      },
    ].filter(Boolean);
  });

  const handleChartClick = (e) => {
    if (Object.prototype.toString.call(e).indexOf("PointerEvent") > -1) {
      // 原来这里使用clientX 但是由于KuiGridLayout布局采用transform
      // transform 会创建新的定位上下文，让 position: fixed 表现得像 absolute，不再相对于视口，而是相对于最近的 transform 容器定位。
      pos.value.clientX = e.offsetX + 6;
      pos.value.clientY = e.offsetY + 36;
      return;
    }
    if (!dropdownItems.value.length) {
      return;
    }
    // 如果有多个选项，展示下拉菜单
    if (dropdownItems.value.length > 1) {
      dropdownRef.value.handleOpen();
      lastEvent = e;
      return;
    }
    const eventName = dropdownItems.value[0]?.value;
    handleClickDropdown(eventName, e);
  };

  const handleClickDropdown = (command, e) => {
    e = e || lastEvent;
    if (command === COMMAND_DRILL) {
      cb?.dispatchDrill(e);
    } else if (command === COMMAND_LINK) {
      cb?.dispatchConnect(e);
    } else if (command === COMMAND_REDIRECT) {
      cb?.dispatchRedirect(e);
    } else if (command === COMMAND_DETAIL) {
      cb?.dispatchDetail(e);
    }
  };

  const renderDropdown = () => {
    return (
      <kui-dropdown
        ref={dropdownRef}
        trigger={"contextmenu"}
        labelKey={"label"}
        valueKey={"value"}
        items={dropdownItems.value}
        style="position: absolute"
        teleported={true}
        onCommand={(command) => handleClickDropdown(command, null)}
      >
        <span
          style={{
            position: "fixed",
            left: `${pos.value.clientX}px`,
            top: `${pos.value.clientY}px`,
          }}
        ></span>
      </kui-dropdown>
    );
  };

  return {
    handleChartClick,
    renderDropdown,
  };
}
