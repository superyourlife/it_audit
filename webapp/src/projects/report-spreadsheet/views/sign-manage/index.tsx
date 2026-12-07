import { defineComponent, reactive, computed, ref } from "vue";
import { httpClient } from "@szkingdom.koca/template/utils";
import { ElMessage } from "element-plus";
import ApiList from "../template-manage/url.config";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "SignManage",
  setup() {
    const { t } = useI18n();
    const page = ref();
    const formRef = ref();
    const state = reactive({
      showCreate: false,
      model: {
        name: "",
        file: "",
      },
    });
    const tableProp = computed(() => {
      return {
        showPagi: true,
        pagiProp: { layout: "prev, pager, next, total" },
        btns: [
          {
            text: t("manager.sign.add"),
            icon: "kui-icon-plus",
            type: "primary",
            key: "add",
            click: () => {
              state.showCreate = true;
            },
          },
        ],
        items: [
          {
            prop: "imgName",
            label: t("manager.sign.name"),
            width: "200px",
          },
          {
            prop: "imgCode",
            label: t("manager.sign.image"),
            renderCell: (row, v) => {
              if (!v) return null;
              const src = `${location.origin}${import.meta.env.VITE_PROXY_API_URL_PREFIX || ""}/${ApiList.signDownload}/${row.imgCode}`;
              return <kui-image src={src} style="height: 100px" />;
            },
          },
          {
            type: "button",
            width: "260px",
            btns: [
              {
                key: "download",
                text: t("manager.sign.download"),
                click: (row) => {
                  downloadPic(row);
                },
              },
            ],
          },
        ],
        "table-prop": {
          "row-key": "fileCode",
        },
      };
    });

    const dialogProp = computed(() => {
      return {
        labelWidth: "100px",
        items: [
          {
            prop: "id",
            itemVisible: false,
          },
          {
            required: true,
            prop: "imgName",
            label: t("manager.sign.name"),
            width: "200px",
            rules: [{ valid: "length[1,32]" }],
          },
        ],
      };
    });

    const handleSubmit = async () => {
      await formRef.value.validate();
      const f = new FormData();
      f.append("file", state.model.file);
      f.append("imgName", state.model.name);
      await httpClient!.post(ApiList.signUpload, f);
      ElMessage.success(t("manager.sign.createSuccess"));
      state.showCreate = false;
      state.model = {
        name: "",
        file: "",
      };
      page.value?.queryPage();
    };

    const downloadPic = async ({ imgCode }) => {
      await httpClient!.get(`/${ApiList.signDownload}/${imgCode}`, {}, { downloadFile: true });
    };

    return () => {
      return (
        <page-wrapper class="sign-manage-wrapper" fixedHeight contentFullHeight>
          <kui-layout is-block={true} main-not-block={true} header-not-block={true}>
            {{
              header() {
                return (
                  <kui-u-title default-img-type="1">
                    {{
                      default: () => {
                        return <div>{t("manager.sign.manage")}</div>;
                      },
                    }}
                  </kui-u-title>
                );
              },
              default() {
                return (
                  <kui-page
                    ref={page}
                    remote-pagi
                    title={t("manager.sign.manage")}
                    auto-query
                    query-url={ApiList.signList}
                    upd-url={ApiList.signUpdate}
                    del-url={ApiList.signDelete}
                    show-pagi={false}
                    table-prop={tableProp.value}
                    dialog-prop={dialogProp.value}
                  />
                );
              },
            }}
          </kui-layout>
          <kui-dialog
            title={t("manager.sign.addTitle")}
            v-model={state.showCreate}
            ok-callback={handleSubmit}
            destroy-on-close
          >
            <kui-form inline={false} model={state.model} ref={formRef} labelWidth="100px">
              <kui-form-item
                label={t("manager.sign.name")}
                required
                prop="name"
                rules={[{ valid: "length[1,32]" }]}
              >
                <kui-input v-model={state.model.name} />
              </kui-form-item>
              <kui-form-item label={t("manager.sign.image")} required prop="file">
                <kui-upload
                  accept=".png,.jpg"
                  auto-upload={false}
                  onChange={(file) => (state.model.file = file.raw)}
                />
              </kui-form-item>
            </kui-form>
          </kui-dialog>
        </page-wrapper>
      );
    };
  },
});
