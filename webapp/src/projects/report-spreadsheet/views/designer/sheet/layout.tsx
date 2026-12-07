import SheetCanvas from "./canvas";
import TitlePart from "./title-part";
import { getTeleport } from "./teleport";
import "./layout.scss";

export default defineComponent({
  name: "Sheet",
  setup() {
    const reportId = inject("reportId");
    const TeleportContainer = getTeleport(reportId);
    return () => (
      <div class="sheet-layout">
        <TitlePart />
        <SheetCanvas />
        <TeleportContainer />
      </div>
    );
  },
});
