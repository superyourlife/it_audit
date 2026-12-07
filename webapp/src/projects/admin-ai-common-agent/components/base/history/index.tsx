import { defineComponent, ref, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete } from "@element-plus/icons-vue";
import HistoryIcon from "@/projects/admin-ai-common-agent/images/history.svg";
import {
  getAgentHistory,
  deleteAgentHistory,
  getAgentHistoryMessages,
} from "@/projects/admin-ai-common-agent/api";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { formatTime } from "@/projects/admin-ai-common-agent/utils/time";
import "./index.scss";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { processThinkTag } from "@/projects/admin-ai-common-agent/utils";

/**
 * 历史记录项接口
 */
interface HistoryItem {
  runId: string;
  name: string;
  createdAt: string;
  updatedAt: string;
}

/**
 * 历史记录组件
 */
export default defineComponent({
  name: "History",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const drawerVisible = ref(false);
    const historyList = ref<HistoryItem[]>([]);
    const loading = ref(false);
    const lastId = ref<string>("");
    const hasMore = ref(true);
    const pageNo = ref(1);
    const isLoadingMessages = ref(false);

    const provider = computed(() => agentStore.extractAgentProviderAndKey().provider);
    const agentKey = computed(() => agentStore.extractAgentProviderAndKey().key);

    /**
     * 获取历史记录列表
     * @param isNextPage 是否为加载下一页
     */
    const fetchHistoryList = async (isNextPage = false) => {
      if (!provider.value || !agentKey.value) {
        return;
      }

      try {
        loading.value = true;
        pageNo.value = isNextPage ? pageNo.value + 1 : 1;

        const requestParams = {
          provider: provider.value,
          key: agentKey.value,
          limit: 10,
          lastId: isNextPage && lastId.value ? lastId.value : "",
          pageNo: pageNo.value,
        };

        const response = await getAgentHistory(requestParams);
        const data = response?.data?.data || [];

        if (isNextPage) {
          // 追加下一页数据
          historyList.value = [...historyList.value, ...data];
        } else {
          // 重置为第一页数据
          historyList.value = data;
        }

        // 更新lastId和hasMore
        if (data.length > 0) {
          lastId.value = data[data.length - 1].runId;
        }

        hasMore.value = response?.data?.hasMore;
      } catch (error) {
        pageNo.value = isNextPage ? pageNo.value - 1 : 1;
      } finally {
        loading.value = false;
      }
    };

    /**
     * 打开抽屉
     */
    const openDrawer = () => {
      drawerVisible.value = true;
      // 重置分页状态
      lastId.value = "";
      hasMore.value = true;
      fetchHistoryList(false);
    };

    /**
     * 关闭抽屉
     */
    const closeDrawer = () => {
      drawerVisible.value = false;
    };

    /**
     * 加载更多
     */
    const handleLoadMore = () => {
      if (hasMore.value && lastId.value && !loading.value) {
        fetchHistoryList(true);
      }
    };

    /**
     * 删除历史记录
     * @param runId 历史记录ID
     * @param event 事件对象
     */
    const handleDelete = async (runId: string, event: Event) => {
      event.stopPropagation(); // 阻止事件冒泡

      try {
        await ElMessageBox.confirm("确定要删除这条历史记录吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });

        await deleteAgentHistory({
          provider: provider.value,
          key: agentKey.value,
          runId,
        });

        // 从当前列表中移除
        const listIndex = historyList.value.findIndex((item) => item.runId === runId);
        if (listIndex >= 0) {
          historyList.value.splice(listIndex, 1);
        }

        ElMessage.success("删除成功");

        // 如果当前列表为空，重新获取第一页
        if (historyList.value.length === 0) {
          lastId.value = "";
          hasMore.value = true;
          fetchHistoryList(false);
        }
      } catch (error: any) {
        if (error !== "cancel") {
          console.error("删除历史记录失败:", error);
          ElMessage.error("删除失败");
        }
      }
    };

    const normalizeMessages = (messages: any[]) => {
      return messages.map((message) => {
        if (message.role === "user") {
          return conversationStore.buildUserMessage(message.message, {
            createdAt: formatTime(message.createdAt),
            rating: message.rating,
          });
        } else {
          return conversationStore.buildAssistantMessage(processThinkTag(message.message), {
            id: message.messageId,
            createdAt: formatTime(message.createdAt),
            rating: message.rating,
            result: {
              docs: message.resources || [],
            },
          });
        }
      });
    };
    /**
     * 点击历史记录项
     */
    const handleItemClick = async (item: HistoryItem) => {
      if (isLoadingMessages.value) {
        return;
      }

      try {
        isLoadingMessages.value = true;
        const response = await getAgentHistoryMessages({
          provider: provider.value,
          key: agentKey.value,
          runId: item.runId,
        });
        const data = response?.data || [];
        conversationStore.setMessages(normalizeMessages(data));
        conversationStore.setRunId(item.runId);
        // 获取最后一条Assistant消息的messageId作为父消息id
        const lastMessage = data.reverse().find((message) => message.role === "assistant");
        if (lastMessage) {
          conversationStore.setParentMessageId(lastMessage.messageId);
        }
        closeDrawer();
      } catch (error) {
      } finally {
        isLoadingMessages.value = false;
      }
    };

    return () => {
      return (
        <div class="history-component">
          <img
            src={HistoryIcon}
            class="w-4 h-4 cursor-pointer transition-all duration-200 hover:opacity-80 hover:brightness-110"
            onClick={openDrawer}
          />

          {/* 历史记录抽屉 */}
          <el-drawer
            v-model={drawerVisible.value}
            title="聊天记录"
            direction="rtl"
            size="400px"
            class="history-drawer"
            onClose={closeDrawer}
          >
            <div class="history-drawer-content">
              {/* 历史记录列表 */}
              {loading.value && historyList.value.length === 0 ? (
                <div class="history-loading">加载中...</div>
              ) : historyList.value.length === 0 ? (
                <el-empty description="暂无历史记录" />
              ) : (
                <div class="history-list">
                  {historyList.value.map((item) => (
                    <div
                      key={item.runId}
                      class="history-item"
                      onClick={() => handleItemClick(item)}
                    >
                      <div class="history-item-content">
                        <div class="history-item-name">{item.name || "未命名对话"}</div>
                        <div class="history-item-time">{formatTime(item.createdAt)}</div>
                      </div>
                      <div class="history-item-actions">
                        <el-button
                          type="danger"
                          text
                          size="small"
                          onClick={(e: Event) => handleDelete(item.runId, e)}
                        >
                          <el-icon>
                            <Delete />
                          </el-icon>
                        </el-button>
                      </div>
                    </div>
                  ))}
                </div>
              )}

              {/* 加载更多按钮 */}
              {historyList.value.length > 0 && hasMore.value && (
                <div class="history-load-more">
                  <el-button
                    loading={loading.value}
                    disabled={loading.value}
                    size="small"
                    onClick={handleLoadMore}
                  >
                    {loading.value ? "加载中..." : "加载更多"}
                  </el-button>
                </div>
              )}
            </div>
          </el-drawer>
        </div>
      );
    };
  },
});
