import { defineComponent, ref, shallowRef, onBeforeMount } from "vue";
import { FieldDataType } from "../../constants";
import "./index.scss";
import SvgIcon from "../icon";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DataPreview",
  props: {
    loadData: {
      type: Function,
    },
    autoLoad: {
      type: Boolean,
      default: false,
    },
    beforeLoadTip: {
      type: String,
      default: "",
    },
    tableHeight: {
      type: Number,
      default: 0,
    },
  },
  emits: ["load"],
  setup(props, { emit, slots, expose }) {
    const { t } = useI18n();
    const total = ref(100);
    const loading = ref(false);
    const items = ref<any[]>([]);
    const list = shallowRef<any[]>([]);
    const hasLoaded = ref(false);

    const transToTableItems = (fields) => {
      const fieldTypeIconMap = {
        [FieldDataType.TEXT]: <SvgIcon name='text' />,
        [FieldDataType.DATE]: <SvgIcon name='date' />,
        [FieldDataType.NUMBER]: <SvgIcon name='number' />,
        [FieldDataType.INTEGER]: <SvgIcon name='integer' />,
        [FieldDataType.OBJECT]: <SvgIcon name='object' />,
        [FieldDataType.ARRAY]: <SvgIcon name='array' />,
      };

      return fields.map((field) => {
        const label = field.fieldName || field.sourceFieldName;
        const type = field.fieldType || field.sourceFieldType;
        const item: Record<string, any> = {
          prop: field.fieldName,
          label,
          renderCell(_, val) {
            return val === null ? "null" : val;
          },
        };
        item.renderHeader = () => {
          const Icon = fieldTypeIconMap[type];
          return (
            <div class='table-header-column'>
              <kui-icon
                size={12}
                data={fieldTypeIconMap[type]}
              >
                <Icon />
              </kui-icon>
              <span>{label}</span>
            </div>
          );
        };

        return item;
      });
    };

    const transToTableList = (datas, fields) => {
      return datas.map((arr) => {
        return arr.reduce((rowObject, item, index) => {
          rowObject[fields[index].fieldName] = item;
          return rowObject;
        }, {});
      });
    };

    const coreTrans = (data) => {
      items.value = transToTableItems(data.fields);
      list.value = transToTableList(data.rows, data.fields);
    };

    const loadData = async (data?) => {
      if (data) {
        coreTrans(data);
        hasLoaded.value = true;
      } else {
        try {
          loading.value = true;

          const data = await (props.loadData as Function)({
            total: total.value,
          });

          coreTrans(data);
          emit("load", data);
          hasLoaded.value = true;
        } catch (error) {
          return Promise.reject();
        } finally {
          loading.value = false;
        }
      }
    };

    const onRefresh = () => {
      loadData();
    };

    const clearData = () => {
      items.value = [];
      list.value = [];
      hasLoaded.value = false;
    };

    onBeforeMount(() => {
      if (props.autoLoad) {
        loadData();
      }
    });

    expose({
      loadData,
      clearData,
    });

    return () => {
      const shouldShowTip = props.beforeLoadTip && !hasLoaded.value;
      return shouldShowTip ? (
        <kui-empty
          image
          empty-text={props.beforeLoadTip}
        />
      ) : (
        <div class='data-preview-box'>
          <div class='toolbar'>
            <div class='total-setter'>
              <span class='label'>{t("reportSubject.dataPreview.showRows")}</span>
              <kui-number
                v-model={total.value}
                controls={false}
                width='80px'
                step-strictly
                controls-position='right'
              />
              <span
                class='refresh'
                onClick={onRefresh}
              >
                <SvgIcon name='refresh' />
              </span>
            </div>
            {slots?.toolbar?.()}
          </div>
          <kui-table
            data={list.value}
            items={items.value}
            loading={loading.value}
            scrollbar-always-on={true}
            use-virtual
            use-column-virtual
            height={props.tableHeight || "100%"}
          />
        </div>
      );
    };
  },
});
