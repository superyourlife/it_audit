import { defineComponent } from "vue";
import { getCustomBtnConfigServiceIns } from "./configService";

export default defineComponent({
  name: "CustomConfig",
  props: {
    config: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const configService = getCustomBtnConfigServiceIns();
    const renderConfigPane = () => {
      const action = props.config.action;
      const Wrap = configService.getComponent(action);
      return <Wrap config={props.config} />;
    };
    return () => {
      return (
        <div className="custom-config">
          <kui-select
            v-model={props.config.action}
            options={configService.getActionList()}
            width="100%"
            style="margin-bottom: 10px;"
          ></kui-select>
          {renderConfigPane()}
        </div>
      );
    };
  },
});
