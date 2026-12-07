import { AGENT_STORE, createAgentStore } from "../store/agent";
import { CONVERSATION_STORE, createConversationStore } from "../store/conversation";
import { getCurrentScope } from "vue";
import { registerBus } from "../utils";
import { provideLocal } from "../utils";
import { DEFAULT_INSTANCE_ID } from "../constants";

export const INSTANCE_ID_CONTEXT = Symbol("INSTANCE_ID");
export function useAgent(instanceId: string = DEFAULT_INSTANCE_ID) {
  const scope = getCurrentScope();
  const useAgentStore = createAgentStore(`admin-ai-common-agent-store-${instanceId}`);
  const useConversationStore = createConversationStore(
    `admin-ai-common-conversation-store-${instanceId}`,
  );

  registerBus(instanceId);

  if (scope) {
    provideLocal(AGENT_STORE, useAgentStore);
    provideLocal(CONVERSATION_STORE, useConversationStore);
    provideLocal(INSTANCE_ID_CONTEXT, instanceId);
  }
}
