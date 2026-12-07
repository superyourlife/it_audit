import { computed, defineComponent, ref } from "vue";
import { Refresh } from "@element-plus/icons-vue";
import { Save, Code, Search } from "@szkingdom.koca/icons-vue";
import { useElementSize } from "@vueuse/core";
import Renderer from "@/projects/report-dashboard/views/renderer";
import SchemaExport from "./schema-export";
import SchemaImport from "./schema-import";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "designerHeader",
  props: {
    dashboardMeta: {
      type: Object,
      default: () => ({}),
    },
  },
  emits: ["exportCode", "refresh", "save"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const previewContainer = ref();
    const showPreview = ref(false);

    const { width, height } = useElementSize(previewContainer);

    const previewStyle = computed(() => {
      const scaleX = (width.value / props.dashboardMeta.width).toFixed(4);
      const scaleY = (height.value / props.dashboardMeta.height).toFixed(4);
      const scale = Math.min(+scaleX, +scaleY);

      // 计算居中所需的平移距离
      const scaledWidth = props.dashboardMeta.width * scale;
      const scaledHeight = props.dashboardMeta.height * scale;
      const translateX = (width.value - scaledWidth) / 2;
      const translateY = (height.value - scaledHeight) / 2;

      return {
        transform: `translate(${translateX}px, ${translateY}px) scale(${scale})`,
        transformOrigin: "0 0",
      };
    });

    const preview = () => {
      showPreview.value = !showPreview.value;
    };

    const exportCode = () => {
      emit("exportCode");
    };

    const save = () => {
      emit("save");
    };

    const refresh = () => {
      emit("refresh");
    };



    return () => {
      return (
        <>
          {/*<el-button icon={Return} size="small" text onClick={undo}>*/}
          {/*  撤销*/}
          {/*</el-button>*/}
          {/*<el-button icon={Forward} size="small" text onClick={redo}>*/}
          {/*  重做*/}
          {/*</el-button>*/}
          {/*<el-divider direction="vertical" margin={6}></el-divider>*/}
          <el-button icon={Refresh} size="small" text onClick={refresh}>
            {t("reportDashboard.designerLayout.refresh")}
          </el-button>
          <el-button icon={Save} size="small" text onClick={save}>
            {t("reportDashboard.designerLayout.save")}
          </el-button>
          <el-divider direction="vertical" margin={6}></el-divider>
          <SchemaImport />
          <SchemaExport />
          <el-divider direction="vertical" margin={6}></el-divider>
          <el-button icon={Code} size="small" text onClick={exportCode}>
            {t("reportDashboard.designerLayout.exportCode")}
          </el-button>
          <el-button icon={Search} size="small" text onClick={preview}>
            {t("reportDashboard.designerLayout.preview")}
          </el-button>
          <kui-dialog
            title={t("reportDashboard.designerLayout.preview")}
            v-model={showPreview.value}
            fullscreen
            show-footer={false}
            destroy-on-close={true}
            class="bi-preview-dialog"
          >
            {props.dashboardMeta.isFixed ? (
              <div ref={previewContainer} style="width: 100%; height: 100%; background: #666;">
                <Renderer style={previewStyle.value} />
              </div>
            ) : (
              <Renderer />
            )}
          </kui-dialog>
        </>
      );
    };
  },
});
