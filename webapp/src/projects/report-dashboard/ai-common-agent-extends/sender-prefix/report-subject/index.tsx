import { defineComponent, ref, onMounted, inject } from "vue";
import { set } from "lodash-es";
import { httpClient } from "@szkingdom.koca/template/utils";
import apiList from "/@/projects/report-dashboard/api";
import { useAgentStoreWithOut } from "@/projects/admin-ai-common-agent/store/agent";
import { useConversationStoreWithOut } from "@/projects/admin-ai-common-agent/store/conversation";

const useQueryList = () => {
  const dataList = ref<any[]>([]);

  const treeProps = {
    label: "name",
    value: "id",
    children: "children",
  };

  const dfsProcess = (node) => {
    const newNode: any = {
      id: node.id,
      type: "group",
      name: node.groupName,
    };
    if (Array.isArray(node.groupList)) {
      newNode.children = node.groupList.map((child) => dfsProcess(child));
    }
    newNode.children.push(
      ...node.subjectList.map((i) => ({
        id: i.id,
        type: "dataset",
        name: i.subjectName,
      })),
    );
    return newNode;
  };

  const findName = (id) => {
    let name = "";
    const dfs = (item) => {
      if (item.id === id) {
        name = item.name;
      }
      (item.children || []).forEach(dfs);
    };
    dataList.value.forEach(dfs);
    return name;
  };

  const queryList = async () => {
    const { data } = await httpClient!.get(apiList.dataSetQuery, {});
    dataList.value = [
      ...(data?.[0]?.groupList || []).map((i) => dfsProcess(i)),
      ...(data?.[0]?.subjectList || []).map((i) => ({
        id: i.id,
        type: "dataset",
        name: i.subjectName,
      })),
    ];
  };

  const querySubjectDetail = async (id) => {
    const { data } = await httpClient!.get(apiList.getBiFields, { id });
    const name = findName(id);
    return `
      ### ${name} (id: ${id})
      
      \`\`\`json
      ${JSON.stringify(
        data.filter((i) => i.isShow !== "0"),
        null,
        2,
      )}
      \`\`\`
    `;
  };

  return {
    treeProps,
    dataList,
    queryList,
    querySubjectDetail,
  };
};

export default defineComponent({
  name: "reportSubject",
  setup() {
    const agentStore = useAgentStoreWithOut();
    const conversationStore = useConversationStoreWithOut();
    const { treeProps, dataList, queryList, querySubjectDetail } = useQueryList();
    const assistContext = inject<any>("assistContext");

    const value = ref();

    const handleChange = async (value: string) => {
      let datasetStr = "";
      if (value) {
        datasetStr = await querySubjectDetail(value);
      }
      set(conversationStore, "config.form.dataset", datasetStr);
    };

    onMounted(() => {
      if (assistContext?.datasetId) {
        value.value = assistContext.datasetId.value;
        handleChange(value.value);
      }
      set(conversationStore, "config.form.tenantId", localStorage.getItem("tenantId") || -1);
      queryList();
    });

    return () => {
      const { provider, key } = agentStore.extractAgentProviderAndKey();
      if (provider === "kllpChatflow" && key === "789") {
        return (
          <div class="wor cursor-pointer">
            <kui-tree-select
              props={treeProps}
              data={dataList.value}
              v-model={value.value}
              placeholder="指定数据主题"
              style="width: 120px;"
              size="small"
              onChange={handleChange}
              filterable={true}
              clearable={true}
            />
          </div>
        );
      }
      return null;
    };
  },
});
