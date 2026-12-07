import { defineComponent } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
export default defineComponent({
  name: "ProcessProxyLog",
  setup() {
    const operationMap = {
      CREATE: "创建",
      DELETE: "删除",
      UPDATE: "更新",
    };
    const formProp = {
      resetNum: 1,
      btns: [
        {
          key: "reset",
          type: "default",
          text: "重置",
          icon: null,
        },
        {
          key: "collapsed",
          type: "default",
          text: "更多搜索",
        },
      ],
      model: {
        processDefinitionName: "",
        delegateTime: [],
      },
      items: [
        {
          prop: "processDefinitionName",
          label: "流程名称",
          moldProps: {
            clearable: true,
          },
        },
        {
          mold: "kui-date",
          prop: "delegateTime",
          label: "代理时间",
          width: 350,
          moldProps: {
            clearable: true,
            type: "datetimerange",
          },
        },
      ],
    };

    const tableProp = {
      items: [
        {
          label: "代理配置ID",
          prop: "delegateId",
          minWidth: 320,
        },
        {
          label: "操作类型",
          prop: "operation",
          minWidth: 100,
          formatter: (row) => {
            return operationMap[row.operation] || row.operation;
          },
        },
        {
          label: "操作人",
          prop: "principalName",
          minWidth: 100,
        },
        {
          label: "操作时间",
          prop: "createTime",
          minWidth: 200,
        },
        {
          label: "委托人",
          prop: "principalName",
          minWidth: 100,
        },
        {
          label: "代理流程",
          prop: "procDefName",
          minWidth: 150,
        },
        {
          label: "代理人",
          prop: "assigneeName",
          minWidth: 100,
        },
        {
          label: "开始时间",
          prop: "startTime",
          minWidth: 200,
        },
        {
          label: "结束时间",
          prop: "endTime",
          minWidth: 200,
        },
      ],
    };

    const pageRef = ref(null);
    function handleQueryPage() {
      pageRef.value?.formQueryPage();
    }

    return () => (
      <page-wrapper content-full-height fixed-height>
        <kui-page
          ref={pageRef}
          query-url={apiList.delegateLogPage}
          form-prop={formProp}
          table-prop={tableProp}
          onQueryPage={handleQueryPage}
          remote-pagi
        ></kui-page>
      </page-wrapper>
    );
  },
});
