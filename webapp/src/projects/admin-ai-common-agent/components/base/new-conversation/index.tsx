import { defineComponent } from "vue";
import NewConversationIcon from "@/projects/admin-ai-common-agent/images/new-conversation.svg";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";

export default defineComponent({
  name: "NewConversation",
  setup() {
    const conversationStore = useConversationStoreWithOut();
    const handleNewConversation = () => {
      conversationStore.startNewConversation();
    };

    return () => (
      <img
        src={NewConversationIcon}
        class="w-4 h-4 cursor-pointer transition-all duration-200 hover:opacity-80 hover:brightness-110"
        onClick={handleNewConversation}
      />
    );
  },
});
