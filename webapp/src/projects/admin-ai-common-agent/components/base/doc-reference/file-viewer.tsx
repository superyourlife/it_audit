import { defineComponent } from "vue";
import { downloadAgentFile } from "@/projects/admin-ai-common-agent/api";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import MdViewer from "./md-viewer";
import PdfViewer from "./pdf-viewer";

export default defineComponent({
  name: "FileViewer",
  props: {
    modelValue: {
      type: Boolean,
      default: false,
    },
    config: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const agentStore = useAgentStoreWithOut();

    const viewConfig = ref<Record<string, any>>();
    const viewLoading = ref(false);
    const dialogVisible = computed({
      get: () => props.modelValue,
      set: (value) => emit("update:modelValue", value),
    });
    const provider = computed(() => agentStore.extractAgentProviderAndKey().provider);
    const agentKey = computed(() => agentStore.extractAgentProviderAndKey().key);

    function getFilenameFromContentDisposition(contentDisposition: string) {
      if (!contentDisposition) return null;

      // 正则匹配 filename 和 filename*
      const filenameRegex = /filename\*?=["']?(?:UTF-\d['"]*)?([^;\r\n"']*)["']?/i;
      const matches = contentDisposition.match(filenameRegex);

      if (matches && matches[1]) {
        let filename = matches[1];
        // 处理 URL 编码
        if (filename.includes("%")) filename = decodeURIComponent(filename);

        return filename;
      }

      return null;
    }

    async function getFile() {
      try {
        // 重置预览配置
        viewConfig.value = undefined;
        viewLoading.value = true;
        const res = await downloadAgentFile({
          provider: provider.value,
          key: agentKey.value,
          fileId: props.config.fileCode,
        });

        const data = res.response.data;
        const contentDisposition = getFilenameFromContentDisposition(
          res.response.headers.get("Content-Disposition"),
        );

        // 文件后缀
        const fileExt = contentDisposition?.split(".").pop();
        // 文件名
        const filename = contentDisposition?.split("_")[1];

        if (fileExt === "md") {
          const uint8Array = new Uint8Array(data);
          const text = new TextDecoder("utf-8").decode(uint8Array);
          viewConfig.value = { fileExt, content: text, filename, title: props.config.title };
        } else if (fileExt === "pdf") {
          viewConfig.value = {
            fileExt,
            filename,
            rects: props.config.rects,
            blob: new Blob([data], { type: "application/octet-stream" }),
          };
        }
      } catch (error) {
      } finally {
        viewLoading.value = false;
      }
    }

    watch(
      () => dialogVisible.value,
      async (val) => {
        if (val && props.config) await getFile();
      },
    );

    return () => {
      return (
        <el-dialog v-model={dialogVisible.value} title="文档溯源" append-to-body width="1000px">
          <div v-loading={viewLoading.value} class="h-[500px] overflow-y-auto">
            {viewConfig.value?.fileExt === "md" && <MdViewer config={viewConfig.value} />}
            {viewConfig.value?.fileExt === "pdf" && <PdfViewer config={viewConfig.value} />}
          </div>
        </el-dialog>
      );
    };
  },
});
