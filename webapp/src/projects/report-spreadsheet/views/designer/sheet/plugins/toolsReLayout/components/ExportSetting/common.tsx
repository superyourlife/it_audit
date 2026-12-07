import ExpressionInput from "/@/projects/report-spreadsheet/views/designer/components/expression-input";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";

export default defineComponent({
  name: "Common",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    paramList: {
      type: Array,
      default: () => [],
    },
  },
  setup(props) {
    const { t } = useI18n();
    const handleChange = (val) => {
      if (val) {
        props.model.paramList = props.paramList.map((param: any) => {
          return param.code;
        });
      } else {
        props.model.paramList = [];
      }
    };
    const options = [
      {
        label: "GBK",
        value: "GBK",
      },
      {
        label: "UTF-8",
        value: "UTF-8",
      },
    ];
    return () => {
      const { model } = props;
      return (
        <div>
          <kui-form-item label={t("menu.export.common.name")} item-width="100%">
            <ExpressionInput v-model={model.name} scope={1}></ExpressionInput>
          </kui-form-item>
          <kui-form-item label={t("menu.export.common.encode")} item-width="100%">
            <kui-select
              width="100%"
              v-model={model.encode}
              options={options}
              size="small"
              allow-create
              filterable
              clearable
            ></kui-select>
          </kui-form-item>
          <div>
            <kui-checkbox
              v-model={model.watermark}
              label={t("menu.export.common.watermark")}
              size="small"
            ></kui-checkbox>
          </div>
          <div>
            <kui-checkbox
              v-model={model.passwordEnabled}
              label={t("menu.export.common.passwordEnabled")}
              size="small"
            ></kui-checkbox>
          </div>
          {model.passwordEnabled && (
            <div>
              <kui-form>
                <kui-form-item label={t("menu.export.common.password")}>
                  <kui-input
                    v-model={model.password}
                    type="password"
                    size="small"
                    show-password
                  ></kui-input>
                </kui-form-item>
              </kui-form>
              <div className="tips">{t("menu.export.common.tips")}</div>
            </div>
          )}
          <div>
            <kui-checkbox
              v-model={model.withParam}
              label={t("menu.export.common.withParam")}
              size="small"
              disabled={props.paramList.length == 0}
              onChange={handleChange}
            ></kui-checkbox>
          </div>
          {model.withParam && (
            <div class="paramList">
              <kui-checkbox-group
                v-model={model.paramList}
                options={props.paramList}
                labelKey="name"
                valueKey="code"
                size="small"
              ></kui-checkbox-group>
            </div>
          )}
        </div>
      );
    };
  },
});
