import { defineComponent, ref, onMounted, nextTick } from "vue";
import { isFunction, omit } from "lodash-es";
import { querySources } from "../../service";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "DataSourceSelect",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
    beforeNodeSelect: {
      type: Function,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, slots }) {
    const { t } = useI18n();
    const options = ref<any[]>([]);
    const lastSelectId = ref();
    const datasource = computed({
      get() {
        return props.modelValue;
      },
      set() {
        // 此处是为了实现选中前检查的效果
        return;
      },
    });

    const transNode = (node) => {
      let finalNode;
      let dataSourceChildren = [];
      let groupChildren = [];

      if (node.dataSourceList) {
        dataSourceChildren = node.dataSourceList.map((item) => ({
          ...item,
          label: item.dataSourceName,
          value: item.id,
        }));
      }

      if (node.groupList) {
        groupChildren = node.groupList.map(transNode);
      }

      finalNode = omit(node, ["groupList", "dataSourceList"]);
      finalNode.label = node.groupName;
      finalNode.value = node.id;
      finalNode.disabled = true;
      finalNode.children = [...groupChildren, ...dataSourceChildren];

      return finalNode;
    };

    const getSourceOptions = async () => {
      const data = await querySources();

      options.value = data.map(transNode);
    };

    const handleSelect = async (id) => {
      const doSelect = () => {
        lastSelectId.value = id;
        emit("update:modelValue", id);
      };

      // 点击节点时，选中前的回调，返回true则正常切换
      if (lastSelectId.value && isFunction(props.beforeNodeSelect)) {
        const canSelect = await props.beforeNodeSelect(id);
        if (!canSelect) {
          nextTick(() => {
            emit("update:modelValue", lastSelectId.value);
          });
        } else {
          doSelect();
        }
      } else {
        doSelect();
      }
    };

    onMounted(() => {
      getSourceOptions();
    });

    return () => {
      return (
        <div class="rs-datasource-select">
          <div class="header">
            <div>{t("reportSubject.dataSourceSelect.title")}</div>
            <div class="tip">{slots.tip?.()}</div>
          </div>
          <kui-tree-select
            v-model={datasource.value}
            data={options.value}
            filterable={true}
            clearable
            onChange={handleSelect}
            default-expand-all
          />
        </div>
      );
    };
  },
});
