import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent, toRaw, ref, reactive } from "vue";
import { IUniverInstanceService } from "@univerjs/core";
import { getSheetCommandTarget } from "@univerjs/sheets";
import { IDialogService } from "@univerjs/ui";
import DialogFooter from "/@/projects/report-spreadsheet/views/designer/components/dialogFooter";
import { UNIVER_SHEET_SIGNATURE_DIALOG_ID } from "../../commands/signature";
import "./index.scss";
import { querySignList } from "/@/projects/report-spreadsheet/views/designer/apis";
import { mmToPx } from "/@/projects/report-spreadsheet/utils";

export default defineComponent({
  name: "Signature",
  props: ["accessor"],
  setup(props) {
    const { t } = useI18n();
    const state = reactive<any>({
      model: {
        enabled: 0,
        name: "",
        type: 0,
        position: 0,
        paddingRight: 1,
        paddingBottom: 1,
        rotate: 0,
        side: "right",
        minWidth: 1,
      },
      signatureList: [],
      signStyle: {},
    });
    const formRef = ref();
    watch(
      () => state.model,
      (model) => {
        if (model.enabled) {
          if (model.type == 2) {
            // 骑缝章
            state.signStyle = {
              transform: `rotate(${model.rotate}deg)`,
            };
            if (model.position == 2) {
              state.signStyle.top = "20px";
            } else if (model.position == 4) {
              state.signStyle.bottom = "20px";
            } else {
              state.signStyle.top = "50%";
              state.signStyle.transform = `translateY(-50%) ${state.signStyle.transform}`;
            }

            if (model.side == "left") {
              state.signStyle.left = "0";
              state.signStyle.transform = `translateX(-50%) ${state.signStyle.transform}`;
            } else {
              state.signStyle.right = "0";
              state.signStyle.transform = `translateX(50%) ${state.signStyle.transform}`;
            }
          } else {
            state.signStyle = {
              transform: `rotate(${model.rotate}deg)`,
            };

            if (model.position == 1) {
              state.signStyle.bottom = mmToPx(model.paddingBottom * 10) + 620 + "px";
            } else {
              state.signStyle.bottom = mmToPx(model.paddingBottom * 10) + "px";
            }
            state.signStyle.right = mmToPx(model.paddingRight * 10) + "px";
          }
        }
      },
      {
        immediate: true,
        deep: true,
      },
    );
    const items = computed(() => {
      return [
        {
          label: t("menu.signature.enabled"),
          prop: "enabled",
          mold: "switch",
          required: true,
          moldProps: {
            activeValue: 1,
            inactiveValue: 0,
          },
        },
        {
          label: t("menu.signature.name"),
          prop: "name",
          mold: "select",
          options: state.signatureList,
          itemVisible: state.model.enabled == 1,
          required: true,
          labelKey: "imgName",
          valueKey: "imgUri",
          width: "100%",
        },
        {
          label: t("menu.signature.type"),
          prop: "type",
          mold: "radio-group",
          options: [
            {
              label: t("menu.signature.everyPage"),
              value: 0,
            },
            {
              label: t("menu.signature.lastPage"),
              value: 1,
            },
            {
              label: t("menu.signature.sidePage"),
              value: 2,
            },
          ],
          itemVisible: state.model.enabled == 1,
          required: true,
          width: "100%",
        },
        {
          label: t("menu.signature.position.label"),
          prop: "position",
          mold: "radio-group",
          options: [
            state.model.type != 2 && {
              label: t("menu.signature.position.fixed"),
              value: 0,
            },
            state.model.type != 2 && {
              label: t("menu.signature.position.line"),
              value: 1,
            },
            state.model.type == 2 && {
              label: t("menu.signature.position.top"),
              value: 2,
            },
            state.model.type == 2 && {
              label: t("menu.signature.position.middle"),
              value: 3,
            },
            state.model.type == 2 && {
              label: t("menu.signature.position.bottom"),
              value: 4,
            },
          ].filter(Boolean),
          itemVisible: state.model.enabled == 1,
          required: true,
          width: "100%",
        },
        {
          label: t("menu.signature.side.label"),
          prop: "side",
          mold: "radio-group",
          options: [
            {
              label: t("menu.signature.side.left"),
              value: "left",
            },
            {
              label: t("menu.signature.side.right"),
              value: "right",
            },
          ],
          itemVisible: state.model.enabled == 1 && state.model.type == 2,
          required: true,
          width: "100%",
        },
        {
          label: t("menu.signature.paddingRight") + "(cm)",
          prop: "paddingRight",
          mold: "number",
          itemVisible: state.model.enabled == 1 && state.model.type != 2,
          required: true,
          width: "100%",
          min: 0,
        },
        {
          label: t("menu.signature.paddingBottom") + "(cm)",
          prop: "paddingBottom",
          mold: "number",
          itemVisible: state.model.enabled == 1 && state.model.type != 2,
          required: true,
          width: "100%",
          min: 0,
        },
        {
          label: t("menu.signature.rotate") + "(°)",
          prop: "rotate",
          mold: "number",
          itemVisible: state.model.enabled == 1,
          required: true,
          width: "100%",
        },
        {
          label: t("menu.signature.minWidth") + "(px)",
          prop: "minWidth",
          mold: "number",
          itemVisible: state.model.enabled == 1 && state.model.type == 2,
          required: true,
          width: "100%",
          min: 1,
        },
      ];
    });

    const getSignatures = async () => {
      const { data } = await querySignList();
      state.signatureList = data;
    };
    onMounted(() => {
      const { accessor } = props;
      const univerInstanceService = accessor.get(IUniverInstanceService);
      const target = getSheetCommandTarget(univerInstanceService);
      if (!target) return;
      const custom = target.workbook.getCustomMetadata();
      if (custom?.signature) {
        state.model = custom.signature;
      }
      getSignatures();
    });
    const handleOk = () => {
      formRef.value.validate((res) => {
        if (res) {
          const { accessor } = props;
          const univerInstanceService = accessor.get(IUniverInstanceService);
          const target = getSheetCommandTarget(univerInstanceService);
          if (!target) return;
          const custom = target.workbook.getCustomMetadata();
          target.workbook.setCustomMetadata({
            ...custom,
            signature: {
              ...toRaw(state.model),
            },
          });
          handleCancel();
        }
      });
    };
    const handleCancel = () => {
      props.accessor.get(IDialogService).close(UNIVER_SHEET_SIGNATURE_DIALOG_ID);
    };

    return () => {
      return (
        <div class="signature">
          <div class="wrapper">
            <div class="left">
              <kui-form
                ref={formRef}
                model={state.model}
                items={items.value}
                itemWidth="100%"
                labelWidth={160}
                size="small"
              ></kui-form>
              {state.model.enabled == 1 && state.model.type != 2 && (
                <div className="tips">{t("menu.signature.tips")}</div>
              )}
            </div>
            <div class="right">
              <div class="paper">
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                <div class="line"></div>
                {state.model.enabled == 1 && (
                  <div class="sign" style={state.signStyle}>
                    <img src={state.model.name}></img>
                  </div>
                )}
              </div>
            </div>
          </div>

          <DialogFooter okCallback={handleOk} cancelCallback={handleCancel} />
        </div>
      );
    };
  },
});
