import { getCurrentInstance, ref, onMounted, computed, provide } from "vue";

interface IReportSubjectConf {
  id: string;
  labelField: string;
  valueField: string;
}

const moduleName =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX?.REPORT_BI_URL_PREFIX || "";

// 对于一些组件选项，提供选取数据主题对接选项数据的能力
export function useReportSubject(props, propsKey, fallbackKey = "options") {
  const { $http } = getCurrentInstance()?.proxy!;
  const options = ref<any>([]);

  const reportSubjectConfig = computed<IReportSubjectConf>(() => {
    return props[propsKey] || {};
  });

  const finalOptions = computed(() => {
    if (!reportSubjectConfig.value.id) {
      return props[fallbackKey];
    }
    return options.value;
  });

  const getData = async () => {
    if (!reportSubjectConfig.value.id) return;
    const { data } = await $http.post(moduleName + "report/subject/run", {
      id: reportSubjectConfig.value.id,
      params: {},
      filterParams: {},
      pageParam: {},
    });
    const { fields, rows } = data;
    const labelKeyIndex = fields.findIndex((i) => i.id === reportSubjectConfig.value.labelField);
    const valueKeyIndex = fields.findIndex((i) => i.id === reportSubjectConfig.value.valueField);
    const seen = new Set();
    options.value = rows
      ?.map((subArr) => ({
        label: subArr[labelKeyIndex],
        value: subArr[valueKeyIndex],
      }))
      .filter((item) => {
        if (seen.has(item.value)) return false;
        seen.add(item.value);
        return true;
      });
  };

  onMounted(() => {
    getData();
  });

  return {
    options: finalOptions,
  };
}

// 在设计器初始化时获取数据主题数据
export function useInitReportSubject() {
  const reportSubjectTreeData = ref<any>([]);
  const { $http } = getCurrentInstance()?.proxy!;

  const getData = async () => {
    const { data } = await $http.post(moduleName + "report/subject/group/tree/query", {});
    const dfs = (node) => {
      return {
        label: node.groupName,
        value: node.id,
        children: [
          ...node.groupList?.map((group) => dfs(group)),
          ...node.subjectList?.map((i) => ({
            isLeaf: true,
            label: i.subjectName,
            value: i.id,
          })),
        ],
      };
    };
    reportSubjectTreeData.value = dfs(data[0])?.children;
  };

  onMounted(() => {
    getData();
  });

  provide("reportSubjectTreeData", reportSubjectTreeData);

  return {
    reportSubjectTreeData,
  };
}
