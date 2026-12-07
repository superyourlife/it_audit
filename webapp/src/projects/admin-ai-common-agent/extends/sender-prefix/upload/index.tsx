import { defineComponent } from "vue";
import { Paperclip } from "@element-plus/icons-vue";
import { SenderEventTypes } from "@/projects/admin-ai-common-agent/components/base/sender/types";
import { INSTANCE_ID_CONTEXT } from "@/projects/admin-ai-common-agent/hooks/useAgent";
import { getBus } from "@/projects/admin-ai-common-agent/utils";

export default defineComponent({
  name: "Upload",
  setup() {
    const instanceId = inject(INSTANCE_ID_CONTEXT);
    const bus = getBus(instanceId as string);
    const handleClick = () => {
      if (!bus) return;
      bus.emit(
        SenderEventTypes.SET_HTML,
        `<img class="img-tag" src="https://cdn.element-plus-x.com/element-plus-x.png" alt="" width="20" height="20" />`,
      );
    };
    return () => (
      <div class="wor cursor-pointer">
        <el-button round plain color="#626aef" size="small" onClick={handleClick}>
          <el-icon>
            <Paperclip />
          </el-icon>
          示例slot
        </el-button>
      </div>
    );
  },
});
