import { defineComponent } from "vue";
import { DocumentCopy } from "@element-plus/icons-vue";
import { copyToClip } from "@/projects/admin-ai-common-agent/utils";
import { ElMessage } from "element-plus";

export default defineComponent({
  name: "Copy",
  props: ["message"],
  setup(props) {
    const handleCopy = async (item: any) => {
      try {
        await copyToClip(item.content || "");
        ElMessage.success("复制成功");
      } catch {
        ElMessage.error("复制失败");
      }
    };

    return () => {
      return (
        <el-tooltip content="复制" placement="top" effect="light">
          <el-button
            icon={DocumentCopy}
            size="small"
            circle
            onClick={() => handleCopy(props.message)}
          />
        </el-tooltip>
      );
    };
  },
});
