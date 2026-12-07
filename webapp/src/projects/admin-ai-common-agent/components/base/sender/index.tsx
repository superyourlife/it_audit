import { defineComponent, onUnmounted } from "vue";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { ElMessageBox } from "element-plus";
import { INTERNAL_COMPONENT_TYPE } from "@/projects/admin-ai-common-agent/types";
import DeepThink from "../deep-think";
import ModelSelector from "../model-selector";
import PREFIX_MAP from "@/projects/admin-ai-common-agent/extends/sender-prefix/map";
import HEADER_MAP from "@/projects/admin-ai-common-agent/extends/sender-header/map";
import { SenderEventTypes } from "./types";
import { INSTANCE_ID_CONTEXT } from "@/projects/admin-ai-common-agent/hooks/useAgent";
import { getBus } from "@/projects/admin-ai-common-agent/utils";
import "./index.scss";

export default defineComponent({
  name: "Sender",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const instanceId = inject(INSTANCE_ID_CONTEXT);

    const senderRef = ref();
    const customTagsArr = ref<any[]>([
      {
        dialogTitle: "任务类型",
        prefix: "/",
        tagList: [
          { id: "1", name: "创建开发任务" },
          { id: "2", name: "创建测试任务" },
          { id: "3", name: "创建发布任务" },
        ],
      },
    ]);
    const bus = getBus(instanceId as string);

    const handleSubmit = (value: any) => {
      const { text } = value || senderRef.value?.getModelValue() || {};
      const { provider, key } = agentStore.currentAgentInfo;
      conversationStore.runConversation({ text, provider, key });

      senderRef.value?.clear();
    };

    const handleSetText = (key: string) => {
      const { text } = senderRef.value?.getModelValue() || {};

      if (text) {
        // 提醒是否覆盖当前输入
        ElMessageBox.confirm("是否覆盖当前输入", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }).then(() => {
          senderRef.value?.clear();
          // FIXME: 组件内部实现有问题，需要等待组件内部实现更新后才能设置文本
          setTimeout(() => {
            senderRef.value?.setText(key);
          }, 100);
        });
      } else {
        senderRef.value?.setText(key);
      }
    };

    const handleSetHtml = (html: string) => {
      senderRef.value?.setHtml(html);
    };

    const handleSetTagInfo = (tagsInfo: Record<string, any>) => {
      customTagsArr.value.push(tagsInfo);
    };

    const handleStartConversation = (value: any) => {
      handleSubmit(value);
    };

    const listenEvent = () => {
      if (!bus) return;
      bus.on(SenderEventTypes.SET_TEXT, handleSetText);
      bus.on(SenderEventTypes.SET_HTML, handleSetHtml);
      bus.on(SenderEventTypes.SET_TAG_INFO, handleSetTagInfo);
      bus.on(SenderEventTypes.START_CONVERSATION, handleStartConversation);
    };

    const handleShowAtDialog = (value: any) => {
      if (!bus) return;
      bus.emit(SenderEventTypes.SHOW_AT_DIALOG, value);
    };

    onMounted(() => {
      listenEvent();
    });

    onUnmounted(() => {
      if (!bus) return;
      bus.off(SenderEventTypes.SET_TEXT, handleSetText);
      bus.off(SenderEventTypes.SET_HTML, handleSetHtml);
      bus.off(SenderEventTypes.SET_TAG_INFO, handleSetTagInfo);
      bus.off(SenderEventTypes.START_CONVERSATION, handleStartConversation);
    });

    return () => {
      const loading = conversationStore.loading;
      const showDeepThink =
        agentStore.getMetaByType(INTERNAL_COMPONENT_TYPE.deepThink)?.enabled || false;
      const showModelSelector =
        agentStore.getMetaByType(INTERNAL_COMPONENT_TYPE.modelSelector)?.enabled || false;

      return (
        <editor-sender
          ref={senderRef}
          variant="updown"
          submitType="shiftEnter"
          autoFocus
          loading={loading}
          disabled={loading}
          placeholder="来说点什么吧...(Enter = 换行，Shift + Enter 提交)"
          custom-trigger={customTagsArr.value}
          customStyle={{
            minHeight: "45px",
            maxHeight: "65px",
          }}
          onShowAtDialog={handleShowAtDialog}
          onSubmit={handleSubmit}
        >
          {{
            header: () => {
              const renderResult = Object.values(HEADER_MAP).map((HeaderRender) => {
                // @ts-ignore
                return <HeaderRender />;
              });
              const filterMethod = (item: any) => {
                return item !== null && item?.children;
              };

              return renderResult.filter(filterMethod)?.length > 0 ? (
                <div class="flex items-center gap-2 flex-wrap p-2">{renderResult}</div>
              ) : null;
            },
            prefix: () => {
              return (
                <div style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap">
                  {showDeepThink && <DeepThink />}
                  {showModelSelector && <ModelSelector />}
                  {Object.values(PREFIX_MAP).map((PrefixRender) => {
                    // @ts-ignore
                    return <PrefixRender />;
                  })}
                </div>
              );
            },
          }}
        </editor-sender>
      );
    };
  },
});
