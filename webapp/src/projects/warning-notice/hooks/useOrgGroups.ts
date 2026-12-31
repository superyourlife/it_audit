import { onMounted, reactive } from "vue";
import {
  getGroupDetail,
  normalizePageResult,
  queryDefaultGroups,
  queryGroupPage,
  unwrapResponseData,
} from "../services/api";
import type { Org } from "../types";

export interface PickerGroup {
  key: string;
  name: string;
  count: number;
  /** 自定义分组的机构在勾选时才加载。 */
  orgs?: Org[];
  custom?: boolean;
}

/** 可选的机构分组：系统默认分组在前，本人自定义的分组在后。下发和抄送共用一份。 */
export function useOrgGroups() {
  const state = reactive({ loading: false, groups: [] as PickerGroup[] });

  const load = async () => {
    state.loading = true;
    try {
      const [defaults, custom] = await Promise.all([
        queryDefaultGroups(),
        queryGroupPage({ pageNum: 1, pageSize: 200 }).then((res) => normalizePageResult(res).rows),
      ]);
      state.groups = [
        ...defaults.map((group) => ({
          key: `default:${group.groupName}`,
          name: group.groupName,
          count: group.orgs?.length || 0,
          orgs: group.orgs || [],
        })),
        ...custom.map((group: any) => ({
          key: `custom:${group.groupId}`,
          name: String(group.groupName),
          count: Number(group.orgCount || 0),
          custom: true,
        })),
      ];
    } finally {
      state.loading = false;
    }
  };

  const orgsOf = async (group: PickerGroup): Promise<Org[]> => {
    if (!group.orgs) {
      const detail = unwrapResponseData(await getGroupDetail(group.key.slice("custom:".length)));
      group.orgs = detail.orgs || [];
    }
    return group.orgs || [];
  };

  onMounted(load);
  return { state, orgsOf };
}

export type OrgGroups = ReturnType<typeof useOrgGroups>;
