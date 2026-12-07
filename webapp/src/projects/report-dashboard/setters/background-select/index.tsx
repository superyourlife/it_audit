import { ElMessageBox, ElMessage } from "element-plus";
import { computed, defineComponent, getCurrentInstance, ref } from "vue";
import { Upload, Close, Picture } from "@element-plus/icons-vue";
import apiList from "/@/projects/report-dashboard/api";
import BuiltInResourceConfig from "@/projects/report-dashboard/extend/customBuiltInResource";
import { getUrl } from "@/projects/report-dashboard/utils";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "BackgroundSelect",
  props: {
    modelValue: {
      type: Object,
      default: () => ({
        enable: false,
        imgCode: "",
      }),
    },
    needEnable: {
      type: Boolean,
      default: true,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const popper = ref();
    const { $http } = getCurrentInstance()?.proxy!;
    const options = ref<any[]>([]);
    const visible = ref(false);
    const loading = ref(false);
    const tab = ref(t("reportDashboard.settingsPane.backgroundSelect.galleryTab"));
    const builtinResources = BuiltInResourceConfig(t);

    const val = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const pickImg = (src) => {
      val.value.imgCode = src;
      popper.value.hide();
    };
    const handleUpload = async ({ file }) => {
      const f = new FormData();
      f.append("file", file);
      f.append("imgName", file.name);
      await $http.post(apiList.uploadBackgroundImage, f);
      ElMessage.success(t("reportDashboard.settingsPane.backgroundSelect.uploadSuccess"));
      getPicList();
    };

    const getPicList = async () => {
      const { data } = await $http.post(apiList.queryBackgroundImageList, {});
      options.value = data.map((i) => ({
        label: i.imgName,
        value: i.imgCode,
        src: getUrl(i.imgCode),
        id: i.id,
      }));
    };
    const deleteBackgroundImage = async (id) => {
      await ElMessageBox.confirm(
        t("reportDashboard.settingsPane.backgroundSelect.deleteConfirmText"),
        t("reportDashboard.settingsPane.backgroundSelect.deleteWarningTitle"),
        {
          confirmButtonText: t("reportDashboard.settingsPane.backgroundSelect.confirm"),
          cancelButtonText: t("reportDashboard.settingsPane.backgroundSelect.cancel"),
          type: "warning",
        },
      );
      await $http.post(apiList.deleteBackgroundImage, { id });
      ElMessage.success(t("reportDashboard.settingsPane.backgroundSelect.deleteSuccess"));
      getPicList();
    };

    const openBackground = async () => {
      if (!options.value?.length && visible.value === false) {
        try {
          loading.value = true;
          await getPicList();
        } finally {
          loading.value = false;
        }
      }
    };

    const renderPic = (list) => {
      return (
        <>
          {list.length && visible.value ? (
            <kui-scrollbar max-height="300px">
              <div style="display: flex; flex-wrap: wrap; gap: 12px;">
                {list.map((i) => {
                  return (
                    <div
                      class={["bibs-custom-option", i === val.value && "checked"]}
                      onClick={() => pickImg(i)}
                      key={i}
                    >
                      <kui-image class="bibs-custom-option-img" fit="contain" src={getUrl(i)} />
                    </div>
                  );
                })}
              </div>
            </kui-scrollbar>
          ) : (
            <kui-empty
              image={true}
              empty-text={t("reportDashboard.settingsPane.backgroundSelect.emptyGallery")}
            />
          )}
        </>
      );
    };

    const renderBg = () => {
      return (
        <div class={["bibs-row", props.needEnable && "extra-margin"]}>
          <el-popover
            ref={popper}
            trigger="click"
            width="400px"
            placement="right"
            onShow={() => (visible.value = true)}
            onHide={() => (visible.value = false)}
          >
            {{
              reference() {
                const src = getUrl(val.value.imgCode);

                return (
                  <div class="bibs-reference" onClick={openBackground}>
                    {val.value.imgCode ? (
                      <img src={src} />
                    ) : (
                      <kui-icon>
                        <Picture />
                      </kui-icon>
                    )}
                  </div>
                );
              },
              default() {
                return (
                  <kui-tabs v-model={tab.value} size="small">
                    <kui-tab-pane
                      name={t("reportDashboard.settingsPane.backgroundSelect.galleryTab")}
                      label={t("reportDashboard.settingsPane.backgroundSelect.galleryTab")}
                    >
                      <div style="display: flex; align-items: center; margin-bottom: 5px">
                        <kui-upload
                          http-request={handleUpload}
                          multiple={false}
                          name="file"
                          with-credentials={true}
                          accept={".png,.jpg,.svg,.jpeg"}
                          show-file-list={false}
                        >
                          <kui-button
                            type="primary"
                            icon={Upload}
                            style="margin-left: 8px; pointer-events: none;"
                            stopClick={true}
                            size="small"
                          >
                            {t("reportDashboard.settingsPane.backgroundSelect.upload")}
                          </kui-button>
                        </kui-upload>
                      </div>
                      {options.value.length && visible.value ? (
                        <kui-scrollbar max-height="300px">
                          <div style="display: flex; flex-wrap: wrap; gap: 12px;">
                            {options.value.map((i) => (
                              <div
                                class={["bibs-custom-option", i.value === val.value && "checked"]}
                                onClick={() => pickImg(i.value)}
                                key={i.value}
                              >
                                <kui-image
                                  class="bibs-custom-option-img"
                                  fit="contain"
                                  src={i.src}
                                />
                                <kui-button
                                  circle
                                  size="small"
                                  icon={Close}
                                  type="danger"
                                  class="bibs-custom-option-icon"
                                  onClick={() => deleteBackgroundImage(i.id)}
                                ></kui-button>
                              </div>
                            ))}
                          </div>
                        </kui-scrollbar>
                      ) : (
                        <kui-empty
                          image={true}
                          empty-text={t(
                            "reportDashboard.settingsPane.backgroundSelect.emptyGallery",
                          )}
                        />
                      )}
                    </kui-tab-pane>
                    {builtinResources.map((item) => {
                      return (
                        <kui-tab-pane name={item.label} label={item.label}>
                          {renderPic(item.list)}
                        </kui-tab-pane>
                      );
                    })}
                  </kui-tabs>
                );
              },
            }}
          </el-popover>
        </div>
      );
    };

    return () => {
      if (!props.needEnable) {
        return renderBg();
      }
      return (
        <div>
          <div class="bibs-row">
            <kui-checkbox
              modelValue={!!val.value.enable}
              onUpdate:modelValue={(v) => (val.value.enable = !!v)}
              size="small"
            >
              {t("reportDashboard.settingsPane.backgroundSelect.enable")}
            </kui-checkbox>
          </div>
          {!!val.value.enable && renderBg()}
        </div>
      );
    };
  },
});
