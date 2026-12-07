import type { ProjectConfig } from "@szkingdom.koca/template/types/config";
import defaultProjectSetting from "@szkingdom.koca/template/settings/projectSetting";
import {
  HeaderToolEnum,
  LayoutEnum,
  MenuModeEnum,
  ThemeEnum,
  TriggerEnum,
} from "@szkingdom.koca/template/enums";

const setting: ProjectConfig = {
  ...defaultProjectSetting,
  showLogo: true,
  showSettingButton: false,
  headerSetting: {
    ...defaultProjectSetting.headerSetting,
    bgColor: "#ffffff",
    fixed: true,
    show: true,
    theme: ThemeEnum.LIGHT,
  },
  menuSetting: {
    ...defaultProjectSetting.menuSetting,
    fixed: true,
    collapsed: false,
    canDrag: false,
    show: true,
    hidden: false,
    split: false,
    menuWidth: 220,
    mode: MenuModeEnum.INLINE,
    type: LayoutEnum.SIDEBAR,
    theme: ThemeEnum.LIGHT,
    topMenuAlign: "start",
    trigger: TriggerEnum.FOOTER,
    aboutus: false,
    accordion: true,
    collapsedShowTitle: false,
  },
  layoutSlots: {
    ...defaultProjectSetting.layoutSlots,
    // 顶栏右侧的功能按钮由 layoutSlots.topbar.tools 决定（见 template 的 getHeaderTools）。
    // headerSetting 中的 showNotice / showDoc / showFullScreen 在当前模板版本不参与渲染，
    // 隐藏某个按钮请在下面的 tools 中移除对应的 HeaderToolEnum。
    topbar: {
      tools: [HeaderToolEnum.SEARCH, HeaderToolEnum.FULLSCREEN, HeaderToolEnum.LOCALE],
    },
    rightSider: () =>
      import("/@/projects/admin-ai-common-agent/components/resizable-sider/index.tsx"),
  },
};

export default setting;
