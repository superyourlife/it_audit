import { defineComponent } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import leftContainer from "./components/left-container";
import rightContainer from "./components/right-container";
import "./index.scss";

export default defineComponent({
  name: "templateManage1",
  components: {
    leftContainer,
    rightContainer,
  },
  props: {
    title: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { t } = useI18n();
    const selectGroupId = ref(-999);

    const handleGroupChange = (id) => {
      selectGroupId.value = id;
    };

    const btns = [
      // {
      //   text: "导出元数据",
      //   type: "text",
      //   icon: "kui-icon-export",
      //   size: "small",
      //   click() {
      //     showExport.value = true;
      //   },
      // },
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
                      title={props.title || t("reportBi.views.pivotTable.title")}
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
        </div>
      );
    };
  },
});
