/*
 * @Author: luoguo
 * @Date: 2025-06-27 13:32:58
 * @LastEditTime: 2025-06-27 13:34:40
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";
import ProcessDetailCom from "../process-detail-com";
import { useQueryData } from "/@/projects/admin-workflow-new/views/run-management/hooks/useQueryData";
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { PROCESS_CARD_LIST } from "/@/projects/admin-workflow-new/views/run-management/const";

export default defineComponent({
  name: "ProcessDetailFromApply",
  components: { ProcessDetailCom },
  setup() {
    const processDetailComRef = ref();
    const { title, processInstanceId } = useQueryData();

    return () => (
      <process-detail-com
        ref={processDetailComRef}
        title={title.value}
        formQueryParams={{
          url: ApiList.processInstanceDetail,
          processStatus: PROCESS_CARD_LIST.PROCESS_CC,
          processInstanceId: processInstanceId.value,
        }}
        process-instance-id={processInstanceId.value}
        show-process-status={true}
      ></process-detail-com>
    );
  },
});
