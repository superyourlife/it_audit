<template>
  <div>
    <kui-popover
      placement="bottom"
      :append-to-body="false"
      trigger="click"
      width="370"
      @show="showPopover"
    >
      <div class="message-push">
        <div class="message-header">
          <kui-tabs v-model="selectedPane">
            <kui-tab-pane
              v-for="item in panes"
              :key="item.name"
              :name="item.name"
              :label="`${item.label} ( ${state.messageCount} 条)`"
            ></kui-tab-pane>
          </kui-tabs>
        </div>
        <div class="message-content">
          <div v-if="state.messageList.length">
            <kui-scrollbar max-height="400px">
              <div
                v-for="(item, index) in state.messageList"
                :key="`message_item_${index}`"
                class="message-item"
              >
                <div class="message-type">
                  <kui-avatar>流程中心</kui-avatar>
                </div>
                <div style="width: calc(100% - 24px); cursor: pointer" @click="handleClickContent">
                  <div class="item-header">
                    <span style="color: #333333; font-weight: bold">{{ item.backlogTitle }}</span>
                    <span style="font-size: 12px; color: #8e9095">{{
                      formatTime(item.createTime)
                    }}</span>
                  </div>
                  <p class="item-content">{{ item.backlogContent }}</p>
                  <div class="item-from">
                    <span>来自于:<b>{{ item.creator }}</b></span>
                  </div>
                </div>
              </div>
            </kui-scrollbar>
          </div>
          <kui-empty v-else class="empty" image />
        </div>
      </div>
      <template #reference>
        <div class="message-footer">
          <kui-icon><Bell /></kui-icon>
          <div
            v-if="!state.haveRead"
            :class="[state.messageCount !== 0 ? 'countClass' : 'readClass']"
          >
            <div class="bell-num">{{
              state.messageCount > 99 ? "99+" : state.messageCount !== 0 ? state.messageCount : ""
            }}</div>
          </div>
        </div>
      </template>
    </kui-popover>
  </div>
</template>
<script setup lang="ts" name="MessagePush">
  import { getCurrentInstance, onMounted, reactive, onBeforeUnmount } from "vue";
  import { Bell } from "@szkingdom.koca/icons-vue";
  import { emitter } from "@szkingdom.koca/template/utils/http/sockjs";
  import { useAppStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import "@szkingdom.koca/template/utils/ColorGenerator";
  import { useGo, usePagePath } from "@szkingdom.koca/template/hooks";

  interface MessageType {
    backlogCode: string;
    userNo: string;
    bizType: string;
    backlogTitle: string;
    backlogUrl: string;
    backlogStatus: string;
    createTime: string;
    completeTime: string;
    creator: string;
    backlogContent: string;
    backlogLevel: string;
  }

  interface StateType {
    haveRead: boolean;
    messageCount: number;
    messageList: Array<MessageType>;
  }

  const appStore = useAppStoreWithOut();
  const { proxy } = getCurrentInstance();
  const go = useGo();

  const state: StateType = reactive({
    haveRead: false,
    messageCount: 0,
    messageList: [],
  });
  const panes = [
    {
      name: "unfinished",
      label: "待办",
      icon: "kui-icon-unfinished",
    },
  ];

  const selectedPane = ref("unfinished");

  const showPopover = () => {
    state.haveRead = true;
  };
  const formatTime = (time) => {
    const dateList = time.split(" ");
    const year = dateList[0].substr(0, 4);
    const moths = dateList[0].substr(4, 2);
    const date = dateList[0].substr(6, 2);
    const hh = dateList[1].substr(0, 2);
    const mm = dateList[1].substr(2, 2);
    const ss = dateList[1].substr(4, 2);
    return year + "-" + moths + "-" + date + " " + hh + ":" + mm + ":" + ss;
  };

  const queryMessage = async () => {
    const { data } = await proxy?.$http.post(
      `${appStore.getApiPrefix.BACKLOG_URL_PREFIX}api/backlog-list`,
      {
        backlogStatus: "0",
      },
    );

    state.messageCount = data.length;
    state.messageList = data;
  };

  const handleClickContent = () => {
    go(usePagePath().MESSAGE_PAGE);
  };
  const onBacklogReceived = (res) => {
    state.messageCount = res.length;
    state.messageList = res;
    state.haveRead = false;
  };

  onMounted(() => {
    queryMessage();
    emitter.on("backlog_received", onBacklogReceived);
  });
  onBeforeUnmount(() => {
    emitter.off("backlog_received", onBacklogReceived);
  });
</script>
<style lang="scss" scoped>
  .message-footer {
    position: relative;
    .countClass {
      position: absolute;
      top: 6px;
      left: 28px;
      min-width: 13px;
      height: 12px;
      line-height: 12px;
      padding: 0 1px 0 1px;
      background-color: #f56c6c;
      color: #fff;
      border-radius: 6px;
    }
    .bell-num {
      font-size: 12px;
      transform: scale(0.75);
      margin-left: 0;
      text-align: center;
    }
  }
  .message-push {
    width: 350px;
    .message-header {
      ul li {
        margin: 15px 15px 0px 6px;
        box-sizing: border-box;
        font-weight: 700;
        font-size: 12px;
        cursor: pointer;
        span {
          margin-left: 10px;
          &:last-child {
            margin-left: 0px;
          }
        }
      }
    }
    :deep(.kui-empty) {
      padding-top: 10px;
    }
    .clearfix::after {
      content: "";
      display: block;
      clear: both;
    }
    .message-content {
      border-radius: 8px;
      border: 1px solid #d9d9d9;
      .message-item {
        display: flex;
        padding: 10px;
        justify-content: center;
        border-block-end: 1px solid rgba(5, 5, 5, 0.06);
      }
      .message-type{
        display: flex;
        align-items: center;
        vertical-align: middle;
        padding: 0 10px;
      }
      .item-prefix {
        width: 20px;
        height: 20px;
        font-size: 12px;
        font-weight: bold;
        text-align: center;
        line-height: 21px;
        margin: 5px 5px 0 -5px;
        border-radius: 50%;
        color: #ffffff;
      }
      .item-header {
        display: flex;
        justify-content: space-between;
        padding: 5px 0 5px 0;
        span {
          white-space: wrap;
        }
      }
      .item-content {
        color: #111111;
        white-space: normal;
        display: flex;
      }
      .item-from{
        margin-top: 8px;
        text-align: right;
        color: rgb(142, 144, 149);
      }
      .more-btn {
        text-align: center;
        height: 30px;
        line-height: 30px;
        color: #00abee;
        cursor: pointer;
        &::after {
          content: "...";
        }
      }
    }
  }
</style>
