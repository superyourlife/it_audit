import { Renderer } from "/@/projects/admin-workflow-new/form-designer";
import { useQueryMetaData } from "./useQueryMetaData";
export default defineComponent({
  components: { Renderer },
  props: {
    modelValue: Boolean,
    code: String,
    version: String,
    name: String,
    versionList: {
      type: Array,
      default: () => [],
    },
    metaData: null,
  },
  setup(props, { emit, expose }) {
    const { formCode, formVersion, metaData, queryPageInfo } = useQueryMetaData(
      getCurrentInstance(),
      props
    );

    function show() {
      // visible.value = true;
    }

    const formId = computed(() => {
      return `${formCode.value}:${formVersion.value}`;
    });

    function handleCloseDrawer() {
      emit("update:modelValue", false);
      // visible.value = false;
    }

    function changeVersion(v) {
      if (formVersion.value === v) return;
      formVersion.value = v;
      queryPageInfo();
    }

    expose({
      show,
    });

    const renderHeader = () => {
      return (
        <div class="form-detail-drawer-header">
          <div class="title-version">
            <div class="title">{`查看详情-${props.name}`}</div>
            <span class="split"></span>
            <kui-dropdown
              items={props.versionList}
              label-key="deployVersion"
              value-key="deployVersion"
              onCommand={changeVersion}
            >
              <span class="version-dropdown">
                <span>V</span>
                <span class="version"> {formVersion.value}</span>
                <i class="kui-icon-caret-bottom-fill"></i>
              </span>
            </kui-dropdown>
          </div>
          <div class="close-icon" onClick={handleCloseDrawer}>
            <span class="kui-icon-close"></span>
          </div>
        </div>
      );
    };

    return () => (
      <kui-drawer
        class="form-detail-drawer"
        v-model={props.modelValue}
        title={formId.value}
        show-close={false}
        modal={false}
      >
        {{
          header: renderHeader,
          default: () =>
            metaData.value ? (
              <Renderer class="thumbnail-item" schema={metaData.value} />
            ) : (
              <div>1111</div>
            ),
        }}
      </kui-drawer>
    );
  },
});
