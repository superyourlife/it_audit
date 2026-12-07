import { defineComponent, ref } from "vue";
import { IDialogService } from "@univerjs/ui";
import { INSERT_SLASH_HEADER_DIALOG_ID } from "../../commands/insertSlashHeader";
import { ElMessage } from "element-plus";
import "./index.scss";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { getCommandTarget, getCurrentSelection } from "../../../../utils";
import { insertSlashHeader } from "/@/projects/report-spreadsheet/views/designer/utils/cell";
import { useI18n } from "@szkingdom.koca/template/hooks";

const SlashHeaderConfigure = defineComponent({
  name: "SlashHeaderConfigure",
  props: ["accessor"],
  components: {},
  setup(props) {
    const inputValue = ref("");
    const direction = ref<"tl" | "rb">("tl");
    const fontFile = ref("");
    const boldFontFile = ref("");
    const { t } = useI18n();
    const single = ref(true);

    // 字体文件列表，待接口实现后替换
    const fontFileList = ref<{ label: string; value: string }[]>([]);
    const boldFontFileList = ref<{ label: string; value: string }[]>([]);

    const init = async () => {
      const accessor = props.accessor;
      const target = getCommandTarget(accessor);
      if (!target) return;

      const range = getCurrentSelection(accessor);
      if (!range) return;
      if (range.startRow == range.endRow && range.startColumn == range.endColumn) {
        single.value = true;
      } else {
        single.value = false;
      }

      const customMetadata = target?.worksheet?.getCell(range.startRow, range.startColumn)?.custom;
      inputValue.value = customMetadata?.slashHeader?.text;
      direction.value = customMetadata?.slashHeader?.orientation || "tl";
      fontFile.value = customMetadata?.slashHeader?.fontFile || "";
      boldFontFile.value = customMetadata?.slashHeader?.boldFontFile || "";
      
      // 加载字体文件列表
      // TODO: 实现获取字体文件列表的API调用
      // const { data: fontData } = await getFontFilesAPI();
      // fontFileList.value = fontData.map(item => ({ label: item.name, value: item.path }));
      // 
      // const { data: boldFontData } = await getBoldFontFilesAPI();
      // boldFontFileList.value = boldFontData.map(item => ({ label: item.name, value: item.path }));
    };

    init();

    const confirm = async () => {
      if (single.value) {
        if (!inputValue.value) {
          ElMessage.warning(t("menu.slashHeader.tip1"));
          return;
        }
        insertSlashHeader(props.accessor, inputValue.value, direction.value, fontFile.value, boldFontFile.value);
      }
      close();
    };

    const close = () => {
      props.accessor.get(IDialogService).close(INSERT_SLASH_HEADER_DIALOG_ID);
    };

    return () => (
      <div class="slash-header-configure">
        {single.value ? (
          <>
            <div class="tip">{t("menu.slashHeader.tip")}</div>
            <div class="input-wrapper">
              <kui-input v-model={inputValue.value} size="small" width="270px" />
            </div>
            <kui-radio-group v-model={direction.value} size="small">
              <kui-radio label="tl" value="tl">
                {t("menu.slashHeader.leftTop")}
              </kui-radio>
              <kui-radio label="rb" value="rb">
                {t("menu.slashHeader.leftBottom")}
              </kui-radio>
            </kui-radio-group>
            
            {/* 普通字体文件下拉框 */}
            <div class="input-wrapper">
              <label>{t("attr.property.fontFile")}</label>
              <kui-select v-model={fontFile.value} size="small" width="270px">
                {fontFileList.value.map((item) => (
                  <kui-option label={item.label} value={item.value} />
                ))}
              </kui-select>
            </div>
            
            {/* 加粗字体文件下拉框 */}
            <div class="input-wrapper">
              <label>{t("attr.property.boldFontFile")}</label>
              <kui-select v-model={boldFontFile.value} size="small" width="270px">
                {boldFontFileList.value.map((item) => (
                  <kui-option label={item.label} value={item.value} />
                ))}
              </kui-select>
            </div>
          </>
        ) : (
          <div>{t("attr.property.tips")}</div>
        )}
        <DialogFooter okCallback={confirm} cancelCallback={close}></DialogFooter>
      </div>
    );
  },
});

export default SlashHeaderConfigure;