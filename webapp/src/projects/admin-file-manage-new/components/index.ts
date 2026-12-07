import { App } from "vue";
import ButtonGroupSwitch from "./ButtonGroupSwitch";
import DropSelect from "./DropSelect";
import TableList from "./TableList";
import IconList from "./IconList";
import MorePanel from "./MorePanel";
import iconItemList from "./iconItemList";
import contentWrapper from "../layouts/contentWrapper.vue";

const allComponents = { ButtonGroupSwitch, DropSelect, TableList,iconItemList, MorePanel, contentWrapper,IconList };

export default {
  install(app: App<Element>) {
    Object.keys(allComponents).forEach((key) => {
      app.component(key, allComponents[key]);
    });
  },
};
