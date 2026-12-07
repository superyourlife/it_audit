<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout class="menu-manager" is-block aside-width="280" main-not-block :height="bodyHeight">
      <template #aside>
        <kui-input
          v-model="filterVal"
          width="100%"
          :placeholder="t('param.menuManager.shuru_guanjianzi_guolv')"
          :suffix-icon="Search"
          :is-test="true"
          fill
        />
        <kui-scrollbar height="100%">
          <kui-tree
            ref="tree"
            style="margin-top: 8px"
            :loading="loading"
            :data="data"
            width="264px"
            node-key="menuId"
            :props="{ label: 'menuName' }"
            draggable
            :is-test="true"
            test-id="tree"
            :expand-on-click-node="false"
            :filter-node-method="filterNode"
            :hover-show-check="false"
            @node-click="menuClick"
            @node-drop="menuDrop"
          >
            <template #btns="{ node }">
              <div style="display: flex; position: absolute; right: 8px">
                <!-- <kui-button
                  v-if="node.data.menuUrl"
                  :icon="isHomePage ? FlagFill : Flag"
                  :data="node.data"
                  type="text"
                  title="设置首页"
                  style="padding-right: 14px"
                  @click="setHomePage"
                /> -->
                <kui-popover
                  v-if="node.data.menuType === '0'"
                  trigger="hover"
                  popper-class="menu-btns-popper"
                  placement="bottom"
                >
                  <div class="popover-item">
                    <kui-button
                      type="text"
                      :text="t('param.menuManager.tianjia_zi_caidan')"
                      :data="node.data"
                      test-id="addSubMenu"
                      :is-test="true"
                      @click="addSonMenu"
                    />
                  </div>
                  <div class="popover-item">
                    <kui-button
                      type="text"
                      :text="t('param.menuManager.tianjia_tongji_caidan')"
                      :data="node.data"
                      test-id="addMenu"
                      :is-test="true"
                      @click="addNextMenu"
                    />
                  </div>
                  <template #reference>
                    <kui-button :icon="Plus" type="text" style="margin-right: 14px" />
                  </template>
                </kui-popover>
              </div>
            </template>
          </kui-tree>
        </kui-scrollbar>
      </template>
      <kui-field height="100%" style="overflow: auto" is-block :title="fieldTitle">
        <template #title-right>
          <kui-button
            class="view-btn"
            is-text
            type="primary"
            bg
            icon="kui-icon-unlock"
            :text="t('param.menuManager.anniu_quanxian')"
            :disabled="curNode && (curNode.parentMenu == '' || curNode.menuType == '2')"
            @click="$refs.authDrawer.showBtnDrawer = true"
          />
        </template>
        <auth-drawer
          ref="authDrawer"
          v-model="tableData"
          :curNode="curNode"
          @refresh-data="refreshBtnData"
        />
        <div ref="formBox">
          <kui-form
            ref="form"
            :model="model"
            :items="items"
            :label-width="95"
            :col-num="2"
            :is-test="true"
          />
        </div>
      </kui-field>
      <div class="menu-btns-form">
        <kui-button
          v-if="!showEditBtn"
          key="back"
          :icon="ArrowLeft"
          :text="t('param.menuManager.qu_xiao')"
          test-id="cancle"
          :is-test="true"
          @click="returnMenuInfo"
        />
        <kui-button
          v-if="showEditBtn"
          key="edit"
          :icon="Edit"
          :text="t('param.menuManager.xiu_gai')"
          test-id="edit"
          :is-test="true"
          @click="goMenuEdit"
        />
        <kui-button
          v-if="!showEditBtn"
          key="collection"
          :icon="Book"
          :text="t('param.menuManager.bao_cun')"
          test-id="save"
          :is-test="true"
          @click="saveMenuInfo"
        />
      </div>
    </kui-layout>
  </page-wrapper>
