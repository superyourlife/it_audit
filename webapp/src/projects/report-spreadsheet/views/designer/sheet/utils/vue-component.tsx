import { defineComponent, ref } from "vue";
import { connect, disconnect } from "../teleport";

export function teleportVueComponent(Component, reportId, props?) {
  return defineComponent({
    name: "TeleportedComponent",
    props,
    setup(props, { attrs }) {
      const elRef = ref();
      const instance = getCurrentInstance()!;

      onMounted(() => {
        connect(instance.uid, Component, elRef.value!, { ...props, ...attrs }, reportId);
      });

      onUnmounted(() => {
        disconnect(instance.uid, reportId);
      });
      return () => <div ref={elRef}></div>;
    },
  });
}
