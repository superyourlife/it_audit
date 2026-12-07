import { defineComponent } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";

export default defineComponent({
  name: "ReminderLog",
  props: {
    processInstanceId: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const formProp = {
      model: {
        searchKey: "",
      },
      items: [
        {
          prop: "searchKey",
          placeholder: "请输入流程编号、流程名称",
          label: "关键字搜索",
          moldProps: {
            clearable: true,
          },
        },
      ],
    };

    const tableProp = {
      items: [
        {
          prop: "procInstId",
          label: "流程编号",
        },
        {
          prop: "procInstName",
          label: "流程名称",
        },
        {
          prop: "taskName",
          label: "任务名称",
        },
        {
          prop: "operatorName",
          label: "催办操作用户",
        },
        {
          prop: "userName",
          label: "被催办人",
        },
        {
          prop: "createTime",
          label: "催办时间",
        },
      ],
    };
    return () => (
      <page-wrapper content-full-height fixed-height>
        <kui-page
          query-url={apiList.getUrgentList}
          form-prop={formProp}
          table-prop={tableProp}
          autoQuery={true}
          remote-pagi
        ></kui-page>
      </page-wrapper>
    );
  },
});
