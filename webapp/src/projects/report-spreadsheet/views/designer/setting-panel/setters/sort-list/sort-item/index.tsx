import { Close } from "@szkingdom.koca/icons-vue";
import { defineComponent, ref } from "vue";
import "./index.scss";

export default defineComponent({
  name: "SortItem",
  props: {
    data: {
      type: Object,
      default: () => ({}),
    },
    title: {
      type: String,
      default: "",
    },
    load: {
      type: Function,
    },
  },
  emits: ["remove", "change"],
  setup(props, { emit }) {
    const treeData = ref([]);
    const items = computed(() => {
      return [
        {
          label: "排序字段",
          prop: "field",
          mold: "tree-select",
          moldProps: {
            lazy: true,
            load: props.load,
            data: treeData.value,
            nodeKey: "code",
            valueKey: "code",
            props: {
              label: "name",
              isLeaf: "leaf",
            },
            onChange() {
              emit("change");
            },
          },
          width: "100%",
        },
        {
          label: "排序规则",
          prop: "order",
          mold: "select",
          options: [
            {
              label: "升序",
              value: "asc",
            },
            {
              label: "降序",
              value: "desc",
            },
          ],
          width: "100%",
          onSelectChange() {
            emit("change");
          },
        },
      ];
    });
    const handleRemove = () => {
      emit("remove");
    };
    return () => {
      return (
        <div class="sort-item">
          <div class="header">
            <div class="title">{props.title}</div>
            <div class="close" onClick={handleRemove}>
              <kui-icon>
                <Close />
              </kui-icon>
            </div>
          </div>
          <div class="content">
            <kui-form
              model={props.data}
              items={items.value}
              size="small"
              labelWidth="60"
              itemWidth="100%"
            ></kui-form>
          </div>
        </div>
      );
    };
  },
});
