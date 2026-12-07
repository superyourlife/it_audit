import { computed, defineComponent, h, Ref, ref } from "vue";
import { ElPopover } from "element-plus";
import { Search } from "@szkingdom.koca/icons-vue";
import "@szkingdom.koca/ui/theme-chalk/kui-icon-picker.css";
import { useRenderIcon } from "../../utils/useRenderIcon";
import { useI18n } from "@szkingdom.koca/template/hooks";

const pageSize = 70;

export default defineComponent({
  name: "IconPicker",
  props: {
    modelValue: {
      type: Object,
      default: () => ({}),
    },
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit, attrs }) {
    const { t } = useI18n();
    const popper = ref<InstanceType<typeof ElPopover>>();
    const currentIndex = ref(1);
    const keywords = ref("");
    const namespace = ref("");
    const { iconMap, renderIcon } = useRenderIcon();

    const namespaceList = Object.keys(iconMap).map((i) => ({
      label: i,
      value: i,
    }));

    const originIconList = Object.keys(iconMap).reduce((arr, namespace) => {
      const iconList = Object.entries(iconMap[namespace]).map((entry) => ({
        namespace,
        name: entry[0],
        component: entry[1],
      }));
      arr.push(...iconList);
      return arr;
    }, [] as any);

    const displayIconList = computed(() => {
      let list = originIconList;
      if (namespace.value) {
        list = list.filter(
          (icon) => icon.namespace.toLowerCase().indexOf(namespace.value.toLowerCase()) > -1,
        );
      }
      if (keywords.value) {
        list = list.filter(
          (icon) => icon.name.toLowerCase().indexOf(keywords.value.toLowerCase()) > -1,
        );
      }
      return list;
    });

    const currentRenderList = computed(() => {
      const offset = pageSize * (currentIndex.value - 1);
      return displayIconList.value.slice(offset, offset + pageSize);
    });

    const val: Ref<any> = computed(() => {
      if (
        props.modelValue.namespace in iconMap &&
        props.modelValue.name in iconMap[props.modelValue.namespace]
      ) {
        return props.modelValue;
      }
      return null;
    });

    const hasValue: Ref<boolean> = computed(() => !!val.value);

    const handlePickIcon = (icon) => {
      if (!icon) {
        emit("update:modelValue", icon);
        return;
      }
      emit("update:modelValue", {
        namespace: icon.namespace,
        name: icon.name,
        color: props.modelValue.color,
      });
      popper.value?.hide();
    };

    // 渲染图标列表
    const renderIconList = () => (
      <>
        <div class="picker-search-input">
          <kui-input
            v-model={keywords.value}
            style="width: 100%"
            size="small"
            placeholder={t('reportDashboard.setters.iconPicker.searchIcon')}
            suffix-icon={Search}
            clearable
          >
            {{
              prepend: () => {
                return (
                  <kui-select
                    v-model={namespace.value}
                    placeholder={t('reportDashboard.setters.iconPicker.iconNamespace')}
                    size="small"
                    options={namespaceList}
                    style="width: 120px;"
                    teleported={false}
                    clearable={true}
                  />
                );
              },
            }}
          </kui-input>
        </div>
        {displayIconList.value.length > 0 ? (
          <el-scrollbar tag="ul" class="icon-panel-scroll" wrapClass="kui-icon-picker__wrap">
            {currentRenderList.value.map((icon) => (
              <li
                key={`${icon.namespace}_${icon.name}`}
                class={[
                  hasValue.value &&
                    val.value!.namespace === icon.namespace &&
                    val.value!.name === icon.name &&
                    "current",
                ]}
                style="overflow: hidden; padding: 6px;"
                onClick={() => handlePickIcon(icon)}
              >
                {h(icon.component)}
              </li>
            ))}
          </el-scrollbar>
        ) : (
          <kui-empty image style="margin-top: 8px;" />
        )}
        <kui-pagination
          pageSize={pageSize}
          total={displayIconList.value.length}
          layout="prev, pager, next"
          small
          onCurrentChange={(val) => (currentIndex.value = val)}
        />
      </>
    );

    return () => {
      return (
        <ElPopover
          ref={popper}
          popperClass="kui-icon-picker-popover kui-popper"
          trigger="click"
          placement="bottom-end"
          persistent={false}
          v-slots={{
            reference: () => {
              const IconComp: any = hasValue.value ? (
                renderIcon(val.value, {
                  ...props.model,
                  iconSize: 18,
                })
              ) : (
                <kui-button
                  icon={Search}
                  text={t('reportDashboard.setters.iconPicker.selectIcon')}
                  size="small"
                  type="text"
                  stop-click={false}
                />
              );
              return (
                <div class="icon-setter-trigger">
                  <IconComp />
                </div>
              );
            },
            default: renderIconList,
          }}
        />
      );
    };
  },
});
