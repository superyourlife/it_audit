import { defineComponent, computed } from "vue";
import { router } from "@szkingdom.koca/template/router";
import { Position } from "@element-plus/icons-vue";
import "./index.scss";
/**
 * 菜单项接口
 */
interface MenuItem {
  /** 菜单名称 */
  menu: string;
  /** 路由地址 */
  url: string;
}

export default defineComponent({
  name: "KocaMenu",
  props: {
    /** JSON字符串格式的菜单数据 */
    content: {
      type: String,
      required: true,
    },
  },
  setup(props) {
    /**
     * 解析JSON字符串并返回菜单项数组
     */
    const menuItems = computed<MenuItem[]>(() => {
      try {
        const contentStr = String(props.content);

        const parsed = JSON.parse(
          // '{"menu": "三方应用接入/接口调用授权", "url": "/admin-app-access/views/api/manage/InterfaceAuthManage"}\n',
          contentStr,
        ) as unknown;
        if (Array.isArray(parsed)) {
          return parsed as MenuItem[];
        } else {
          return [parsed as MenuItem];
        }
      } catch (error) {
        return [];
      }
    });

    /**
     * 处理菜单项点击事件
     * @param url 路由地址
     */
    const handleMenuClick = async (item: MenuItem) => {
      router.push(item.url);
    };

    return () => {
      return (
        <div class="koca-menu">
          <ul class="koca-menu-list">
            {menuItems.value.map((item, index) => (
              <li key={index} class="koca-menu-item">
                <el-link
                  class="menu-link"
                  underline="always"
                  onClick={(e: MouseEvent) => {
                    e.preventDefault();
                    handleMenuClick(item);
                  }}
                >
                  {item.menu}
                  <el-icon class="menu-icon ml-1">
                    <Position />
                  </el-icon>
                </el-link>
              </li>
            ))}
          </ul>
        </div>
      );
    };
  },
});
