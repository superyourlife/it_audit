import { defineComponent } from "vue";
import leftContainer from "./components/left-container";
import rightContainer from "./components/right-container";
import dataMigration from "./components/data-migration";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "templateManage",
  components: {
    leftContainer,
    rightContainer,
    dataMigration,
  },
  setup() {
    const selectGroupId = ref(-999);
    const showExport = ref(false);
    const { t } = useI18n();

    const handleGroupChange = (id) => {
      selectGroupId.value = id;
    };

    const btns = [
      {
        text: t("manager.exportMeta"),
        type: "text",
        icon: "kui-icon-export",
        size: "small",
        click() {
          showExport.value = true;
        },
      },
    ];

    return () => {
      return (
        <div class="page-manage-container">
          <page-wrapper fixedHeight={true} contentFullHeight={true}>
            <kui-layout
              isBlock={true}
              aside-width={"300px"}
              v-slots={{
                aside() {
                  return (
                    <kui-field
                      class="main-field-area"
                      title={t("manager.reportManage")}
                      hairline={false}
                      height="100%"
                      btns={btns}
                    >
                      <left-container onGroupChange={handleGroupChange}></left-container>
                    </kui-field>
                  );
                },
                default() {
                  return <right-container groupId={selectGroupId.value}></right-container>;
                },
              }}
            ></kui-layout>
          </page-wrapper>
          <data-migration v-model={showExport.value}></data-migration>
        </div>
      );
    };
  },
});
