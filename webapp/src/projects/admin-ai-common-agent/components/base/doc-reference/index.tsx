import { defineComponent } from "vue";
import { ArrowDownBold, ArrowUpBold } from "@element-plus/icons-vue";
import FileViewer from "./file-viewer";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { INTERNAL_COMPONENT_TYPE } from "@/projects/admin-ai-common-agent/types";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";

export default defineComponent({
  name: "DocReference",
  props: ["message"],
  setup(props) {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();

    const showSource = ref(false);
    const showFileViewer = ref(false);
    const fileConfig = ref<Record<string, any>>({});

    const handleShowSource = (value: boolean) => {
      showSource.value = value;
    };
    const handleShowPdfViewer = (doc: any) => {
      try {
        const { source, markers } = doc;
        const fileId = source.split("_")[0];
        const rects = markers.reduce((acc: any, marker: any) => {
          const pageNum = marker[0] + 1;
          if (acc[pageNum]) acc[pageNum].push(marker.slice(1));
          else acc[pageNum] = [marker.slice(1)];
          return acc;
        }, {});
        fileConfig.value = { ...doc, fileCode: fileId, rects };
        showFileViewer.value = true;
      } catch (error) {}
    };
    return () => {
      const isDocReferenceEnabled =
        agentStore.getMetaByType(INTERNAL_COMPONENT_TYPE.messageList)?.supportDocReference || false;
      const isAIMessage = props.message.role === "assistant";
      const isLoading = conversationStore.loading;
      const docs = props.message?.result?.docs || [];

      if (!isAIMessage || isLoading || docs.length === 0) return null;

      return (
        <div class="doc-reference">
          {showSource.value && (
            <div class="bg-[#f5f5f5] dark:bg-[#14212D] text-[#262626] dark:text-[#e4e4e7] text-[12px] py-[12px] px-[6px] rounded-[3px]">
              <span
                class="flex items-center opacity-55 cursor-pointer select-none"
                onClick={() => handleShowSource(false)}
              >
                参考{docs.length}条信息源
                <el-icon class="mx-2">
                  <ArrowDownBold />
                </el-icon>
              </span>
              <div class="flex flex-wrap gap-[6px] mt-[10px]">
                {docs.map((doc, index) => (
                  <div
                    key={index}
                    class="cursor-pointer hover:text-[#007AFF] w-[30px] h-[30px] text-center leading-[30px] text-[12px] rounded-[3px] border border-[#e4e4e7] dark:border-[#262626]"
                    onClick={() => handleShowPdfViewer(doc)}
                  >
                    {index + 1}
                  </div>
                ))}
                {/* <NPagination
                v-model:page="pageIndex"
                class="source-pagi mt-[10px]"
                :display-order="['pages']"
                :page-count="docs.length"
                :show-quick-jump-dropdown="false"
                :show-quick-jumper="false"
                :label="onUpdatePage"
              /> */}
              </div>
            </div>
          )}
          {!showSource.value && (
            <div
              class="bg-[#f5f5f5] dark:bg-[#14212D] text-[#262626] dark:text-[#e4e4e7] rounded-[10px] text-[12px] px-[14px] py-[6px] inline-block cursor-pointer select-none"
              onClick={() => handleShowSource(true)}
            >
              <span class="opacity-55 flex items-center">
                参考{docs.length}条信息源
                <el-icon class="mx-2">
                  <ArrowUpBold />
                </el-icon>
              </span>
            </div>
          )}
          <FileViewer v-model={showFileViewer.value} config={fileConfig.value} />
        </div>
      );
    };
  },
});
