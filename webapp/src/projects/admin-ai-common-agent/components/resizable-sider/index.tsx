import { defineComponent } from "vue";
import logoImg from "../../images/lightlogo.svg";
import rivetDarkImg from "../../images/rivet-dark.svg";
import { EOpenMode } from "../../assist";
import { useAppStoreWithOut } from "@szkingdom.koca/template/store";
import { globalBus } from "../../utils";
import AgentMain from "../agent-main";
import config from "../../config";

import "./styles.scss";

export default defineComponent({
  name: "ResizableSider",
  setup() {
    // 获取环境变量中的抽屉配置
    const THEME = config.theme;

    const appStore = useAppStoreWithOut();

    const setOpenMode = () => {
      localStorage.setItem("AI_ASSIST_OPEN_MODE", EOpenMode.DRAWER);

      globalBus.emit("drawer-open", appStore.getRightSider?.width);
      close();
    };

    const close = () => {
      appStore.updateRightSiderWidth(0);
    };

    return () => (
      <div
        class={`ai-agent-sider visible ${THEME}`}
        style={{
          width: "100%",
          height: "100%",
        }}
      >
        {/* 抽屉内容 */}
        <div class="drawer-content">
          <div class="drawer-header">
            <h3>
              <img src={logoImg} alt="" />
              {config.title}
            </h3>
            <div class="btns">
              <img src={rivetDarkImg} alt="" onClick={() => setOpenMode()} />
              <div class="close-button" onClick={close}>
                ×
              </div>
            </div>
          </div>
          <div class="drawer-body">
            <AgentMain />
          </div>
        </div>
      </div>
    );
  },
});
