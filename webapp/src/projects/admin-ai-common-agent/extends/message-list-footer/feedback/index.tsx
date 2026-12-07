import { defineComponent } from "vue";
import GoodIcon from "./good";
import BadIcon from "./bad";

import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";
import { feedbackAgent } from "@/projects/admin-ai-common-agent/api";
import { ElMessage } from "element-plus";
import { FeedbackRating } from "@/projects/admin-ai-common-agent/components/base/message-list/types";

export default defineComponent({
  name: "Feedback",
  props: ["message"],
  setup(props) {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const message = computed(() => conversationStore.findMessageById(props.message.id));

    const handleFeedback = async (item: any, rating: FeedbackRating) => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();

      if (item.rating === rating) {
        rating = FeedbackRating.UNSET;
      }

      try {
        await feedbackAgent({
          provider,
          key,
          runId: conversationStore.runId,
          messageId: item.id,
          rating,
        });
        if (message.value) {
          message.value.rating = rating;
        }
        ElMessage.success("反馈成功");
      } catch (error) {}
    };

    return () => {
      if (props.message.role !== "assistant") return null;
      const selectedGood = props.message.rating === FeedbackRating.GOOD;
      const selectedBad = props.message.rating === FeedbackRating.BAD;

      return (
        <>
          <el-tooltip content="答的不错" placement="top" effect="light">
            <el-button
              size="small"
              circle
              onClick={() => handleFeedback(props.message, FeedbackRating.GOOD)}
            >
              <GoodIcon selected={selectedGood} />
            </el-button>
          </el-tooltip>
          <el-tooltip content="答的不好" placement="top" effect="light">
            <el-button
              size="small"
              circle
              onClick={() => handleFeedback(props.message, FeedbackRating.BAD)}
            >
              <BadIcon selected={selectedBad} />
            </el-button>
          </el-tooltip>
        </>
      );
    };
  },
});
