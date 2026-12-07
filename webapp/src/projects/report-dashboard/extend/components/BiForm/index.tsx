import { defineComponent, getCurrentInstance, ref, watch, onMounted, nextTick } from "vue";
import { cloneDeep } from "lodash-es";
import { useRoute } from "vue-router";
import { emitSearch } from "/@/projects/report-dashboard/utils/useEvents";
import { isEmpty, passProps } from "@/projects/report-dashboard/utils";
import { IBiFormItem } from "@/projects/report-dashboard/types";
import { useVarsStoreWithOut } from "@/projects/report-dashboard/store/varsStore";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

const moduleName =
  (window as any).__PRODUCTION__KOCA__CONF__?.MODULE_API_PREFIX?.REPORT_BI_URL_PREFIX || "";

const defaultMoldOptions = {
  select: {
    clearable: true,
  },
  date: {
    clearable: true,
  },
};

export default defineComponent({
  name: "BiForm",
  props: {
    config: {
      type: Object,
      default: () => ({}),
    },
    width: {
      type: Number,
      default: 0,
    },
    height: {
      type: Number,
      default: 0,
    },
  },
  emits: [],
  setup(props, { emit, slots, expose }) {
    const { t } = useI18n();
    const router = useRoute();
    const formRef = ref();
    const model = ref({});
    const items = ref<IBiFormItem[]>(props.config?.items || []);
    const { $http } = getCurrentInstance()?.proxy!;
    const varsStore = useVarsStoreWithOut();

    const queryOptions = async (config) => {
      const { data } = await $http.post(moduleName + "report/subject/run", {
        id: config.bi_dataset,
        params: {},
        filterParams: {},
        pageParam: {
          pageNum: 1,
          pageSize: 1000,
        },
      });
      const { fields, rows } = data;
      const labelKeyIndex = fields.findIndex((i) => i.id === config.bi_labelField);
      const valueKeyIndex = fields.findIndex((i) => i.id === config.bi_valueField);
      const seen = new Set();
      return rows
        .map((subArr) => ({
          label: subArr[labelKeyIndex],
          value: subArr[valueKeyIndex],
        }))
        .filter((item) => {
          if (seen.has(item.value)) return false;
          seen.add(item.value);
          return true;
        });
    };

    const reset = () => {
      model.value = {};
    };

    const handleSearch = async () => {
      await formRef.value.validate();
      // 计算给各个视图发送的参数
      const map = {};
      for (const item of items.value) {
        const { controls = {} } = item || {};
        Object.keys(controls).forEach((nodeId) => {
          if (!map[nodeId]) {
            map[nodeId] = [];
          }
          if (item.prop && !isEmpty(model.value[item.prop])) {
            map[nodeId].push({
              id: controls[nodeId],
              value: model.value[item.prop],
              label: item.label,
              operator: item.operator || "equal",
              type: "LITERAL",
            });
          }
        });
      }
      // 直接调用 varsStore 更新状态
      varsStore.setVars(
        items.value.reduce(
          (o, item) => {
            o[item.label] = model.value[item.prop];
            return o;
          },
          {
            emitMap: map,
          },
        ),
      );
      // 部分视图在updateVars后才触发条件渲染，因此nextTick之后emit事件
      nextTick(() => {
        Object.entries(map).forEach(([nodeId, params]) => {
          emitSearch(nodeId, params);
        });
      });
    };

    watch(
      () => props.config.items,
      async () => {
        const r = cloneDeep(props.config.items || []);
        await Promise.all(
          r.map((i) => {
            if (!isEmpty(i.bi_defaultVal)) {
              if (
                (i.mold === "select" && i.multiple === true) ||
                (i.mold === "date" && i.type?.indexOf?.("range") > -1)
              ) {
                model.value[i.prop] = i.bi_defaultVal.split(",");
              } else {
                model.value[i.prop] = i.bi_defaultVal;
              }
            }
            if (i.mold === "select" && i.bi_sourceType === "dataset") {
              return queryOptions(i).then((res) => {
                i.options = res;
                delete i.labelKey;
                delete i.valueKey;
              });
            }
            if (i.mold === "select" && i.bi_sourceType === "manual") {
              i.options = JSON.parse(i.bi_options);
              return Promise.resolve();
            }
            return Promise.resolve();
          }),
        );
        items.value = r.map((i) => {
          return { ...(defaultMoldOptions[i.mold] || {}), ...i };
        });
      },
      { immediate: true },
    );

    onMounted(() => {
      (props.config.items || []).forEach((item) => {
        if (item.prop in router.query) {
          model.value[item.prop] = router.query[item.prop];
        }
      });
      handleSearch();
    });

    expose({
      form: formRef,
      model: model,
      items: items,
      handleSearch,
      reset,
    });

    return () => {
      const rest = passProps(props.config, ["items", "size", "btnDisplay", "model"]);
      const btnDisplay = props.config.btnDisplay || ["search"];
      const size = props.config.size || "small";
      return (
        <div class="bi-form" style={{ height: `${props.height}px`, width: `${props.width}px` }}>
          <kui-form
            ref={formRef}
            items={items.value}
            size={size}
            model={model.value}
            {...rest}
            v-slots={slots}
          />
          <div class="bi-form-btn">
            {btnDisplay.includes("reset") && (
              <kui-button type="default" size={size} onClick={reset}>
                {t("reportDashboard.biForm.reset")}
              </kui-button>
            )}
            {btnDisplay.includes("search") && (
              <kui-button type="primary" size={size} onClick={handleSearch}>
                {t("reportDashboard.biForm.search")}
              </kui-button>
            )}
          </div>
        </div>
      );
    };
  },
});
