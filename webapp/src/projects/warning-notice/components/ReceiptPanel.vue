<template>
  <section class="wn-card">
    <div class="wn-title"><span>机构反馈记录</span></div>
    <div class="filters" @keyup.enter="table.reload(1)">
      <el-input v-model="query.orgName" placeholder="机构名称" clearable />
      <el-select v-model="query.readStatus" placeholder="全部阅读状态" clearable>
        <el-option v-for="item in readStatusOptions" :key="item.value" v-bind="item" />
      </el-select>
      <el-select
        v-if="needsFeedback"
        v-model="query.feedbackStatus"
        placeholder="全部反馈状态"
        clearable
      >
        <el-option v-for="item in statusOptions" :key="item.value" v-bind="item" />
      </el-select>
      <el-select v-model="query.orgType" placeholder="全部机构类型" clearable>
        <el-option v-for="item in orgCategoryOptions" :key="item.value" v-bind="item" />
      </el-select>
      <el-button type="primary" @click="table.reload(1)">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button :loading="exporting" @click="exportAll">导出数据</el-button>
      <el-button v-if="canReview" type="primary" :disabled="!picked.length" @click="review(picked)"
        >批量审核{{ picked.length ? `（${picked.length}）` : "" }}</el-button
      >
    </div>
    <p class="wn-hint scope">导出全部下发机构最近一次正式提交的结果，不受上面的筛选影响。</p>

    <el-table
      ref="tableRef"
      v-loading="table.loading.value"
      :data="table.rows.value"
      row-key="receiptId"
      @selection-change="picked = $event"
    >
      <el-table-column
        v-if="canReview"
        type="selection"
        width="44"
        fixed="left"
        reserve-selection
        :selectable="(row) => row.feedbackStatus === 'REVIEW'"
      />
      <el-table-column
        prop="orgName"
        label="机构名称"
        min-width="190"
        fixed="left"
        show-overflow-tooltip
      />
      <el-table-column label="机构类型" min-width="110">
        <template #default="{ row }">{{ row.orgType || "--" }}</template>
      </el-table-column>
      <el-table-column label="辖区" min-width="80">
        <template #default="{ row }">{{ row.csrcRegionName || "--" }}</template>
      </el-table-column>
      <el-table-column label="阅读状态" min-width="90">
        <template #default="{ row }"
          ><notice-tag kind="read" :value="row.readTime ? 'READ' : 'UNREAD'"
        /></template>
      </el-table-column>
      <template v-if="!needsFeedback">
        <el-table-column label="阅读时间" min-width="150">
          <template #default="{ row }">{{ formatMinute(row.readTime) }}</template>
        </el-table-column>
        <el-table-column label="已读联系人" min-width="110">
          <template #default="{ row }">{{ row.readUserName || "--" }}</template>
        </el-table-column>
        <el-table-column label="已读联系电话" min-width="130">
          <template #default="{ row }">{{ row.readUserPhone || "--" }}</template>
        </el-table-column>
      </template>
      <template v-else>
        <el-table-column label="反馈状态" min-width="100">
          <template #default="{ row }"
            ><notice-tag kind="receipt" :value="row.feedbackStatus"
          /></template>
        </el-table-column>
        <el-table-column label="反馈时间" min-width="150">
          <template #default="{ row }">{{ formatMinute(row.submitTime) }}</template>
        </el-table-column>
        <el-table-column
          v-if="conclusions.length"
          label="反馈结论"
          min-width="210"
          show-overflow-tooltip
        >
          <template #default="{ row }">{{
            row.disposeConclusion ? optionLabel(conclusions, row.disposeConclusion) : "--"
          }}</template>
        </el-table-column>
        <el-table-column label="完成时间" min-width="150">
          <template #default="{ row }">{{ formatMinute(row.finishTime) }}</template>
        </el-table-column>
        <el-table-column label="联系人" min-width="90">
          <template #default="{ row }">{{ row.contactName || "--" }}</template>
        </el-table-column>
        <el-table-column label="联系电话" min-width="130">
          <template #default="{ row }">{{ row.contactPhone || "--" }}</template>
        </el-table-column>
        <template v-if="notice.noticeType === 'ZERO_REPORT'">
          <el-table-column
            label="当事机构、应急联系人及联系方式"
            prop="incidentContact"
            min-width="230"
            show-overflow-tooltip
          />
          <el-table-column
            label="事件发生时间、地点"
            prop="incidentTimePlace"
            min-width="170"
            show-overflow-tooltip
          />
          <el-table-column
            label="事件简要经过"
            prop="incidentSummary"
            min-width="170"
            show-overflow-tooltip
          />
        </template>
        <el-table-column
          v-if="conclusions.length"
          label="处置情况"
          min-width="180"
          show-overflow-tooltip
        >
          <template #default="{ row }">{{ row.feedbackContent || "--" }}</template>
        </el-table-column>
        <el-table-column v-if="conclusions.length" label="处置附件" min-width="90">
          <template #default="{ row }">
            <el-button v-if="row.attachments?.length" link type="primary" @click="open(row)"
              >{{ row.attachments.length }} 个</el-button
            >
            <span v-else>--</span>
          </template>
        </el-table-column>
        <!-- 多条明细在一格里分行显示，详情里看完整内容 -->
        <el-table-column
          v-for="field in form?.fields || []"
          :key="field.id"
          :label="field.label"
          min-width="150"
        >
          <template #default="{ row }">
            <div v-for="(text, index) in answers(row, field.id)" :key="index" class="answer">{{
              text
            }}</div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="notice.feedbackAuditRequired === '1'"
          label="审核意见"
          min-width="180"
          show-overflow-tooltip
        >
          <template #default="{ row }">{{ row.auditOpinion || "--" }}</template>
        </el-table-column>
      </template>
      <el-table-column v-if="needsFeedback" label="操作" fixed="right" width="130">
        <template #default="{ row }">
          <el-button v-if="row.submitTime" link type="primary" @click="open(row)">查看</el-button>
          <el-button
            v-if="canReview && row.feedbackStatus === 'REVIEW'"
            link
            type="primary"
            @click="review([row])"
            >审核</el-button
          >
          <el-button v-if="canUrge(row)" link type="primary" @click="urgeOne(row)">催办</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="table.page.pageNum"
      v-model:page-size="table.page.pageSize"
      class="wn-pager"
      layout="total, sizes, prev, pager, next, jumper"
      :page-sizes="[10, 20, 50, 100]"
      :total="table.page.total"
      @size-change="table.reload(1)"
      @current-change="table.reload()"
    />

    <el-dialog
      v-model="detailVisible"
      :title="`${detail?.receipt?.orgName || ''} 反馈详情`"
      width="min(860px, 94vw)"
      append-to-body
    >
      <template v-if="detail">
        <feedback-view
          :feedback="detail.receipt"
          :notice-type="notice.noticeType"
          :form="form"
          :attachments="detail.feedbackAttachments"
        />
        <h4>反馈流水</h4>
        <event-list :events="detail.events" :notice-type="notice.noticeType" :form="form" />
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="canReview && detail?.receipt?.feedbackStatus === 'REVIEW'"
          type="primary"
          @click="review([detail.receipt])"
          >审核</el-button
        >
      </template>
    </el-dialog>
    <review-dialog
      v-model="reviewVisible"
      :notice-id="notice.noticeId"
      :own-unit="notice.publisherUnit"
      :receipts="reviewing"
      @done="reviewed"
    />
  </section>
