import { defineComponent } from "vue";
import viewsMap from "./views/map";
import { useAgent } from "../../hooks/useAgent";
import "./index.scss";

export default defineComponent({
  name: "ChatMain",
  setup() {
    const DefaultView = viewsMap.default;

    useAgent();
    return () => {
      return <DefaultView />;
    };
  },
});
