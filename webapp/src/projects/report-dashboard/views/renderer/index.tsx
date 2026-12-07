import { computed, defineComponent, provide } from "vue";
import { useRoute } from "vue-router";
import { useI18n } from "@szkingdom.koca/template/hooks";
import GridRenderer from "/@/projects/report-dashboard/components/grid-renderer";
import FixedRenderer from "/@/projects/report-dashboard/components/fixed-renderer";
import { getPageMeta } from "/@/projects/report-dashboard/api";

export default defineComponent({
  name: "Renderer",
  setup() {
    const { t } = useI18n();
    const { query } = useRoute() as any;
    const schema = ref<any>(null);

    const dashboardMeta = computed(() => {
      return {
        isFixed: schema.value?.settings?.isFixed ?? false,
        width: schema.value?.settings?.width ?? 1920,
        height: schema.value?.settings?.height ?? 1080,
      };
    });

    const getData = async () => {
      if (!query.pageId) {
        return;
      }
      const { data } = await getPageMeta({
        id: query.pageId,
      });
      schema.value = JSON.parse(data || "{}");
    };

    onMounted(() => {
      getData();
    });

    provide(
      "settings",
      computed(() => schema.value.settings),
    );
    provide("t", t);

    return () => {
      if (!schema.value) return null;
      if (dashboardMeta.value.isFixed) {
        return (
          <FixedRenderer
            layout={schema.value.layout}
            settings={schema.value.settings}
            dashboardMeta={dashboardMeta.value}
          />
        );
      }
      return (
        <GridRenderer
          layout={schema.value.layout}
          settings={schema.value.settings}
          is-draggable={false}
          is-resizable={false}
        />
      );
    };
  },
});