</template>
<script>
  import { ArrowLeft, Book, Edit, Flag, FlagFill, Plus, Search } from "@szkingdom.koca/icons-vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  import { usePermission } from "@szkingdom.koca/template/hooks";
  import { cloneDeep, each, isEqual } from "lodash-es";

  import AuthDrawer from "./components/AuthDrawer.vue";
  import getApiList from "./url.config";
  const { t } = useI18n();
  const { refreshMenu } = usePermission();
  export default {
    name: "MenuManager",
    components: { AuthDrawer },
    data() {
      return {
        Edit,
        Book,
        ArrowLeft,
        Search,
        Plus,
        Flag,
        FlagFill,
        t,
        filterVal: "",
        getApiList,
        loading: false,
        data: [],
        fieldTitle: t("param.menuManager.caidan_xinxi"),
        model: {
          menuId: "",
          menuName: "",
          menuStatus: "0",
          menuType: "0",
          accessType: "1",
          menuUrl: "",
          menuIcon: "",
          parentMenu: "-1",
          prevMenu: "",
          loadType: "0",
          remark: "",
        },
        items: [
          {
            prop: "menuId",
            label: t("param.menuManager.caidan_bianhao"),
            required: true,
            rules: { valid: "num[1,8]" },
          },
          {
            prop: "menuName",
            label: t("param.menuManager.caidan_mingcheng"),
            required: true,
            rules: { valid: "length[2,64]" },
          },
          {
            mold: "select",
            prop: "menuStatus",
            label: t("param.menuManager.caidan_zhuangtai"),
            required: true,
            dict: "MENU_STATUS",
          },
          {
            mold: "select",
            prop: "menuType",
            label: t("param.menuManager.caidan_leixing"),
            required: true,
            dict: "MENU_TYPE",
          },
          {
            mold: "select",
            prop: "accessType",
            label: t("param.menuManager.caidan_suoshu"),
            required: true,
            dict: "MENU_OWNER",
          },
          {
            prop: "menuUrl",
            label: t("param.menuManager.caidan_lianjie"),
            rules: { valid: "length[1,256]" },
          },
          {
            mold: "icon-picker",
            prop: "menuIcon",
            label: t("param.menuManager.caidan_tubiao"),
            rules: { valid: "nch[1,30]" },
          },
          {
            mold: "select",
            prop: "loadType",
            label: t("param.menuManager.jiazai_leixing"),
            required: true,
            dict: "LOAD_TYPE",
          },
          {
            mold: "input",
            prop: "parentMenu",
            label: t("param.menuManager.fu_caidan"),
            disabled: true,
          },
          {
            mold: "input",
            prop: "prevMenu",
            label: t("param.menuManager.qianzhi_caidan"),
            disabled: true,
          },
          {
            mold: "textarea",
            prop: "remark",
            label: t("param.menuManager.beizhu_xinxi"),
            width: 445,
            colspan: 2,
            maxlength: 64,
            showWordLimit: true,
            rules: { valid: "length[1,64]" },
          },
        ],
        editFlag: false,
        curNode: null,
        showEditBtn: true,
        showBtnDrawer: false,
        btnData: [],
      };
    },
    computed: {
      isHomePage() {
        return (
          this.$menus.homepageRoute && this.$menus.homepageRoute.menuId === this.curNode.menuId
        );
      },
      bodyHeight() {
        const { contentHeight } = usePageContext();
        return contentHeight.value;
      },
      tableData() {
        return this.curNode
          ? this.btnData.filter((item) => item.parentMenu == this.curNode.menuId)
          : [];
      },
    },
    watch: {
      filterVal(val) {
        this.$refs.tree.filter(val);
      },
    },
    mounted() {
      this.$nextTick(() => {
        this.queryMenuTree();
      });
    },
    methods: {
      filterNode(value, data) {
        if (!value) return true;
        return data.menuName.indexOf(value) !== -1;
      },
      // 菜单拖拽
      menuDrop(node, endNode, position) {
        const data = {
          menuId: node.data.menuId,
          targetMenuId: endNode.data.menuId,
          position: position,
        };
        this.$http.post(this.getApiList.saveMenuDrag, data).then(() => {
          this.queryMenuTree(data.menuId);
          this.$menus.initMenus();
        });
      },
      // 添加子菜单
      addSonMenu(data) {
        this.editFlag = false;
        this.showEditBtn = false;
        this.fieldTitle = `${t("param.menuManager.cai_dan")}【${data.menuName}】-${t(
          `param.menuManager.tianjia_zi_caidan`,
        )}`;
        this.$refs.form.resetFields();
        this.$refs.form.enabledFields([
          "menuId",
          "menuName",
          "menuStatus",
          "menuType",
          "accessType",
          "menuUrl",
          "menuIcon",
          "loadType",
          "remark",
        ]);
        this.model.parentMenu = data.menuId;
        this.model.prevMenu =
          Array.isArray(data.children) && data.children.length > 0
            ? data.children[data.children.length - 1].menuId
            : "";
      },
      // 添加同级菜单
      addNextMenu(data) {
        this.editFlag = false;
        this.showEditBtn = false;
        this.fieldTitle = `${t("param.menuManager.cai_dan")}【${data.menuName}】-${t(
          "param.menuManager.tianjia_tongji_caidan",
        )}`;
        this.$refs.form.resetFields();
        this.$refs.form.enabledFields([
          "menuId",
          "menuName",
          "menuStatus",
          "menuType",
          "accessType",
          "menuUrl",
          "menuIcon",
          "loadType",
          "remark",
        ]);
        this.model.parentMenu = data.parentMenu;
        this.model.prevMenu = data.menuId;
      },
      // 将菜单设置为首页
      async setHomePage(data) {
        if (this.isHomePage) {
          await this.$menus.clearHomePage();
          this.$message.success("取消成功");
        } else {
          await this.$menus.setHomePage(data);
          this.$message.success("设置成功");
        }
      },
      // 保存菜单编辑信息
      saveMenuInfo() {
        const url = this.editFlag ? this.getApiList.updateMenuInfo : this.getApiList.addMenuInfo;
        if (!isEqual(this.model, this.curNode)) {
          this.$refs.form.valid(() => {
            this.$http
              .post(url, this.model, {
                successMsg: this.editFlag
                  ? t("param.menuManager.caidan_bianji_chenggong")
                  : t("param.menuManager.caidan_tianjia_chenggong"),
              })
              .then(() => {
                this.queryMenuTree(this.model.menuId);
                refreshMenu();
              });
          });
        } else {
          this.$message.warning(t("param.menuManager.shuju_meiyou_xiugai"));
        }
      },
      // 返回菜单信息界面
      returnMenuInfo() {
        this.showMenuInfo(this.curNode);
      },
      // 进入菜单信息编辑
      goMenuEdit() {
        this.editFlag = true;
        this.showEditBtn = false;
        this.fieldTitle = `${t("param.menuManager.cai_dan")}【${this.curNode.menuName}】${t(
          "param.menuManager.xin_xi",
        )}-${t("param.menuManager.xiu_gai")}`;
        this.$refs.form.enabledFields([
          "menuName",
          "menuStatus",
          "menuType",
          "accessType",
          "menuUrl",
          "menuIcon",
          "loadType",
          "remark",
        ]);
      },
      // 查询菜单信息，构造菜单树形结构
      queryMenuTree(menuId) {
        this.filterVal = "";
        this.loading = true;
        return this.$http.post(this.getApiList.queryMenuTree, {}).then((res) => {
          this.loading = false;
          if (Array.isArray(res.data)) {
            const curMenuId = menuId || res.data[0].menuId;
            this.data = this.filterTreeData(cloneDeep(res.data));
            this.btnData = this.filterBtnData(cloneDeep(res.data));
            this.$nextTick(() => {
              this.$refs?.tree?.setCurrentKey(curMenuId);
              this.curNode = this.$refs?.tree?.getCurrentNode();
              this.showMenuInfo(this.curNode);
            });
          }
        });
      },
      refreshBtnData() {
        this.$http.post(this.getApiList.queryMenuTree, {}).then((res) => {
          if (Array.isArray(res.data)) {
            this.btnData = this.filterBtnData(cloneDeep(res.data));
          }
        });
      },
      filterTreeData(data) {
        return data.filter((element) => {
          if (element.children?.length > 0) element.children = this.filterTreeData(element.children);
          return element.menuType != "2";
        });
      },
      filterBtnData(data, arr = []) {
        data.forEach((item) => {
          if (item.children?.length > 0) this.filterBtnData(item.children, arr);
          if (item.menuType == "2") arr.push(item);
        });
        return arr;
      },

      // 菜单树，点击事件，加载菜单信息
      menuClick(data) {
        this.curNode = data;
        this.showMenuInfo(data);
      },
      showMenuInfo(data) {
        this.showEditBtn = true;
        this.$refs.form.clearValidate();
        this.fieldTitle = `${t("param.menuManager.cai_dan")}【${data.menuName}】${t(
          "param.menuManager.xin_xi",
        )}`;
        each(this.model, (val, key) => {
          this.model[key] = data[key];
        });
        this.$refs.form.disabledFields();
      },
    },
  };
