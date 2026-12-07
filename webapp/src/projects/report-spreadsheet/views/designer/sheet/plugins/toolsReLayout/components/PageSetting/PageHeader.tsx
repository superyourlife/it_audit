import { defineComponent, ref, computed } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import PageHeaderItem from "./components/PageHeaderItem";

const defaultModelFactory = () => ({
  default: {},
  first: {},
  last: {},
  odd: {},
  even: {},
});

export default defineComponent({
  props: {
    modelValue: {
      type: Object,
      default: defaultModelFactory,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const curTab = ref("default");
    const tabOptions = [
      {
        name: "default",
        label: t("menu.page.pageHeader.tabDefault"),
      },
      {
        name: "first",
        label: t("menu.page.pageHeader.tabFirst"),
      },
      {
        name: "last",
        label: t("menu.page.pageHeader.tabLast"),
      },
      {
        name: "odd",
        label: t("menu.page.pageHeader.tabOdd"),
      },
      {
        name: "even",
        label: t("menu.page.pageHeader.tabEven"),
      },
    ];

    const model = computed({
      get() {
        return props.modelValue;
      },
      set(v) {
        emit("update:modelValue", v);
      },
    });

    return () => {
      return (
        <kui-tabs v-model={curTab.value} tab-position="left" panes={tabOptions}>
          {{
            default: () => (
              <PageHeaderItem
                defaultEnable={true}
                v-model={model.value.default}
              />
            ),
            first: () => <PageHeaderItem v-model={model.value.first} />,
            last: () => <PageHeaderItem v-model={model.value.last} />,
            odd: () => <PageHeaderItem v-model={model.value.odd} />,
            even: () => <PageHeaderItem v-model={model.value.even} />,
          }}
        </kui-tabs>
      );
    };
  },
});
