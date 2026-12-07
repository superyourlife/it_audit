import { defineComponent } from "vue";
import SvgIcon from "../svg-icon";
import "./index.scss";
import { useI18n } from "@szkingdom.koca/template/hooks";

const CustomMenuItem = defineComponent({
  name: "CustomMenuItem",
  props: {
    icon: {
      type: String,
      default: "",
    },
    txt: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { t } = useI18n();
    return () => {
      return (
        <div class="custom-menu-item">
          <SvgIcon name={props.icon}></SvgIcon>
          <span>{t(props.txt)}</span>
        </div>
      );
    };
  },
});

export default CustomMenuItem;
