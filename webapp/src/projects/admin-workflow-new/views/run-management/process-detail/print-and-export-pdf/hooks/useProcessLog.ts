import { ref, onMounted, getCurrentInstance } from "vue";
import ApiList from "@/projects/admin-workflow-new/url.config";
export function useProcessLog(processInstanceId) {
  const { $http } = getCurrentInstance()?.proxy!;
  const processLog = ref([]);

  async function getProcessLog() {
    const { data } = await $http.get(ApiList.getAllTaskInfo, {
      processInstanceId,
    });

    processLog.value = data.taskInfoIncludeCommentAndAttachments.flatMap((task) =>
      task.taskInstInfos.flatMap((taskInst) =>
        taskInst.comments.map((comment) => ({
          ...task,
          ...taskInst,
          ...comment,
        })),
      ),
    );
  }

  onMounted(() => {
    getProcessLog();
  });

  return {
    processLog,
  };
}
