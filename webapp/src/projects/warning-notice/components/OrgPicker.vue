<template>
  <div class="org-picker">
    <div class="picker-tabs" role="tablist">
      <button
        v-for="item in tabs"
        :key="item.value"
        type="button"
        role="tab"
        :aria-selected="tab === item.value"
        :class="{ active: tab === item.value }"
        @click="tab = item.value"
        >{{ item.label }}</button
      >
    </div>

    <div v-if="tab === 'group'" v-loading="groups.state.loading" class="picker-list">
      <label v-for="group in groups.state.groups" :key="group.key" class="group-row">
        <el-checkbox
          :model-value="isChecked(group)"
          :indeterminate="isPartial(group)"
          :disabled="!group.count"
          @change="toggleGroup(group, Boolean($event))"
        >
          {{ group.name }}<small v-if="group.custom">自定义</small>
        </el-checkbox>
        <span>{{ group.count }} 家</span>
      </label>
      <p v-if="!groups.state.loading && !groups.state.groups.length" class="picker-note"
        >暂无分组</p
      >
    </div>

    <div v-else-if="tab === 'search'">
      <div class="search-row">
        <el-input v-model="keyword" placeholder="机构名称或编码" clearable @keyup.enter="search" />
        <el-button type="primary" :loading="searching" @click="search">查询</el-button>
      </div>
      <div class="picker-list">
        <label v-for="org in found" :key="org.orgCode" class="group-row">
          <el-checkbox
            :model-value="selected.has(org.orgCode)"
            :disabled="excluded.has(org.orgCode)"
            @change="$event ? add([org]) : remove([org])"
            >{{ org.orgName }}</el-checkbox
          >
          <span>{{ excluded.has(org.orgCode) ? "已下发过" : org.orgType || "" }}</span>
        </label>
        <p v-if="searched && !found.length" class="picker-note">没有找到机构</p>
      </div>
    </div>

    <div v-else>
      <el-input
        v-model="pasted"
        type="textarea"
        :rows="5"
        placeholder="粘贴机构全称、简称或机构编码，每行一个，也可以用逗号、顿号隔开"
      />
      <div class="search-row">
        <el-button
          type="primary"
          :disabled="!pasted.trim()"
          :loading="matching"
          @click="matchPasted"
          >匹配并加入</el-button
        >
        <el-button :loading="matching" @click="fileInput?.click()">导入 Excel</el-button>
        <input ref="fileInput" type="file" accept=".xlsx,.xls,.csv" hidden @change="importFile" />
      </div>
      <p class="picker-note">
        Excel 取第一个工作表，读取“机构名称”或“机构编码”列；没有这两列时读取第一列。
      </p>
    </div>

    <div v-if="unmatched.length" class="unmatched">
      <div>以下 {{ unmatched.length }} 个名称没有匹配到可选机构，请核对后手动选择：</div>
      <p>{{ unmatched.join("、") }}</p>
      <button type="button" @click="emit('update:unmatched', [])">知道了</button>
    </div>

    <div class="picked-head">
      <span>已选 {{ modelValue.length }} 家</span>
      <button v-if="modelValue.length" type="button" @click="emit('update:modelValue', [])"
        >清空</button
      >
    </div>
    <div class="picked">
      <span v-for="org in modelValue" :key="org.orgCode"
        >{{ org.orgName
        }}<button type="button" :aria-label="`移除${org.orgName}`" @click="remove([org])"
          >×</button
        ></span
      >
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { computed, ref } from "vue";
  import { ElMessage } from "element-plus";
  import { normalizePageResult, recognizeOrgs, searchOrg } from "../services/api";
  import { currentRoleType } from "../services/user";
  import type { Org } from "../types";
  import type { OrgGroups, PickerGroup } from "../hooks/useOrgGroups";

  const props = withDefaults(
    defineProps<{
      modelValue: Org[];
      groups: OrgGroups;
      /** 没有匹配到的名称，正文识别的结果也显示在这里。 */
      unmatched?: string[];
      /** 不能选择的单位编码（已经收到过这条通报）。 */
      exclude?: string[];
      /** 除机构外还可以选的单位，如抄送时的科技司。 */
      extra?: Org[];
    }>(),
    { unmatched: () => [], exclude: () => [], extra: () => [] },
  );
  const emit = defineEmits<{
    (event: "update:modelValue", value: Org[]): void;
    (event: "update:unmatched", value: string[]): void;
  }>();

  const tabs = [
    { label: "选择分组", value: "group" },
    { label: "搜索机构", value: "search" },
    { label: "导入/粘贴", value: "import" },
  ];
  const tab = ref("group");
  const keyword = ref("");
  const searching = ref(false);
  const searched = ref(false);
  const found = ref<Org[]>([]);
  const pasted = ref("");
  const matching = ref(false);
  const fileInput = ref<HTMLInputElement>();

  const selected = computed(() => new Set(props.modelValue.map((org) => org.orgCode)));
  const excluded = computed(() => new Set(props.exclude));

  const pickable = (group: PickerGroup) =>
    (group.orgs || []).filter((org) => !excluded.value.has(org.orgCode));
  const countSelected = (group: PickerGroup) =>
    pickable(group).filter((org) => selected.value.has(org.orgCode)).length;
  const isChecked = (group: PickerGroup) => {
    const count = countSelected(group);
    return count > 0 && count === pickable(group).length;
  };
  const isPartial = (group: PickerGroup) => {
    const count = countSelected(group);
    return count > 0 && count < pickable(group).length;
  };

  /** 返回实际新增的数量。 */
  function add(orgs: Org[]) {
    const known = new Set(selected.value);
    const fresh = orgs.filter((org) => {
      if (!org?.orgCode || known.has(org.orgCode) || excluded.value.has(org.orgCode)) return false;
      known.add(org.orgCode);
      return true;
    });
    if (fresh.length) {
      emit("update:modelValue", [
        ...props.modelValue,
        ...fresh.map(({ orgCode, orgName, orgType, csrcRegionName }) => ({
          orgCode,
          orgName,
          orgType,
          csrcRegionName,
        })),
      ]);
    }
    return fresh.length;
  }

  function remove(orgs: Org[]) {
    const codes = new Set(orgs.map((org) => org.orgCode));
    emit(
      "update:modelValue",
      props.modelValue.filter((org) => !codes.has(org.orgCode)),
    );
  }

  async function toggleGroup(group: PickerGroup, checked: boolean) {
    const orgs = await props.groups.orgsOf(group);
    if (!checked) remove(orgs);
    else if (!add(orgs)) ElMessage.info(`“${group.name}”里没有可以加入的机构`);
  }

  async function search() {
    const word = keyword.value.trim();
    if (!word) {
      ElMessage.warning("请输入机构名称或编码");
      return;
    }
    searching.value = true;
    try {
      const { rows } = normalizePageResult(
        await searchOrg({
          keyword: word,
          roleType: currentRoleType(),
          pageNum: 1,
          pageSize: 100,
        }),
      );
      const bureaus = props.groups.state.groups.find((g) => g.name === "所有证监局")?.orgs || [];
      found.value = [
        ...[...props.extra, ...bureaus].filter((org) => org.orgName.includes(word)),
        ...(rows as Org[]),
      ];
      searched.value = true;
    } finally {
      searching.value = false;
    }
  }

  async function match(names: string[]) {
    matching.value = true;
    try {
      const extra = props.extra.filter((org) => names.includes(org.orgName));
      const rest = names.filter((name) => !extra.some((org) => org.orgName === name));
      const result = rest.length
        ? await recognizeOrgs({ names: rest })
        : { orgs: [], unmatched: [] };
      const added = add([...extra, ...(result.orgs || [])]);
      emit("update:unmatched", result.unmatched || []);
      ElMessage[added ? "success" : "info"](`新加入 ${added} 家机构`);
    } finally {
      matching.value = false;
    }
  }

  async function matchPasted() {
    const names = pasted.value
      .split(/[\r\n\t,，、;；]+/)
      .map((name) => name.trim())
      .filter(Boolean);
    if (!names.length) return;
    await match(names);
    pasted.value = "";
  }

  async function importFile(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = "";
    if (!file) return;
    let rows: string[][];
    try {
      const { read, utils } = await import("xlsx");
      const book = read(await file.arrayBuffer());
      rows = utils
        .sheet_to_json<any[]>(book.Sheets[book.SheetNames[0]], { header: 1, defval: "" })
        .map((row) => row.map((cell) => String(cell).trim()));
    } catch {
      ElMessage.error("文件无法读取，请确认是 Excel 文件");
      return;
    }
    const isHeader = (cell: string) => /^机构(名称|全称|简称|编码|代码)$/.test(cell);
    const headerRow = rows.findIndex((row) => row.some(isHeader));
    const header = headerRow < 0 ? [] : rows[headerRow];
    // 有编码列时优先用编码，避免重名
    const byCode = header.findIndex((cell) => /编码|代码/.test(cell) && isHeader(cell));
    const byName = header.findIndex(isHeader);
    const names = rows
      .slice(headerRow + 1)
      .map((row) => (headerRow < 0 ? row[0] : (byCode >= 0 && row[byCode]) || row[byName]))
      .filter(Boolean);
    if (!names.length) {
      ElMessage.warning("文件里没有机构名称");
      return;
    }
    await match(names);
  }
