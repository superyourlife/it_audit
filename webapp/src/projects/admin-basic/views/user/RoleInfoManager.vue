<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="rolePage"
      :title="t('user.role.juese_xinxi')"
      remote-pagi
      :query-url="queryRoleInfo"
      :add-url="addRoleInfo"
      :upd-url="updateRoleInfo"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :auth="getPermissions"
    />
    <!-- 角色人员 -->
    <kui-drawer
      ref="drawer1"
      v-model="userVisible"
      :title="userTitle"
      size="auto"
      btn-close-test-id="user-info-close-drawer1"
    >
      <kui-scrollbar>
        <kui-page
          ref="page1"
          :title="t('user.role.juese_renyuan_xinxi')"
          :is-block="false"
          remote-pagi
          :query-url="queryRoleUserInfo"
          :del-url="saveRoleUserInfo"
          :add-url="saveRoleUserInfo"
          delete-key="userNo"
          :trans-query-data="transQueryData"
          :trans-add-data="transAddData"
          :trans-del-data="transDelData"
          :form-prop="formProp1"
          :table-prop="tableProp1"
          :dialog-prop="dialogProp1"
        />
      </kui-scrollbar>
    </kui-drawer>
    <!-- 菜单权限 -->
    <kui-drawer
      ref="drawer"
      v-model="drawerVisible"
      :title="drawerTitle"
      :btns="drawerBtns"
      size="auto"
      btn-close-test-id="menu-tree-close-drawer"
    >
      <MenuAuth :menuData="menuData" :menuLoading="menuLoading" ref="menuTree" />
    </kui-drawer>
    <!-- 菜单分组 -->
    <kui-drawer
      ref="drawer2"
      v-model="menuGroupVisible"
      :title="menuGroupTitle"
      :btns="menuGroupBtns"
      size="auto"
      btn-close-test-id="menu-group-close-drawer"
    >
      <kui-transfer
        v-model="selectedMenuGroup"
        style="text-align: left; display: inline-block"
        :data="menuGroupData"
        :titles="['待选分组', '已选分组']"
      />
    </kui-drawer>
  </page-wrapper>
</template>

