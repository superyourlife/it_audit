<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="rolePage"
      :title="t('param.menuGroup.caidan_fenzu')"
      remote-pagi
      :query-url="queryMenuGroupPage"
      :add-url="addMenuGroup"
      :upd-url="updateMenuGroup"
      :del-url="deleteMenuGroup"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :auth="getPermissions"
    >
      <template #createTime="{ row }">
        {{ formatToDateTime(row.createTime) }}
      </template>
    </kui-page>
    <kui-drawer
      ref="drawer"
      v-model="drawerVisible"
      :title="drawerTitle"
      :btns="drawerBtns"
      size="380"
      btn-close-test-id="menu-tree-close-drawer"
    >
      <kui-tree
        ref="menuTree"
        :loading="menuLoading"
        :data="menuData"
        :height="treeHeight"
        :label-width="310"
        node-key="menuId"
        :props="{ label: (data) => `${data.menuId}-${data.menuName}` }"
        show-checkbox
        @check="menuTreeCheck"
      />
    </kui-drawer>
  </page-wrapper>
</template>

<script>
  import { Menu } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useAppStore } from "@szkingdom.koca/template/store/modules/app";
  import { formatToDateTime } from "@szkingdom.koca/template/utils/dateUtil";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { difference, map } from "lodash-es";

  import getApiList from "./url.config";

  const { t } = useI18n();
  export default {
    name: "RoleInfoManager",
    data() {
      return {
        getApiList,
        t,
        updateMenuGroup: "",
        queryMenuGroupPage: "",
        addMenuGroup: "",
        deleteMenuGroup: "",
        formatToDateTime,
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 70,
          items: [
            {
              prop: "groupCode",
              label: t("param.menuGroup.fenzu_bianhao"),
              rules: { valid: "chEnNum[1,16]" },
              labelWidth: 70,
            },
            {
              prop: "groupName",
              label: t("param.menuGroup.fenzu_mingcheng"),
              rules: [{ valid: "chEnNum[1,32]" }],
              labelWidth: 70,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          items: [
            {
              prop: "groupCode",
              label: t("param.menuGroup.fenzu_bianhao"),
              sortable: true,
            },
            {
              prop: "groupName",
              label: t("param.menuGroup.fenzu_mingcheng"),
            },
            {
              prop: "remark",
              label: t("param.menuGroup.beizhu_xinxi"),
              mold: "textarea",
              showWordLimit: true,
            },
            {
              prop: "createTime",
              label: t("param.menuGroup.chuangjian_shijian"),
              sortable: true,
              showWordLimit: true,
            },
            {
              type: "button",
              width: 200,
              btnFilter: this.btnVisibleCheck,
              fixed: "right",
              btns: [
                {
                  key: "menuAuth",
                  text: t("param.menuGroup.caidan_quanxian"),
                  click: this.showMenuAuth,
                },
              ],
            },
          ],
        },
        dialogProp: {
          "is-test": true,
          "btn-close-test-id": "close-dialog",
          "label-width": 100,
          items: [
            {
              mold: "input",
              prop: "groupCode",
              label: t("param.menuGroup.fenzu_bianhao"),
              rules: [{ valid: "chEnNum[1,16]", trigger: "blur" }],
              required: true,
              editFlag: "1",
            },
            {
              mold: "input",
              prop: "groupName",
              label: t("param.menuGroup.fenzu_mingcheng"),
              rules: [{ valid: "chEnNum[1,32]", trigger: "blur" }],
              required: true,
            },
            {
              mold: "select",
              prop: "modifiable",
              label: t("param.menuGroup.shifou_kexiugai"),
              required: true,
              options: [
                {
                  label: "是",
                  value: "1",
                },
                {
                  label: "否",
                  value: "0",
                },
              ],
            },
            {
              mold: "textarea",
              prop: "remark",
              label: t("param.menuGroup.beizhu_xinxi"),
              rules: [{ valid: "chEnNum[1,128]", trigger: "blur" }],
            },
          ],
          addDefault: { modifiable: "1" },
          form: {
            colNum: 1,
          },
        },
        curRow: null,
        drawerVisible: false,
        drawerTitle: "",
        drawerBtns: [
          {
            key: "cancel",
            text: t("param.menuGroup.qu_xiao"),
            type: null,
            click: this.cancelDrawer,
            "is-test": true,
            "test-id": "cancel-drawer",
          },
          {
            key: "ok",
            text: t("param.menuGroup.que_ren"),
            click: this.okDrawer,
            "is-test": true,
            "test-id": "ok-drawer",
          },
        ],
        treeHeight: 300,
        menuLoading: false,
        menuData: [],
      };
    },
    computed: {
      appStore() {
        return useAppStore();
      },
    },
    created() {
      this.updateMenuGroup = this.getApiList.updateMenuGroup;
      this.queryMenuGroupPage = this.getApiList.queryMenuGroupPage;
      this.addMenuGroup = this.getApiList.addMenuGroup;
      this.deleteMenuGroup = this.getApiList.deleteMenuGroup;
    },
    methods: {
      menuTreeCheck(data, node) {
        this.$refs.menuTree.cascadeNodeChild(node);
        if (data.menuType === "2" && node.isChecked === false) {
          // this.$refs.menuTree.cascadeNodeParent(node.parent);
        } else if (data.menuType === "2" && node.isChecked === true) {
          this.$refs.menuTree.cascadeNodeParent(node.parent);
        } else {
          this.$refs.menuTree.cascadeNodeParent(node.parent);
        }
      },
      showMenuAuth(row) {
        this.curRow = row;
        const { groupCode, groupName } = row;
        this.drawerTitle = `${t("param.menuGroup.fen_zu")}【${groupCode}-${groupName}】-${t(
          "param.menuGroup.shezhi_caidan_quanxian",
        )}`;
        this.drawerVisible = true;
        if (this.menuData.length > 0 && !this.$user.tenantId) {
          this.loadGroupMenuAuth(groupCode);
        } else {
          this.menuLoading = true;
          const queryMenu = this.appStore.apiPrefix.PARAM_URL_PREFIX + this.appStore.getFrameUrlList.queryMenu;
          httpClient.post(queryMenu, {}).then((res) => {
            this.orgLoading = false;
            if (Array.isArray(res.data)) {
              const rootMenu = {
                loadType: "0",
                menuIcon: Menu,
                menuId: "root",
                menuName: "菜单权限",
                menuStatus: "",
                menuType: "0",
                menuUrl: "",
                parentMenu: "",
                prevMenu: "",
                remark: "",
                rightFlag: "",
                children: res.data,
              };
              this.menuData = [rootMenu];
              this.$nextTick(() => {
                // this.treeHeight = calcEleFitHeight(this.$refs.menuTree.$el, 'kui-drawer');
                this.loadGroupMenuAuth(groupCode);
              });
            }
          });
        }
      },
      loadGroupMenuAuth(groupCode) {
        this.menuLoading = true;
        // 重置状态
        this.$refs.menuTree.setCheckedKeys([], false);
        httpClient
          .post(this.getApiList.queryGroupMenu, {
            groupCode,
          })
          .then((res) => {
            this.menuLoading = false;
            this.oldMenuIds = this.getOldMenuIds(res.data);
            this.oldMenuIds.forEach((id) => {
              this.$refs.menuTree.setChecked(id, true, false);
            });
          });
      },
      getOldMenuIds(data) {
        const arr = map(data, "menuId");
        const re = [];
        const mapMenuData = function (menuData) {
          if (menuData.menuId) {
            if (arr.indexOf(menuData.menuId) !== -1) {
              re.push(menuData.menuId);
            }
          }
          if (menuData.children && menuData.children.length) {
            for (let i = 0; i < menuData.children.length; i++) {
              const item = menuData.children[i];
              mapMenuData(item);
            }
          }
        };
        mapMenuData(this.menuData[0]);
        return re;
      },
      okDrawer() {
        const { groupCode } = this.curRow;
        let menuIds = this.$refs.menuTree.getCheckedKeys();
        // 目前getCheckedKeys只能获取到叶子节点 这里需要把半选中节点也加上 临时处理
        const halfMenuIds = this.$refs.menuTree.getHalfCheckedKeys();
        menuIds = menuIds.concat(halfMenuIds);
        const rootIndex = menuIds.indexOf("root");
        if (rootIndex > -1) {
          menuIds.splice(rootIndex, 1);
        }
        const delMenu = difference(this.oldMenuIds, menuIds);
        const addMenu = difference(menuIds, this.oldMenuIds);
        if (delMenu.length === 0 && addMenu.length === 0) {
          this.$message.warning(t("param.menuGroup.caidanquanxian_meiyou_xiugai"));
          return;
        }
        const menus = map(delMenu, (menuId) => {
          return { menuId: menuId, action: "D" };
        }).concat(
          map(addMenu, (menuId) => {
            return { menuId: menuId, action: "A" };
          }),
        );
        httpClient
          .post(
            this.getApiList.saveGroupMenu,
            { groupCode, menus },
            { successMsg: t("param.menuGroup.caidanquanxian_set_success") },
          )
          .then(() => {
            this.drawerVisible = false;
          });
      },
      cancelDrawer() {
        this.drawerVisible = false;
      },
      btnVisibleCheck(row, btn) {
        if (btn.key === "update" || btn.key === "delete") {
          return row.modifiable === "1";
        }
        return true;
      },
    },
  };
</script>

<style lang="scss" scoped>
  :deep(.el-drawer__title) {
    line-height: 32px;
  }
</style>
