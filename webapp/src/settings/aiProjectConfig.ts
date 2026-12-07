import type { ProjectConfig } from "@szkingdom.koca/template/types/config";

const setting: ProjectConfig = {
  layoutSlots: {
    rightSider: () =>
      import("/@/projects/admin-ai-common-agent/components/resizable-sider/index.tsx"),
  },
};

export default setting;
