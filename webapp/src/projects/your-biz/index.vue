<template>
  <div class="w-full h-[600px]">
    <button @click="handleClick">点击</button>
    <MessageList />
    <Sender />
  </div>
</template>

<script setup lang="ts">
import { useAgent } from '../admin-ai-common-agent/hooks/useAgent';
import { getBus } from '../admin-ai-common-agent/utils';
import Sender from '../admin-ai-common-agent/components/base/sender/index'
import MessageList from '../admin-ai-common-agent/components/base/message-list/index'
import { useAgentStoreWithOut } from '../admin-ai-common-agent/store/agent';

useAgent('other-app');
const agentStore = useAgentStoreWithOut();
agentStore?.selectAgent('kllpKnowledge', '456');
const agentShow = ref(true);
const bus = getBus('other-app');

const handleClick = () => {
  agentShow.value = !agentShow.value;

  setTimeout(() => {
    // if (!bus) return;
    bus.emit('SET_TEXT', '你好');
  }, 1000);
};
</script>
