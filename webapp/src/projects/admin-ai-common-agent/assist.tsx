import { defineComponent, provide } from "vue";
import TriggerIcon from "./components/trigger-icon";
import ResizableDrawer from "./components/resizable-drawer";

import "./assist.scss";

export enum EOpenMode {
  DRAWER = "DRAWER",
  SIDER = "SIDER",
}

export default defineComponent({
  name: "AiAgent",
  setup() {
    const drawerVisible = ref(false);

    provide("AGENT_CONTEXT", {
      drawerVisible,
    });

    return () => (
      <div class="ai-agent">
        <TriggerIcon />
        <ResizableDrawer />
      </div>
    );
  },
});