</template>

<script lang="ts" setup>
  import { computed, reactive, ref, watch } from "vue";
  import EventList from "./EventList.vue";
  import FeedbackView from "./FeedbackView.vue";
  import NoticeTag from "./NoticeTag.vue";
  import ReviewDialog from "./ReviewDialog.vue";
  import {
    conclusionOptions,
    optionLabel,
    orgCategoryOptions,
    readStatusOptions,
    receiptStatusOptions,
  } from "../constants/options";
  import { valueText, type FormRow, type NoticeForm } from "../custom-form/types";
  import { usePageTable } from "../hooks/useNoticePage";
  import { urge } from "../regulator/actions";
  import { exportNotice, formatMinute, getFeedbackDetail, queryReceipts } from "../services/api";

  const props = defineProps<{
    notice: Record<string, any>;
    /** 当前账号属于下发单位，可以审核和催办。 */
    manageable: boolean;
  }>();
  const emit = defineEmits<{ (event: "changed"): void }>();

  const tableRef = ref();
  const query = reactive({ orgName: "", readStatus: "", feedbackStatus: "", orgType: "" });
  const picked = ref<any[]>([]);
  const reviewing = ref<any[]>([]);
  const reviewVisible = ref(false);
  const detail = ref<any>();
  const detailVisible = ref(false);
  const exporting = ref(false);

  const needsFeedback = computed(() => props.notice.feedbackRequired === "REQUIRED");
  const canReview = computed(
    () =>
      props.manageable &&
      props.notice.feedbackAuditRequired === "1" &&
      props.notice.noticeStatus === "PUBLISHED",
  );
  const conclusions = computed(() => conclusionOptions(props.notice.noticeType));
  const form = computed<NoticeForm | undefined>(() =>
    props.notice.customFormJson ? JSON.parse(props.notice.customFormJson) : undefined,
  );
  // 归档是整条通报的状态，这里只看每家机构办理到哪一步
  const statusOptions = receiptStatusOptions.filter((item) => item.value !== "ARCHIVED");

  const table = usePageTable((page) =>
    queryReceipts({ noticeId: props.notice.noticeId, ...query, ...page }),
  );
  watch(
    () => props.notice.noticeId,
    () => reset(),
  );

  function reset() {
    Object.assign(query, { orgName: "", readStatus: "", feedbackStatus: "", orgType: "" });
    tableRef.value?.clearSelection();
    table.reload(1);
  }

  const canUrge = (row: any) =>
    props.manageable &&
    props.notice.noticeStatus === "PUBLISHED" &&
    ["PENDING", "OVERDUE"].includes(row.feedbackStatus);

  function answers(row: any, fieldId: string) {
    const rows: FormRow[] = row.customRowsJson ? JSON.parse(row.customRowsJson) : [];
    const texts = rows.map((item) => valueText(item[fieldId]) || "--");
    if (texts.length > 3) return [...texts.slice(0, 3), `共 ${texts.length} 条，点“查看”看全部`];
    return texts.length ? texts : ["--"];
  }

  async function open(row: any) {
    detail.value = await getFeedbackDetail(row.receiptId);
    detailVisible.value = true;
  }

  function review(rows: any[]) {
    reviewing.value = rows;
    reviewVisible.value = true;
  }

  function reviewed() {
    detailVisible.value = false;
    tableRef.value?.clearSelection();
    table.reload();
    emit("changed");
  }

  async function urgeOne(row: any) {
    await urge(props.notice.noticeId, [row.receiptId]);
  }

  async function exportAll() {
    exporting.value = true;
    try {
      await exportNotice(props.notice.noticeId);
    } finally {
      exporting.value = false;
    }
  }

  defineExpose({ reload: () => table.reload() });
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .filters {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;

    :deep(.el-input),
    :deep(.el-select) {
      width: 170px;
    }

    :deep(.el-button + .el-button) {
      margin-left: 0;
    }
  }

  .scope {
    margin-bottom: 12px;
  }

  .answer {
    overflow-wrap: anywhere;
  }

  h4 {
    margin: 20px 0 10px;
    color: #303133;
    font-weight: 700;
  }
</style>
