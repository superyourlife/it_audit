import { Search } from "@szkingdom.koca/icons-vue";
import { defineComponent, ref } from "vue";
import { useTooltip } from "../../hooks";

export default defineComponent({
  name: "CategoryList",
  props: {
    title: {
      type: String,
      default: "",
    },
    data: {
      type: Array,
      default: () => [],
    },
    placeholder: {
      type: String,
      default: "",
    },
  },
  emits: ["dbclick"],
  setup(props, { emit }) {
    const filterValue = ref("");
    const { renderSingletonToolTip, ToolTip } = useTooltip();

    const filterList = computed(() => {
      const list = props.data as any[];
      const isMatch = (value) => value.includes(filterValue.value);

      return list
        .map((category) => {
          const filterChildren = category.children.filter((item) =>
            isMatch(item.label)
          );

          return {
            ...category,
            children: filterChildren,
          };
        })
        .filter((category) => category.children?.length);
    });

    const onItemDblclick = (item) => {
      emit("dbclick", item);
    };

    return () => {
      return (
        <div class="rs-category-list">
          <div class="title">{props.title}</div>
          <div class="search">
            <kui-input
              v-model={filterValue.value}
              placeholder={props.placeholder}
              suffix-icon={Search}
            />
          </div>
          <div class="main">
            <kui-collapse>
              {filterList.value.map((category) => {
                return (
                  <kui-collapse-item title={category.name} name={category.name}>
                    {category.children.map((item) => {
                      return (
                        <ToolTip
                          class="item"
                          onDblclick={() => onItemDblclick(item)}
                        >
                          <kui-icon size={14} icon={item.icon} />
                          {item.label}
                        </ToolTip>
                      );
                    })}
                  </kui-collapse-item>
                );
              })}
            </kui-collapse>
          </div>
          {renderSingletonToolTip({
            placement: "right",
          })}
        </div>
      );
    };
  },
});
