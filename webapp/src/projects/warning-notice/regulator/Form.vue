<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div v-loading="pageLoading" class="wn-page" element-loading-text="页面加载中...">
      <header class="wn-head">
        <div>
          <h1>{{ pageTitle }}</h1>
          <p v-if="source">
            首次下发：{{ source.noticeNo }}《{{ source.title }}》。本次使用新编号，类型不能修改。
          </p>
          <p v-else-if="isSchedule">到设定的时刻自动下发，每次生成一条新的通报。</p>
        </div>
        <div class="wn-actions">
          <el-button @click="back">返回列表</el-button>
          <el-button v-if="!scheduleId" :loading="saving" :disabled="sending" @click="saveDraft"
            >保存草稿</el-button
          >
          <el-button type="primary" :disabled="saving || formLoading" @click="openConfirm">{{
            scheduleId ? "保存任务" : isSchedule ? "创建任务" : "发送通报"
          }}</el-button>
        </div>
      </header>

      <div class="wn-layout">
        <main>
          <section class="wn-card">
            <div class="wn-title"><span>通报信息</span></div>
            <div class="form-grid">
              <div class="field">
                <label class="required">通报标题</label>
                <el-input
                  v-model="form.title"
                  maxlength="200"
                  show-word-limit
                  placeholder="请输入通报标题"
                />
              </div>
              <div class="field">
                <label class="required">通报类型</label>
                <el-select v-model="form.noticeType" :disabled="typeLocked">
                  <el-option v-for="item in typeOptions" :key="item.value" v-bind="item" />
                </el-select>
              </div>
              <div class="field">
                <label :class="{ required: isEmergency }">预警等级</label>
                <el-select
                  v-model="form.urgencyLevel"
                  :disabled="!isEmergency"
                  :placeholder="isEmergency ? '请选择预警等级' : '--'"
                >
                  <el-option v-for="item in levelOptions" :key="item.value" v-bind="item" />
                </el-select>
                <p class="wn-hint">仅网络安全应急指挥需要选择。</p>
              </div>
              <div class="field">
                <label class="required">是否要求机构反馈</label>
                <el-radio-group v-model="form.feedbackRequired">
                  <el-radio
                    v-for="item in feedbackRequiredOptions"
                    :key="item.value"
                    :value="item.value"
                    >{{ item.label }}</el-radio
                  >
                </el-radio-group>
                <p class="wn-hint">选择“无需反馈”后，机构首次查看即完成。</p>
              </div>
              <div v-if="needsFeedback" class="field">
                <label class="required">是否审核机构反馈内容</label>
                <el-radio-group :model-value="feedbackAudit" @change="auditChoice = String($event)">
                  <el-radio value="1">是</el-radio>
                  <el-radio value="0">否</el-radio>
                </el-radio-group>
                <p class="wn-hint">选择“是”后，机构提交的反馈由本单位审核通过才算完成。</p>
              </div>
              <div v-if="form.noticeType !== 'TRADE_RISK'" class="field">
                <label class="required">是否需要科技司审核</label>
                <el-select v-model="form.techAuditRequired">
                  <el-option label="发送后直接下发" value="0" />
                  <el-option label="发送后先提交科技司审核" value="1" />
                </el-select>
              </div>

              <template v-if="isSchedule">
                <div class="field">
                  <label class="required">任务起止日期</label>
                  <el-date-picker
                    v-model="scheduleRange"
                    type="daterange"
                    value-format="YYYY-MM-DD"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                  />
                </div>
                <div class="field">
                  <label class="required">下发频率</label>
                  <div class="frequency">
                    <span>每</span>
                    <el-input-number
                      v-model="schedule.periodInterval"
                      :min="1"
                      :max="999"
                      :precision="0"
                      controls-position="right"
                      aria-label="间隔"
                    />
                    <el-select v-model="schedule.periodUnit" aria-label="周期">
                      <el-option
                        v-for="item in periodUnitOptions"
                        :key="item.value"
                        v-bind="item"
                      />
                    </el-select>
                    <el-time-picker
                      v-model="schedule.runTime"
                      format="HH:mm"
                      value-format="HH:mm"
                      :clearable="false"
                      aria-label="下发时间"
                    />
                  </div>
                  <p v-if="firstRun" class="wn-hint">{{ runLabel }}：{{ firstRun }}</p>
                </div>
              </template>

              <div v-if="needsFeedback" class="field">
                <label :class="{ required: !isLongTerm }">{{
                  isSchedule ? "单次反馈截止时间" : "反馈截止时间"
                }}</label>
                <el-date-picker
                  v-model="form.deadlineTime"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  placeholder="请选择日期和时间"
                  :disabled="isLongTerm"
                />
                <el-checkbox v-model="isLongTerm">不设置截止日期（长期有效）</el-checkbox>
                <p v-if="isSchedule && !isLongTerm" class="wn-hint">
                  填写{{ runLabel }}的截止时间，后面每次按同样的时长计算{{ deadlineSpan }}。
                </p>
              </div>

              <div class="field wide">
                <label>提醒设置</label>
                <div class="reminds">
                  <el-checkbox :model-value="true" disabled
                    >下发后 24 小时，提醒未读机构（必选）</el-checkbox
                  >
                  <el-checkbox-group v-if="needsFeedback && !isLongTerm" v-model="reminds">
                    <el-checkbox value="BEFORE_24H">截止前 24 小时，提醒未反馈机构</el-checkbox>
                    <el-checkbox value="BEFORE_1H">截止前 1 小时，提醒未反馈机构</el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </div>
          </section>

          <section v-if="canHaveForm" class="wn-card">
            <div class="wn-title"
              ><span>在线填报表单{{ form.noticeType === "OTHER" ? "" : "（选填）" }}</span>
              <el-button v-if="customForm.fields.length" link type="danger" @click="clearForm"
                >清除表单</el-button
              ></div
            >
            <p v-if="isEmergency" class="wn-hint form-hint">
              配置后，机构要同时提交处置反馈和在线表单；不配置时机构只提交处置反馈。
            </p>
            <form-designer v-model="customForm" @loading="formLoading = $event" />
          </section>

          <section class="wn-card">
            <div class="wn-title"><span class="required">通报正文</span></div>
            <rich-editor v-model="form.content" />
          </section>

          <section class="wn-card">
            <div class="wn-title"><span>附件</span></div>
            <attachment-list v-model="form.attachments" />
          </section>
        </main>

        <aside>
          <section class="wn-card">
            <div class="wn-title"
              ><span>下发对象</span>
              <el-button link type="primary" :loading="recognizing" @click="recognize(true)"
                >从正文识别</el-button
              ></div
            >
            <div class="receiver-tabs">
              <button type="button" :class="{ active: !showCc }" @click="showCc = false"
                >下发机构 {{ form.targetOrgs.length }}</button
              >
              <button type="button" :class="{ active: showCc }" @click="showCc = true"
                >抄送机构 {{ form.ccOrgs.length }}</button
              >
            </div>
            <org-picker
              v-show="!showCc"
              v-model="form.targetOrgs"
              v-model:unmatched="unmatchedTargets"
              :groups="orgGroups"
              :exclude="excludeTargets"
            />
            <org-picker
              v-show="showCc"
              v-model="form.ccOrgs"
              v-model:unmatched="unmatchedCcs"
              :groups="orgGroups"
              :extra="ccExtra"
            />
            <p v-if="showCc" class="wn-hint">抄送对象只查阅通报，不需要反馈。</p>
          </section>
          <section class="wn-card">
            <div class="wn-title"><span>发送预览</span></div>
            <dl class="preview">
              <div v-for="[label, value] in preview" :key="label">
                <dt>{{ label }}</dt>
                <dd>{{ value }}</dd>
              </div>
            </dl>
          </section>
        </aside>
      </div>
    </div>

    <el-dialog v-model="confirmVisible" :title="confirmTitle" width="560px" append-to-body>
      <dl class="preview">
        <div v-for="[label, value] in preview" :key="label">
          <dt>{{ label }}</dt>
          <dd>{{ value }}</dd>
        </div>
      </dl>
      <el-alert
        v-if="noAccountOrgs.length"
        type="warning"
        :closable="false"
        class="no-account"
        :title="`以下 ${noAccountOrgs.length} 家机构没有可接收的${accountName}账号，下发后暂时没有人能看到：`"
        :description="noAccountOrgs.join('、')"
      />
      <template #footer>
        <el-button @click="confirmVisible = false">取消</el-button>
        <el-button type="primary" :loading="sending" @click="send">确认</el-button>
      </template>
    </el-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="WarningNoticeRegulatorForm">
  import { computed, reactive, ref } from "vue";
  import { useRoute } from "vue-router";
  import { ElMessage, ElMessageBox } from "element-plus";
  import AttachmentList from "../components/AttachmentList.vue";
  import OrgPicker from "../components/OrgPicker.vue";
  import RichEditor from "../components/RichEditor.vue";
  import FormDesigner from "../custom-form/FormDesigner.vue";
  import { emptyNoticeForm } from "../custom-form/types";
  import {
    feedbackRequiredOptions,
    levelOptions,
    noticeTypeOptions,
    optionLabel,
    periodUnitOptions,
  } from "../constants/options";
  import { useReturn, useRouteLoad } from "../hooks/useNoticePage";
  import { useOrgGroups } from "../hooks/useOrgGroups";
  import {
    formatMinute,
    getNoticeDetail,
    getProfile,
    getScheduleDetail,
    queryOrgsWithoutAccount,
    querySentOrgCodes,
    recognizeOrgs,
    saveNoticeDraft,
    sendNotice,
    updateSchedule,
  } from "../services/api";
  import type { Attachment, NoticePayload, Org, Profile, ScheduleSetting } from "../types";
  import { firstRunTime, plainToHtml, spanText } from "../utils";

  const PATH = "/warning-notice/regulator/Form";
  const route = useRoute();
  const orgGroups = useOrgGroups();

  const blankForm = () => ({
    noticeId: "",
    title: "",
    noticeType: "NETWORK_RISK",
    urgencyLevel: "",
    feedbackRequired: "REQUIRED",
    longTermFlag: "0",
    deadlineTime: "",
    techAuditRequired: "0",
    content: "",
    targetOrgs: [] as Org[],
    ccOrgs: [] as Org[],
    attachments: [] as Attachment[],
    sourceNoticeId: "",
  });
  const blankSchedule = (): ScheduleSetting => ({
    periodUnit: "DAY",
    periodInterval: 1,
    runTime: "09:00",
    startDate: "",
    endDate: "",
  });

  const form = reactive(blankForm());
  const schedule = reactive(blankSchedule());
  const isSchedule = ref(false);
  const scheduleId = ref("");
  const runLabel = computed(() => (scheduleId.value ? "下次下发" : "第一次下发"));
  /** 用户选择的“是否审核机构反馈”，没有选过时按默认值。 */
  const auditChoice = ref("");
  const reminds = ref<string[]>([]);
  const customForm = ref(emptyNoticeForm());
  const formLoading = ref(false);
  const profile = ref<Profile>({});
  const source = ref<Record<string, any>>();
  const typeLocked = ref(false);
  const excludeTargets = ref<string[]>([]);
  const unmatchedTargets = ref<string[]>([]);
  const unmatchedCcs = ref<string[]>([]);
  const showCc = ref(false);
  const pageLoading = ref(false);
  const saving = ref(false);
  const sending = ref(false);
  const recognizing = ref(false);
  const confirmVisible = ref(false);
  const noAccountOrgs = ref<string[]>([]);

  const isEmergency = computed(() => form.noticeType === "NETWORK_EMERGENCY");
  const needsFeedback = computed(() => form.feedbackRequired === "REQUIRED");
  const canHaveForm = computed(
    () => needsFeedback.value && (isEmergency.value || form.noticeType === "OTHER"),
  );
  const isLongTerm = computed({
    get: () => form.longTermFlag === "1",
    set: (checked: boolean) => {
      form.longTermFlag = checked ? "1" : "0";
      if (checked) form.deadlineTime = "";
    },
  });
  /** 带在线表单的默认审核，其余默认不审核。 */
  const feedbackAudit = computed(
    () =>
      auditChoice.value ||
      (form.noticeType === "OTHER" || (canHaveForm.value && customForm.value.fields.length)
        ? "1"
        : "0"),
  );
  const scheduleRange = computed({
    get: () => (schedule.startDate ? [schedule.startDate, schedule.endDate] : []),
    set: (range: string[] | null) => {
      [schedule.startDate, schedule.endDate] = range?.length ? range : ["", ""];
    },
  });
  // 交易运行风险暂时只由中证技术下发
  const typeOptions = computed(() =>
    noticeTypeOptions.filter(
      (item) =>
        item.value !== "TRADE_RISK" ||
        form.noticeType === "TRADE_RISK" ||
        profile.value.units?.includes("ZZJS"),
    ),
  );
  const ccExtra = computed<Org[]>(() =>
    profile.value.units?.includes("KJS")
      ? []
      : [{ orgCode: "KJS", orgName: "科技司", orgType: "监管单位" }],
  );
  const firstRunDate = computed(() => (isSchedule.value ? firstRunTime(schedule) : undefined));
  const firstRun = computed(() => (firstRunDate.value ? formatMinute(firstRunDate.value) : ""));
  const deadlineSpan = computed(() => {
    const span =
      firstRunDate.value && form.deadlineTime
        ? new Date(form.deadlineTime.replace(" ", "T")).getTime() - firstRunDate.value.getTime()
        : 0;
    return span > 0 ? `（下发后 ${spanText(span)}）` : "";
  });
  const pageTitle = computed(() => {
    if (scheduleId.value) return "编辑定时任务";
    if (isSchedule.value) return "新建定时任务";
    if (form.sourceNoticeId && source.value) return "再次下发";
    return form.noticeId ? "编辑通报" : "新建通报";
  });
  const confirmTitle = computed(() => (isSchedule.value ? "定时任务确认" : "发送确认"));
  const accountName = computed(() =>
    form.noticeType === "TRADE_RISK" ? "交易监测运维" : "运维人员",
  );
  const preview = computed<[string, string][]>(() => {
    const rows: [string, string][] = [
      ["下发单位", profile.value.unitName || "--"],
      ["通报类型", optionLabel(noticeTypeOptions, form.noticeType)],
      [
        "预警等级",
        isEmergency.value && form.urgencyLevel
          ? optionLabel(levelOptions, form.urgencyLevel)
          : "--",
      ],
      ["下发机构", `${form.targetOrgs.length} 家`],
      ["抄送机构", `${form.ccOrgs.length} 家`],
      ["附件数量", `${form.attachments.length} 个`],
      ["反馈要求", optionLabel(feedbackRequiredOptions, form.feedbackRequired)],
      [
        "反馈截止",
        !needsFeedback.value
          ? "无需反馈"
          : isLongTerm.value
            ? "长期有效"
            : isSchedule.value && deadlineSpan.value
              ? deadlineSpan.value.slice(1, -1)
              : formatMinute(form.deadlineTime),
      ],
      [
        "科技司审核",
        form.techAuditRequired === "1" && form.noticeType !== "TRADE_RISK" ? "需要" : "不需要",
      ],
    ];
    if (isSchedule.value) rows.push([runLabel.value, firstRun.value || "--"]);
    return rows;
  });

  function reset() {
    Object.assign(form, blankForm());
    Object.assign(schedule, blankSchedule());
    isSchedule.value = false;
    scheduleId.value = "";
    auditChoice.value = "";
    reminds.value = [];
    customForm.value = emptyNoticeForm();
    source.value = undefined;
    typeLocked.value = false;
    excludeTargets.value = [];
    unmatchedTargets.value = [];
    unmatchedCcs.value = [];
    showCc.value = false;
    noAccountOrgs.value = [];
  }

  const queryText = (key: string) => {
    const value = route.query[key];
    return String((Array.isArray(value) ? value[0] : value) ?? "");
  };

  const parse = <T,>(json: string | undefined, fallback: T): T =>
    json ? (JSON.parse(json) as T) : fallback;

  /** 把已有通报的内容填进表单。 */
  function fill(notice: Record<string, any>, attachments: Attachment[] = []) {
    Object.assign(form, {
      title: notice.title || "",
      noticeType: notice.noticeType || form.noticeType,
      urgencyLevel: notice.urgencyLevel || "",
      feedbackRequired: notice.feedbackRequired || "REQUIRED",
      longTermFlag: notice.longTermFlag || "0",
      deadlineTime: notice.deadlineTime ? `${formatMinute(notice.deadlineTime)}:00` : "",
      techAuditRequired: notice.techAuditRequired || "0",
      content: notice.content || "",
      targetOrgs: parse<Org[]>(notice.targetJson, []),
      ccOrgs: parse<Org[]>(notice.ccJson, []),
      attachments,
    });
    auditChoice.value =
      notice.feedbackRequired === "OPTIONAL" ? "" : notice.feedbackAuditRequired || "";
    reminds.value = String(notice.remindNodes || "")
      .split(",")
      .filter(Boolean);
    customForm.value = parse(notice.customFormJson, emptyNoticeForm());
  }

  async function loadNotice(noticeId: string) {
    const detail = await getNoticeDetail(noticeId);
    const { notice } = detail;
    fill(notice, detail.noticeAttachments);
    form.noticeId = noticeId;
    if (notice.scheduleJson) {
      isSchedule.value = true;
      Object.assign(schedule, JSON.parse(notice.scheduleJson));
    }
    if (notice.sourceNoticeId) {
      typeLocked.value = true;
      if (notice.sourceType === "REISSUE") await loadSource(notice.sourceNoticeId);
    }
    // 华清推送的草稿，下发对象默认取正文里写的机构
    if (notice.dataSource === "HUAQING" && !form.targetOrgs.length) await recognize(false);
  }

  /** 首次下发的通报，以及已经收到过的单位。 */
  async function loadSource(noticeId: string) {
    const detail = await getNoticeDetail(noticeId);
    source.value = detail.notice;
    form.sourceNoticeId = noticeId;
    typeLocked.value = true;
    const sent = (detail.children || [])
      .filter(
        (item: any) =>
          item.sourceType === "REISSUE" &&
          ["PUBLISHED", "COMPLETED", "ARCHIVED"].includes(item.noticeStatus),
      )
      .map((item: any) => String(item.noticeId));
    excludeTargets.value = await querySentOrgCodes([noticeId, ...sent]);
    return detail;
  }

  async function load() {
    reset();
    pageLoading.value = true;
    try {
      profile.value = await getProfile();
      const noticeId = queryText("noticeId");
      const copyId = queryText("copyId");
      const sourceId = queryText("sourceId");
      scheduleId.value = queryText("scheduleId");
      if (noticeId) {
        await loadNotice(noticeId);
      } else if (copyId) {
        const detail = await getNoticeDetail(copyId);
        fill({ ...detail.notice, deadlineTime: "", longTermFlag: "0" }, detail.noticeAttachments);
      } else if (sourceId) {
        const detail = await loadSource(sourceId);
        fill(
          {
            title: detail.notice.title,
            noticeType: detail.notice.noticeType,
            content: detail.notice.content,
            feedbackRequired: "OPTIONAL",
          },
          detail.noticeAttachments,
        );
      } else if (scheduleId.value) {
        const detail = await getScheduleDetail(scheduleId.value);
        fill(detail.notice, detail.attachments);
        isSchedule.value = true;
        const { periodUnit, periodInterval, runTime, startDate, endDate } = detail.schedule;
        Object.assign(schedule, { periodUnit, periodInterval, runTime, startDate, endDate });
        // 保存的是首次下发的截止时间，编辑时换算成下一次的
        if (detail.notice.deadlineMinutes && firstRunDate.value) {
          const due = firstRunDate.value.getTime() + detail.notice.deadlineMinutes * 60000;
          form.deadlineTime = `${formatMinute(new Date(due))}:00`;
        }
        if (detail.notice.sourceNoticeId) await loadSource(detail.notice.sourceNoticeId);
      } else {
        isSchedule.value = queryText("mode") === "schedule";
        prefill();
      }
    } finally {
      pageLoading.value = false;
    }
  }

  /** 其他模块（如专用软件漏洞）跳转过来时，用地址参数预填。 */
  function prefill() {
    const keys = [
      "title",
      "noticeType",
      "feedbackRequired",
      "longTermFlag",
      "deadlineTime",
      "techAuditRequired",
    ] as const;
    for (const key of keys) {
      const value = queryText(key);
      if (value) form[key] = value;
    }
    form.content = plainToHtml(queryText("content"));
  }

  async function recognize(byUser: boolean) {
    recognizing.value = true;
    try {
      const { orgs = [], unmatched = [] } = await recognizeOrgs({ content: form.content });
      const known = new Set([
        ...form.targetOrgs.map((org) => org.orgCode),
        ...excludeTargets.value,
      ]);
      const fresh = orgs.filter((org) => !known.has(org.orgCode));
      form.targetOrgs = [...form.targetOrgs, ...fresh];
      unmatchedTargets.value = unmatched;
      showCc.value = false;
      if (!byUser) return;
      if (orgs.length || unmatched.length) ElMessage.success(`新加入 ${fresh.length} 家机构`);
      else ElMessage.info("正文里没有找到“涉及机构：”后面的机构名单");
    } finally {
      recognizing.value = false;
    }
  }

  async function clearForm() {
    const yes = await ElMessageBox.confirm("清除已配置的全部字段？", "清除表单").then(
      () => true,
      () => false,
    );
    if (yes) customForm.value = emptyNoticeForm();
  }

  function payload(): NoticePayload {
    const { noticeId, sourceNoticeId, deadlineTime, urgencyLevel, ...rest } = form;
    return {
      ...rest,
      noticeId: noticeId || undefined,
      sourceNoticeId: sourceNoticeId || undefined,
      deadlineTime: deadlineTime || undefined,
      urgencyLevel: isEmergency.value ? urgencyLevel : undefined,
      feedbackAuditRequired: feedbackAudit.value,
      remindNodes: isLongTerm.value ? "" : reminds.value.join(","),
      customForm:
        canHaveForm.value && customForm.value.fields.length ? customForm.value : undefined,
      schedule: isSchedule.value ? { ...schedule } : undefined,
    };
  }

  /** 只检查漏填，具体规则由后端判断。 */
  function problem() {
    if (!form.title.trim()) return "请填写通报标题";
    if (isEmergency.value && !form.urgencyLevel) return "请选择预警等级";
    if (isSchedule.value && !schedule.startDate) return "请选择任务起止日期";
    if (isSchedule.value && !firstRunDate.value)
      return "在任务起止日期内没有可执行的时间，请调整定时设置";
    if (needsFeedback.value && !isLongTerm.value && !form.deadlineTime)
      return "请选择反馈截止时间，或勾选长期有效";
    if (form.noticeType === "OTHER" && canHaveForm.value && !customForm.value.fields.length)
      return "请上传 Excel 模板并确认在线填报表单";
    if (!form.content) return "请填写通报正文";
    return form.targetOrgs.length ? "" : "请选择下发对象";
  }

  async function saveDraft() {
    if (!form.title.trim()) {
      ElMessage.warning("请填写通报标题");
      return;
    }
    saving.value = true;
    try {
      const result = await saveNoticeDraft(payload());
      form.noticeId = String(result.noticeId);
      ElMessage.success(`草稿已保存，编号 ${result.noticeNo}`);
    } finally {
      saving.value = false;
    }
  }

  async function openConfirm() {
    const message = problem();
    if (message) {
      ElMessage.warning(message);
      return;
    }
    noAccountOrgs.value = [];
    confirmVisible.value = true;
    if (["DATA_QUALITY", "TRADE_RISK"].includes(form.noticeType))
      noAccountOrgs.value = await queryOrgsWithoutAccount(form.noticeType, form.targetOrgs);
  }

  async function send() {
    if (sending.value) return;
    sending.value = true;
    try {
      if (scheduleId.value) {
        await updateSchedule(scheduleId.value, payload());
        ElMessage.success("定时任务已保存，从下一次下发开始生效");
      } else {
        const result = await sendNotice(payload());
        if (result.scheduleId)
          ElMessage.success(`定时任务已创建，第一次下发时间 ${formatMinute(result.nextRunAt)}`);
        else
          ElMessage.success(
            result.noticeStatus === "PENDING_AUDIT" ? "已提交科技司审核" : "通报已下发",
          );
      }
      confirmVisible.value = false;
      await back();
    } finally {
      sending.value = false;
    }
  }

  const resetRoute = useRouteLoad(PATH, load);
  const goBack = useReturn("/warning-notice/regulator/List");
  async function back() {
    // 页签缓存还在时，下次进入要重新加载，不留上一条的内容
    resetRoute();
    await goBack();
  }
