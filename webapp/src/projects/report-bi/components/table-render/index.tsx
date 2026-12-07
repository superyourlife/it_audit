import { defineComponent, ref, onMounted, nextTick, getCurrentInstance, computed } from "vue";
import apiList from "/@/projects/report-bi/api";
import ListTable from "/@/projects/report-bi/components/list-table";
import PivotTable from "/@/projects/report-bi/components/pivot-table";
import FormRender from "/@/projects/report-bi/components/form-render";
import { useFields } from "/@/projects/report-bi/utils";
import "./index.scss";

export default defineComponent({
  name: "TableRender",
  props: {
    id: {
      type: String,
      default: "",
    },
    state: {
      type: Object,
      default: null,
    },
    type: {
      type: String,
      default: "adhoc", // 可选值：adhoc, pivot
      validator: (value: string) => ["adhoc", "pivot"].includes(value),
    },
    initFormState: {
      type: Object,
    },
  },
  setup(props, { attrs }) {
    const { $http } = getCurrentInstance()?.proxy as any;
    const state = ref<any>(null);
    const table = ref<any>(null);
    const { optionsList, signal } = useFields(computed(() => state.value?.dataset));

    const getValidFilterData = async (obj = {}) => {
      await signal;
      const validKeys = optionsList.value.map((i) => i.value);
      return Object.keys(obj).reduce((newObj, key) => {
        if (validKeys.includes(key)) {
          newObj[key] = obj[key];
        }
        return newObj;
      }, {});
    };

    const getData = async () => {
      try {
        // 预览逻辑
        if (props.state) {
          state.value = props.state;
        } else if (props.id) {
          const { data } = await $http.get(apiList.getMeta, {
            id: props.id,
            biType: props.type === "adhoc" ? "AD_HOC" : "PIVOT_TABLE",
          });
          if (!data) return;
          state.value = data;
        }
        await nextTick();
        const form = await getValidFilterData(props.initFormState);
        table.value.getData(form);
      } catch (e) {
        // ignore
      }
    };

    const handleSearch = async (data) => {
      const form = await getValidFilterData(data);
      table.value.getData(form);
    };

    onMounted(() => {
      getData();
    });

    return () => {
      if (!state.value) return;

      // 根据类型选择不同的表格组件
      const TableComponent = props.type === "adhoc" ? ListTable : PivotTable;

      return (
        <div class="report-bi-renderer">
          {!!state.value.filterForm && (
            <div style="margin-bottom: 8px;">
              <FormRender
                schema={state.value.filterForm}
                onSubmit={handleSearch}
                initFormState={props.initFormState}
              />
            </div>
          )}
          <div class="report-bi-renderer__table">
            <TableComponent ref={table} state={state.value} {...attrs} />
          </div>
        </div>
      );
    };
  },
});