</script>

<style lang="scss" scoped>
  .picker-tabs {
    display: flex;
    margin-bottom: 10px;
    border-bottom: 1px solid #e4e9f2;

    button {
      flex: 1;
      height: 34px;
      padding: 0;
      border: 0;
      border-bottom: 2px solid transparent;
      background: transparent;
      color: #606266;
      font: inherit;
      cursor: pointer;

      &.active {
        border-bottom-color: #3573f3;
        color: #3573f3;
        font-weight: 700;
      }
    }
  }

  .picker-list {
    max-height: 300px;
    min-height: 60px;
    overflow: auto;
  }

  .group-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
    padding: 2px 10px;
    border-bottom: 1px solid #f0f3f8;

    :deep(.el-checkbox) {
      min-width: 0;
      height: auto;
      min-height: 32px;
      white-space: normal;
    }

    small {
      margin-left: 6px;
      color: #909399;
    }

    > span {
      flex: none;
      color: #7b8794;
      font-size: 12px;
    }
  }

  .search-row {
    display: flex;
    gap: 8px;
    margin: 8px 0;

    :deep(.el-button + .el-button) {
      margin-left: 0;
    }
  }

  .picker-note {
    margin: 6px 0;
    color: #7b8794;
    font-size: 12px;
    line-height: 18px;
  }

  .unmatched {
    margin-top: 10px;
    padding: 8px 10px;
    border: 1px solid #f5d9a8;
    border-radius: 4px;
    background: #fff9ec;
    color: #7a5200;
    font-size: 12px;
    line-height: 18px;

    p {
      max-height: 90px;
      margin: 4px 0;
      overflow: auto;
      font-weight: 600;
    }
  }

  .picked-head {
    display: flex;
    justify-content: space-between;
    margin: 12px 0 6px;
    color: #303133;
    font-weight: 700;
  }

  .picked-head button,
  .unmatched button {
    padding: 0;
    border: 0;
    background: transparent;
    color: #1664ff;
    font: inherit;
    font-weight: 400;
    cursor: pointer;
  }

  .picked {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    max-height: 200px;
    min-height: 60px;
    padding: 8px;
    align-content: flex-start;
    overflow: auto;
    border: 1px solid #dfe6f1;
    border-radius: 4px;
    background: #f9fbfe;

    span {
      padding: 0 4px 0 8px;
      border-radius: 3px;
      background: #edf4ff;
      color: #2b5fc4;
      font-size: 12px;
      line-height: 24px;
    }

    button {
      padding: 0 4px;
      border: 0;
      background: transparent;
      color: inherit;
      cursor: pointer;
    }
  }
</style>
