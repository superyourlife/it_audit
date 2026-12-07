import { defineComponent, ref, watch } from "vue";
import Assist from "./assist";
import { useUserStoreWithOut } from "@szkingdom.koca/template/store";
import { globalBus } from "./utils/bus";
import { AgentEventTypes } from "./constants";

export default defineComponent({
  name: "AiAgentEntry",
  props: {},
  emits: [],
  setup() {
    const userStore = useUserStoreWithOut();

    const isLogin = ref(!!userStore?.userInfo?.userNo);
    const isShow = ref(true);

    watch(
      () => userStore?.userInfo?.userNo,
      (nv) => {
        if (nv) {
          setTimeout(() => {
            isLogin.value = true;
          }, 1000);
        } else {
          isLogin.value = false;
        }
      },
    );

    globalBus.on(AgentEventTypes.AGENT_SHOW_TOGGLE, (value: boolean) => {
      isShow.value = value;
    });

    return () => {
      return isLogin.value && isShow.value && <Assist />;
    };
  },
});
