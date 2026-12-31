<template>
  <el-dialog
    :model-value="modelValue"
    :title="receipts.length > 1 ? `批量审核（${receipts.length} 家机构）` : '审核机构反馈'"
    width="560px"
    append-to-body
    @update:model-value="emit('update:modelValue', $event)"
    @open="reset"
  >
    <p class="orgs">{{ receipts.map((item) => item.orgName).join("、") }}</p>
    <div class="field">
      <label class="required">审核结果</label>
      <el-radio-group v-model="result">
        <el-radio value="PASS">审核通过</el-radio>
        <el-radio value="REJECT">驳回</el-radio>
      </el-radio-group>
    </div>
    <div class="field">
      <label :class="{ required: result === 'REJECT' || receivers.length }">{{
        result === "REJECT" ? "驳回原因" : "审核意见"
      }}</label>
      <el-input
        v-model="opinion"
        type="textarea"
        :rows="4"
        maxlength="1000"
        show-word-limit
        :placeholder="result === 'REJECT' ? '机构会看到驳回原因，并据此修改后重新提交' : '选填'"
      />
    </div>
    <div v-if="result === 'PASS' && units.length" class="field">
      <label>将审核意见发送给</label>
      <el-checkbox-group v-model="receivers">
        <el-checkbox v-for="unit in units" :key="unit.value" :value="unit.value">{{
          unit.label
        }}</el-checkbox>
      </el-checkbox-group>
      <p v-if="receipts.length > 1" class="hint">证监局只收到本辖区机构的审核意见。</p>
    </div>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :disabled="!result" :loading="busy" @click="submit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
  import { computed, ref } from "vue";
  import { ElMessage } from "element-plus";
  import { reviewFeedback } from "../services/api";
  import type { Option } from "../constants/options";

  const props = defineProps<{
    modelValue: boolean;
    noticeId: string;
    receipts: Record<string, any>[];
    /** 下发单位自己不在可发送的单位里。 */
    ownUnit?: string;
  }>();
  const emit = defineEmits<{
    (event: "update:modelValue", value: boolean): void;
    (event: "done"): void;
  }>();

  const result = ref("");
  const opinion = ref("");
  const receivers = ref<string[]>([]);
  const busy = ref(false);

  /** 科技司，以及所选机构所属辖区的证监局。证监局本身的反馈不再发给证监局。 */
  const units = computed<Option[]>(() => {
    const regions = props.receipts
      .filter((item) => !String(item.orgCode).startsWith("ZJJ_"))
      .map((item) =>
        String(item.csrcRegionName || "")
          .replace(/证监局$/, "")
          .trim(),
      )
      .filter(Boolean);
    return [
      { label: "科技司", value: "KJS" },
      ...Array.from(new Set(regions)).map((region) => ({
        label: `${region}证监局`,
        value: `ZJJ_${region}`,
      })),
    ].filter((unit) => unit.value !== props.ownUnit);
  });

  function reset() {
    result.value = "";
    opinion.value = "";
    receivers.value = [];
  }

  async function submit() {
    const text = opinion.value.trim();
    const selected = result.value === "PASS" ? receivers.value : [];
    if (!text && (result.value === "REJECT" || selected.length)) {
      ElMessage.warning(
        result.value === "REJECT" ? "请填写驳回原因" : "发送审核意见时，请填写审核意见",
      );
      return;
    }
    busy.value = true;
    try {
      await reviewFeedback({
        noticeId: props.noticeId,
        receiptIds: props.receipts.map((item) => item.receiptId),
        auditResult: result.value,
        auditOpinion: text,
        receivers: selected,
      });
      ElMessage.success(result.value === "PASS" ? "已审核通过" : "已驳回，机构可以修改后重新提交");
      emit("update:modelValue", false);
      emit("done");
    } finally {
      busy.value = false;
    }
  }
</script>

<style lang="scss" scoped>
  .orgs {
    max-height: 80px;
    margin: 0 0 16px;
    overflow: auto;
    color: #303133;
    font-weight: 700;
  }

  .field {
    margin-bottom: 16px;

    > label:first-child {
      display: block;
      margin-bottom: 6px;
      color: #303133;
    }
  }

  .required::after {
    margin-left: 3px;
    color: #e5484d;
    content: "*";
  }

  .hint {
    margin: 4px 0 0;
    color: #7b8794;
    font-size: 12px;
  }
</style>