<script>
  import { Menu, Plus } from "@szkingdom.koca/icons-vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  import { useAppStore } from "@szkingdom.koca/template/store/modules/app";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { difference, map } from "lodash-es";
  import { unref } from "vue";
  import MenuAuth from "./components/MenuAuth.vue";
  import getApiList from "./url.config";
  const { t } = useI18n();
  export default {
    name: "RoleInfoManager",
    components: { MenuAuth },
    data() {
      return {
        // PERMISSIONS: Object.freeze(PERMISSIONS),
        getApiList,
        t,
        updateRoleInfo: "",
        queryRoleInfo: "",
        addRoleInfo: "",
        queryRoleUserInfo: "",
        saveRoleUserInfo: "",
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 70,
          items: [
            {
              prop: "roleNo",
              label: t("user.role.juese_bianhao"),
              rules: { valid: "num[1,8]" },
              labelWidth: 70,
            },
            {
              prop: "roleName",
              label: t("user.role.juese_mingcheng"),
              rules: [{ valid: "chEnNum[1,32]" }],
              labelWidth: 70,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          items: [
            {
              prop: "roleNo",
              label: t("user.role.juese_bianhao"),
              sortable: true,
              required: true,
              editFlag: "1",
              rules: { valid: "num[1,8]" },
            },
            {
              prop: "roleName",
              label: t("user.role.juese_mingcheng"),
              required: true,
              rules: [{ valid: "chEnNum[1,32]" }],
            },
            {
              mold: "select",
              prop: "roleType",
              label: t("user.role.juese_leixing"),
              required: true,
              dict: "ROLE_TYPE",
            },
            {
              mold: "select",
              prop: "roleStatus",
              label: t("user.role.juese_zhuangtai"),
              required: true,
              sortable: true,
              dict: "ROLE_STATUS",
            },
            {
              prop: "remark",
              label: t("user.role.beizhu_xinxi"),
              mold: "textarea",
              // itemWidth: "280px",
              maxlength: 64,
              showWordLimit: true,
              rules: { valid: "length[1,64]" },
            },
            {
              type: "button",
              minWidth: 300,
              maxBtnNum: 4,
              btns: [
                {
                  key: "menuAuth",
                  text: t("user.role.caidan_quanxian"),
                  click: this.showRoleAuth,
                  // auth: PERMISSIONS['RoleInfoManager:menuAuth'],
                },
                {
                  key: "roleUser",
                  text: t("user.role.juese_renyuan"),
                  click: this.showRoleUser,
                  // auth: PERMISSIONS['RoleInfoManager:roleUser'],
                },
                {
                  key: "menuGroup",
                  text: t("user.role.caidan_fenzu"),
                  click: this.showMenuGroup,
                },
              ],
            },
          ],
        },
        dialogProp: {
          "is-test": true,
          "btn-close-test-id": "close-dialog",
          showClose: false,
          addDefault: {
            roleType: "1",
            roleStatus: "0",
          },
          form: {
            colNum: 1,
          },
        },
        dialogProp1: {
          "is-test": true,
          items: [
            {
              mold: "tree-select",
              prop: "userNo",
              label: t("user.role.renyuan_xingming"),
              required: true,
              multiple: true,
              showCheckbox: true,
              collapseTags: true,
              filterable: true,
              data: [],
            },
          ],
        },
        curRow: null,
        userVisible: false,
        userTitle: t("user.role.juese_renyuan"),
        formProp1: {
          "is-test": true,
          "test-suffix": "form",
          items: [
            {
              prop: "userNo",
              label: t("user.role.renyuan_bianhao"),
              rules: { valid: "length[1,8]" },
            },
          ],
        },
        tableProp1: {
          "is-test": true,
          showPagi: false,
          showSmallPagi: false,
          btns: [
            {
              key: "add",
              text: t("kui.form.add"),
              icon: Plus,
              click: this.addPage1,
            },
          ],
          items: [
            {
              prop: "roleNo",
              label: t("user.role.juese_bianhao"),
              editFlag: "4",
            },
            {
              mold: "autocomplete",
              prop: "userNo",
              label: t("user.role.renyuan_bianhao"),
              itemWidth: "100%",
              inputWidth: "400",
              minWidth: 120,
              sortable: true,
              required: true,
              placeholder: t("user.role.renyuan_bianhao_placeholder"),
              // queryUrl: ApiList.queryUserInfoSimple,
              // queryKey: "searchStr",
              filterable: true,
              valueKey: "userNo",
              labelKey: ["userNo", "userName"],
              fetchSuggestions: this.fetchSuggestions,
              rules: { required: true, trigger: ["blur", "change"] },
            },
            {
              prop: "userName",
              label: t("user.role.renyuan_xingming"),
              editFlag: "4",
            },
          ],
        },
        drawerVisible: false,
        drawerTitle: "",
        drawerBtns: [
          {
            key: "cancel",
            text: t("user.role.qu_xiao"),
            type: null,
            click: this.cancelDrawer,
            "is-test": true,
            "test-id": "cancel-drawer",
          },
          {
            key: "ok",
            text: t("user.role.que_ren"),
            click: this.okDrawer,
            "is-test": true,
            "test-id": "ok-drawer",
          },
        ],
        treeHeight: 300,
        menuLoading: false,
        menuData: [],
        menuGroupVisible: false,
        menuGroupTitle: "",
        menuGroupBtns: [
          {
            key: "cancel",
            text: t("user.role.qu_xiao"),
            type: null,
            click: this.cancelGroupDrawer,
            "is-test": true,
            "test-id": "cancel-group-drawer",
          },
          {
            key: "ok",
            text: t("user.role.que_ren"),
            click: this.okGroupDrawer,
            "is-test": true,
            "test-id": "ok-group-drawer",
          },
        ],
        menuGroupData: [], // 菜单分组数据
        selectedMenuGroup: [], // 已选菜单分组数据
      };
    },
    computed: {
      contentHeight() {
        return unref(usePageContext().contentHeight);
      },
      appStore() {
        return useAppStore();
      },
      // getApiList() {
      //   return getApiList(this);
      // },
      // getPermissions() {
      //   return {
      //     query: PERMISSIONS['RoleInfoManager:query'],
      //     add: PERMISSIONS['RoleInfoManager:add'],
      //     update: PERMISSIONS['RoleInfoManager:update'],
      //   };
      // },
    },
    created() {
      this.updateRoleInfo = this.getApiList.updateRoleInfo;
      this.queryRoleInfo = this.getApiList.queryRoleInfo;
      this.addRoleInfo = this.getApiList.addRoleInfo;
      this.queryRoleUserInfo = this.getApiList.queryRoleUserInfo;
      this.saveRoleUserInfo = this.getApiList.saveRoleUserInfo;
    },
    methods: {
      fetchSuggestions(queryString, callback) {
        this.$http["post"](this.getApiList.queryUserInfoSimple, {
          searchStr: queryString,
          pageNum: 0,
          pageSize: 0,
        }).then((res) => {
          callback(res.data);
        });
      },
      // 获取选择人员编号列表
      getSelectRoleList() {
        this.$http["post"](this.getApiList.queryUserInfoSimple, {
          searchStr: "",
          pageNum: 0,
          pageSize: 0,
          operExtAttr: this.curRow?.roleNo,
        }).then((res) => {
          const selectItem = this.dialogProp1.items.find(
            (item) => item.label === t("user.role.renyuan_xingming"),
          );
          const selectList = [];
          // 数据转成树状结构
          res.data.forEach((item) => {
            const hasSelectItem = selectList.find((i) => i.value === item.orgCode);
            if (hasSelectItem) {
              hasSelectItem.children.push({
                value: item.userNo,
                label: item.userName,
                ...item,
              });
            } else {
              selectList.push({
                value: item.orgCode,
                label: item.orgName,
                children: [
                  {
                    value: item.userNo,
                    label: item.userName,
                    ...item,
                  },
                ],
              });
            }
          });
          selectItem.data = selectList;
        });
      },
      addPage1() {
        this.getSelectRoleList();
        this.$refs.page1.dialogPage.showAddDialog(
          (data) => {
            this.transAddData(data);
            this.$refs.page1.dialogProp.loading = true;
            // 添加判断
            httpClient["post"](this.getApiList.saveRoleUserInfo, data, {
              successMsg: t("kui.page.add.success", { key: this.$refs.page1.title }),
            })
              .then(() => {
                this.$refs.page1.dialogProp.loading = false;
                this.$refs.page1.formQueryPage();
                this.$refs.page1.dialogPage.hideDialog();
              })
              .catch(() => {
                this.$refs.page1.dialogProp.loading = false;
              });
          },
          () => {
            this.$refs.page1.dialogProp.loading = false;
            this.$refs.page1.dialogPage.hideDialog();
          },
        );
      },
      showRoleUser(row) {
        this.curRow = row;
        this.userVisible = true;
        this.userTitle = `${t("user.role.jue_se")}【${this.curRow.roleName}】${t(
          "user.role.renyuan_xinxi",
        )}`;
        this.$nextTick(() => {
          if (this.$refs.page1 && this.$refs.page1.formEl) {
            this.$refs.page1.formEl.resetFields();
            this.$refs.page1.formQueryPage(1);
          }
        });
      },
      transQueryData(data) {
        data.roleNo = this.curRow.roleNo;
      },
      transAddData(data) {
        data.roleNo = this.curRow.roleNo;
        data.userNos = data.userNo.map((val) => {
          return { userNo: val, action: "A" };
        });
      },
      transDelData(data) {
        data.roleNo = this.curRow.roleNo;
        data.userNos = [{ userNo: data.userNo, action: "D" }];
      },
      showRoleAuth(row) {
        this.curRow = row;
        const { roleNo, roleName } = row;
        this.drawerTitle = `${t("user.role.jue_se")}【${roleNo}-${roleName}】-${t(
          "user.role.shezhi_caidan_quanxian",
        )}`;
        this.drawerVisible = true;
        if (this.menuData.length > 0 && !this.$user.tenantId) {
          this.loadRoleMenuAuth(roleNo);
        } else {
          this.menuLoading = true;
          const queryMenu = this.$user.tenantId
            ? this.getApiList.queryTenantMenuGrant
            : this.appStore.apiPrefix.PARAM_URL_PREFIX + this.appStore.getFrameUrlList.queryMenu;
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
                this.loadRoleMenuAuth(roleNo);
              });
            }
          });
        }
      },
      loadRoleMenuAuth(roleNo) {
        this.menuLoading = true;
        // 重置状态
        this.$refs.menuTree.treeRef.setCheckedKeys([], false);
        httpClient
          .post(this.getApiList.queryRoleMenuExec, {
            roleNo,
          })
          .then((res) => {
            this.menuLoading = false;
            this.oldMenuIds = this.getOldMenuIds(res.data);
            this.oldMenuIds.forEach((id) => {
              this.$refs.menuTree.treeRef.setChecked(id, true, false);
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
        const { roleNo } = this.curRow;
        let menuIds = this.$refs.menuTree.treeRef.getCheckedKeys();
        // 目前getCheckedKeys只能获取到叶子节点 这里需要把半选中节点也加上 临时处理
        const halfMenuIds = this.$refs.menuTree.treeRef.getHalfCheckedKeys();
        menuIds = menuIds.concat(halfMenuIds);
        const rootIndex = menuIds.indexOf("root");
        if (rootIndex > -1) {
          menuIds.splice(rootIndex, 1);
        }
        const delMenu = difference(this.oldMenuIds, menuIds);
        const addMenu = difference(menuIds, this.oldMenuIds);
        if (delMenu.length === 0 && addMenu.length === 0) {
          this.$message.warning(t("user.role.caidanquanxian_meiyou_xiugai"));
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
            this.getApiList.saveRoleMenuExec,
            { roleNo, menus },
            { successMsg: t("user.role.caidanquanxian_set_success") },
          )
          .then(() => {
            this.drawerVisible = false;
          });
      },
      cancelDrawer() {
        this.drawerVisible = false;
      },
      // 点击菜单分组
      showMenuGroup(row) {
        this.curRow = row;
        const { roleNo, roleName } = row;
        this.menuGroupTitle = `${t("user.role.jue_se")}【${roleNo}-${roleName}】- ${t(
          "user.role.shezhi_caidan_fenzu",
        )}`;
        this.menuGroupVisible = true;
        httpClient
          .post(this.getApiList.queryRoleMenuGroup, {
            roleNo,
          })
          .then((res) => {
            this.menuGroupData = res.data.map((item) => {
              return {
                label: item.groupName,
                value: item.groupCode,
              };
            });
            this.selectedMenuGroup = res.data
              .filter((item) => item.checkStatus === "1")
              .map((item) => item.groupCode);
            this.oldMenuGroupCodes = JSON.parse(JSON.stringify(this.selectedMenuGroup));
          });
      },
      okGroupDrawer() {
        const delGroupCode = difference(this.oldMenuGroupCodes, this.selectedMenuGroup);
        const addGroupCode = difference(this.selectedMenuGroup, this.oldMenuGroupCodes);
        if (delGroupCode.length === 0 && addGroupCode.length === 0) {
          this.$message.warning(t("user.role.caidanfenzu_meiyou_xiugai"));
          return;
        }
        const groups = map(delGroupCode, (groupCode) => {
          return { groupCode, action: "D" };
        }).concat(
          map(addGroupCode, (groupCode) => {
            return { groupCode, action: "A" };
          }),
        );
        httpClient
          .post(
            this.getApiList.saveRoleMenuGroup,
            { roleNo: this.curRow.roleNo, groups },
            { successMsg: t("user.role.caidanfenzu_set_success") },
          )
          .then(() => {
            this.menuGroupVisible = false;
          });
      },
      cancelGroupDrawer() {
        this.menuGroupVisible = false;
      },
    },
  };
</script>
