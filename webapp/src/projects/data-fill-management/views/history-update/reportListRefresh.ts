import { readonly, ref } from "vue";

const revision = ref(0);

export const reportListRevision = readonly(revision);

export function markReportListForRefresh() {
  revision.value += 1;
}
