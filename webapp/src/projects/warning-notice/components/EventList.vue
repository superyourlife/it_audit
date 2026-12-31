<template>
  <p v-if="!events.length" class="empty">暂无记录</p>
  <ol v-else class="events">
    <li v-for="(event, index) in events" :key="index" :class="event.type">
      <div>
        <strong>{{ names[event.type] || event.type }}</strong>
        <span>{{ event.actor || "--" }}</span>
        <time>{{ formatMinute(event.eventTime) }}</time>
        <el-button v-if="event.content" link type="primary" @click="toggle(index)">{{
          opened === index ? "收起" : "查看提交内容"
        }}</el-button>
      </div>
      <p v-if="event.opinion">{{ event.opinion }}</p>
      <feedback-view
        v-if="opened === index && submitted"
        :feedback="submitted.feedback"
        :attachments="submitted.attachments || []"
        :notice-type="noticeType"
        :form="form"
      />
    </li>
  </ol>
</template>

<script lang="ts" setup>
  import { computed, ref } from "vue";
  import FeedbackView from "./FeedbackView.vue";
  import type { NoticeForm } from "../custom-form/types";
  import { formatMinute } from "../services/api";

  const props = withDefaults(
    defineProps<{ events?: Record<string, any>[]; noticeType?: string; form?: NoticeForm }>(),
    { events: () => [], noticeType: "", form: undefined },
  );
  const names: Record<string, string> = {
    SUBMIT: "提交反馈",
    RESUBMIT: "驳回后重新提交",
    PASS: "审核通过",
    REJECT: "审核驳回",
  };
  const opened = ref(-1);
  const submitted = computed(() => {
    const content = props.events[opened.value]?.content;
    return content ? JSON.parse(content) : undefined;
  });
  const toggle = (index: number) => {
    opened.value = opened.value === index ? -1 : index;
  };
</script>

<style lang="scss" scoped>
  .events {
    margin: 0;
    padding: 0;
    list-style: none;

    li {
      padding: 0 0 14px 18px;
      border-left: 2px solid #dfe6f1;
      position: relative;

      &:last-child {
        border-left-color: transparent;
      }

      &::before {
        position: absolute;
        top: 6px;
        left: -6px;
        width: 10px;
        height: 10px;
        border-radius: 50%;
        background: #3573f3;
        content: "";
      }

      &.PASS::before {
        background: #24a260;
      }

      &.REJECT::before {
        background: #e5484d;
      }
    }

    div:first-child {
      display: flex;
      flex-wrap: wrap;
      gap: 2px 12px;
      line-height: 22px;
    }

    strong {
      color: #303133;
    }

    time {
      color: #909399;
    }

    p {
      margin: 4px 0;
      white-space: pre-wrap;
      overflow-wrap: anywhere;
    }
  }

  .empty {
    margin: 0;
    color: #909399;
    font-size: 13px;
  }
</style>
