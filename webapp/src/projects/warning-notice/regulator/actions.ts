import { ElMessage, ElMessageBox } from "element-plus";
import {
  archiveNotice,
  previewWithdraw,
  terminateSchedule,
  urgeNotice,
  withdrawNotice,
} from "../services/api";

const confirm = (message: string, title: string, confirmButtonText: string) =>
  ElMessageBox.confirm(message, title, { type: "warning", confirmButtonText }).then(
    () => true,
    () => false,
  );

/** 撤回前写明影响范围，确认后撤回。返回是否已撤回。 */
export async function confirmWithdraw(noticeId: string) {
  const { orgCount, feedbackCount, childCount } = await previewWithdraw(noticeId);
  const children = childCount ? `${childCount} 条后续通报（再次下发、转发）会一起撤回，` : "";
  const yes = await confirm(
    `${children}共影响 ${orgCount} 家机构，其中 ${feedbackCount} 家已提交反馈。` +
      "撤回后，这些机构看不到通报，阅读记录、反馈内容、反馈附件和审核意见会全部删除，不能恢复。通报转为草稿，可以编辑后重新下发。",
    "撤回通报",
    "确认撤回",
  );
  if (!yes) return false;
  await withdrawNotice(noticeId);
  ElMessage.success("已撤回，通报已转为草稿");
  return true;
}

export async function confirmArchive(noticeId: string, unfinished: number) {
  const yes = await confirm(
    (unfinished ? `还有 ${unfinished} 家机构没有完成，关闭后不能再反馈，也不能再审核。` : "") +
      "关闭后通报状态为“已归档”，不能重新打开。",
    "关闭流程",
    "确认关闭",
  );
  if (!yes) return false;
  await archiveNotice(noticeId);
  ElMessage.success("流程已关闭，通报已归档");
  return true;
}

export async function confirmTerminate(scheduleId: string) {
  const yes = await confirm(
    "终止后不再生成新的通报，也不能恢复运行。已经下发的通报不受影响。",
    "终止定时任务",
    "确认终止",
  );
  if (!yes) return false;
  await terminateSchedule(scheduleId);
  ElMessage.success("定时任务已终止");
  return true;
}

/** 催办未反馈的机构，不传 receiptIds 时催办全部。 */
export async function urge(noticeId: string, receiptIds: string[] = []) {
  const count = await urgeNotice(noticeId, receiptIds);
  ElMessage.success(`已催办 ${count} 家机构`);
}