</script>
<style lang="scss" scoped>
  .menu-manager {
    // height: calc(
    //   100vh - #{$topbar-height} - #{$tabnav-height} - #{$content-margin} * 2
    // ) !important;
    .el-scrollbar {
      position: absolute;
      height: calc(100% - 64px);
      width: calc(100% - 8px);
    }
    .el-button--text {
      color: #66686c;
    }
    .menu-btns-form {
      position: absolute;
      bottom: 0;
      left: 0;
      width: 100%;
      height: 48px;
      padding: 8px 16px;
      box-shadow: 0px -4px 4px -1px rgba(0, 0, 0, 0.09);
      text-align: right;
    }
    .custom-tree-node {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 14px;
      padding-right: 8px;
      .node-label {
        flex: 1;
      }
    }
    .el-tree {
      :deep(.el-tree-node) {
        .el-tree-node__content {
          height: 36px;
        }
      }
    }
  }
</style>
<style lang="scss">
  .fullscreen {
    // .menu-manager {
    //   height: calc(100vh - #{$content-margin} * 2) !important;
    // }
  }
  .menu-manager {
    .kui-aside {
      position: relative;
      padding: 16px 8px !important;
      .el-form-item__content {
        width: 100%;
      }
      .el-form {
        text-align: center;
      }
      .node-content.is-current::before {
        content: "";
        width: 0;
        height: 0;
        position: absolute;
        right: 0;
        top: 12px;
        z-index: 1;
        border-top: 6px solid transparent;
        border-right: 6px solid #ffffff;
        border-bottom: 6px solid transparent;
      }
      .node-content.is-current::after {
        content: "";
        width: 0;
        height: 0;
        position: absolute;
        right: 0;
        top: 11px;
        border-top: 7px solid transparent;
        border-right: 7px solid #d4d7de;
        border-bottom: 7px solid transparent;
      }
    }
    .kui-main {
      position: relative;
    }
  }
  .menu-btns-popper {
    width: 130px;
    padding: 8px 0px !important ;
    margin-top: 5px !important;
    .popover-item {
      padding: 0px 30px 0 16px;
      line-height: 36px;
      &:hover {
        background-color: #f5f7fa;
        cursor: pointer;
      }
      .el-button {
        width: 100%;
        justify-content: flex-start;
        span {
          font-weight: 400;
          color: #000;
        }
      }
    }
  }
  .view-btn {
    margin-right: 8px;
    font-size: 14px;
    color: #111 !important;
    & > i {
      color: var(--color-primary);
      font-size: 14px;
    }
  }
</style>