</script>

<style lang="scss" scoped>
  @import "../styles/notice.scss";

  .form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px 24px;
  }

  .field {
    min-width: 0;

    &.wide {
      grid-column: 1 / -1;
    }

    > label:first-child {
      display: block;
      margin-bottom: 8px;
      color: #303133;
    }

    :deep(.el-select),
    :deep(.el-date-editor) {
      width: 100%;
      box-sizing: border-box;
    }
  }

  .required::after {
    margin-left: 3px;
    color: #e5484d;
    content: "*";
  }

  .frequency {
    display: grid;
    grid-template-columns: auto minmax(80px, 1fr) minmax(70px, 1fr) minmax(100px, 1.2fr);
    gap: 8px;
    align-items: center;

    :deep(.el-input-number) {
      width: 100%;
    }
  }

  .reminds {
    display: flex;
    flex-wrap: wrap;
    gap: 0 30px;
  }

  .form-hint {
    margin: -6px 0 12px;
  }

  .receiver-tabs {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
    margin-bottom: 10px;

    button {
      height: 34px;
      border: 1px solid #dfe6f1;
      border-radius: 4px;
      background: #f9fbfe;
      color: #606266;
      font: inherit;
      cursor: pointer;

      &.active {
        border-color: #3573f3;
        background: #edf4ff;
        color: #2b5fc4;
        font-weight: 700;
      }
    }
  }

  .preview {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
    margin: 0;

    > div {
      padding: 8px 12px;
      border: 1px solid #e4e9f2;
      border-radius: 4px;
      background: #f9fbfe;
    }

    dt {
      color: #7b8794;
      font-size: 12px;
      line-height: 18px;
    }

    dd {
      margin: 0;
      color: #1f2937;
      font-weight: 700;
      line-height: 22px;
      overflow-wrap: anywhere;
    }
  }

  .no-account {
    margin-top: 12px;
    max-height: 200px;
    overflow: auto;
  }

  @media (max-width: 900px) {
    .form-grid {
      grid-template-columns: minmax(0, 1fr);
    }
  }
</style>
