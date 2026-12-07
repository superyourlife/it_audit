<!-- 免脱敏设置 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout style="background: #ffffff; padding-bottom: 0">
      <div>
        <kui-field is-block>
          <kui-form-page
            :model="queryModel"
            :items="queryItems"
            @query="onQueryPage"
          ></kui-form-page>
        </kui-field>
        <div style="padding-bottom: 18px; padding-top: 18px; padding-left: 18px;">
          <kui-button :icon="Plus" :onClick="addMaskItemPerm" :text="t('mask.general.add')">
            </kui-button>
        </div>
        <kui-table :data="tableData" :items="outTableItems" style="width: 100%; padding-left: 18px">
          <template #expand="props">
            <kui-table ref="inTable" :data="props.row.maskPermissions" :items="inTableItems" style="padding-left: 39px;padding-right: 39px;">
            </kui-table>
          </template>
        </kui-table>

        <kui-dialog-page
          ref="outDialog"
          title="免脱敏"
          :model="outDialogModel"
          :items="outDialogItems"
        ></kui-dialog-page>

        <!-- 免脱敏菜单抽屉 -->
        <kui-drawer
          ref="menu-drawer"
          v-model="drawerVisible"
          :title="drawerTitle"
          :btns="drawerBtns"
          :size="drawerSize"
          btn-close-test-id="close-drawer"
        >
          <kui-tree
            ref="menuTree"
            :loading="menuLoading"
            :data="menuData"
            :height="treeHeight"
            :label-width="300"
            node-key="menuId"
            :props="{ label: 'menuName' }"
            show-checkbox
            :cascade="false"
            :expand="1"
            test-id="menuTree"
            :is-test="true"
          />
        </kui-drawer>
      </div>
      <template #footer>
        <kui-pagination
          style="padding-bottom: 25px; padding-right: 18px;"
          v-model:current-page="pageStatus.pageNum"
          v-model:page-size="pageStatus.pageSize"
          layout="prev, pager, next, sizes, total, jumper"
          :total="pageStatus.total"
          :onCurrent-change="onPageChange"
          :onSize-change="onPageChange"
          :onNext-change="onPageChange"
          :onPrev-change="onPageChange"
        />
      </template>
    </kui-layout>
  </page-wrapper>
</template>

<script>
  import { Plus } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import getApiList from "./url.config";

  import { difference, map } from "lodash-es";

  const { t } = useI18n();

  const maskItemList = [];

  export default {
    name: "MaskItemPermManage",
    data() {

      return {
        t,
        Plus,
        getApiList,
        showOutAddDialog: false,
        showInAddDialog: false,
        curRow: {},
        queryParam: {
          userNo: "",
          maskItemId: "",
        },
        tableData: [],
        pageStatus: {
          pageNum: 1,
          pageSize: 10,
          total: 0,
        },

        // 查询表单model
        queryModel: {
          userNo: "",
          maskItemName: "",
        },

        // 查询表单项
        queryItems: [
          {
            mold: 'input',
            prop: 'userNo',
            label: t('mask.user.user_no'),
        
          },
          {
            mold: 'select',
            prop: 'id',
            label: t('mask.item.mask_item'),
            placeholder: t('mask.item.mask_item_select_placeholder'),
            clearable: true,
            options: maskItemList,
          },
  
        ],
        outTableItems: [
          {
            type: "expand",
          },

          {
            prop: 'userNo',
            label: t('mask.user.user_no'),
          },
          {
            prop: 'userName',
            label: t('mask.user.user_name'),
          },
          {
            prop: 'grantUser',
            label: t('mask.item.grant_user'),
          },
          {
            prop: 'grantTime',
            label: t('mask.item.grant_time'),
          },
          {
            type: "button",
            btns: [
              {
                key: "add",
                text: t("mask.general.add"),
                click: this.onOutAdd,
              },
              {
                key: "delete",
                text: t("mask.general.remove"),
                click: this.onOutRemove,
              },

            ],
          },
        ],

        inTableItems: [

          {
            prop: 'maskItemName',
            label: t("mask.item.mask_item_name_full"),
          },
          {
            prop: 'noMaskMenuNames',
            label: t('mask.item.no_mask_menu'),
          },
          {
            prop: 'grantUser',
            label: t('mask.item.grant_user'),
          },
          {
            prop: 'grantTime',
            label: t('mask.item.grant_time'),
          },
          {
            type: "button",
            btns: [
              {
                key: "delete",
                text: t("mask.general.remove"),
                click: this.onInRemove,
              },
              {
                key: "no-mask",
                text: t("mask.item.no_mask_menu"),
                click: this.onNoMaskMenuSetting,
              },
            ],
          },

        ],

        // 新增人员免脱敏对话框model
        outDialogModel: {
          userNo: "",
          maskItemName: "",
        },

        // 新增人员免脱敏对话框items
        outDialogItems: [
          {
            mold: "tree-select",
            prop: "userNo",
            label: t("mask.user.user"),
            placeholder: t('mask.user.user_select_placeholder'),
            required: true,
            multiple: false,
            showCheckbox: false,
            collapseTags: true,
            filterable: true,
            clearable: true,
            data: [],
            required: true,
            autoSelect: true,
        
          },
          {
            mold: 'select',
            prop: 'id',
            label: t("mask.item.mask_item"),
            placeholder: t("mask.item.mask_item_select_placeholder"),
            clearable: true,
            options: maskItemList,
            required: true,
          },
  
        ],

        // 脱敏菜单抽屉变量
        drawerVisible: false,
        drawerTitle: "",
        drawerBtns: [
          {
            key: "cancel",
            text: t("mask.general.cancel"),
            type: null,
            click: this.cancelDrawer,
            "is-test": true,
            "test-id": "cancel-drawer",
          },
          {
            key: "ok",
            text: t("mask.general.confirm"),
            click: this.okDrawer,
            "is-test": true,
            "test-id": "ok-drawer",
          },
        ],
        drawerType: "1",
        drawerSize: "500",
        treeHeight: 300,
        menuLoading: false,
        menuData: [],
        oldMenuIds: [],

      };
   
    },

    computed: {
      
    },

    mounted() {
      this.getMaskItemList();
      this.queryMaskItemPermPage(this.queryParam);
    },

    methods: {

      addMaskItemPerm() {
        this.outDialogItems[0].disabled = false;
        this.outDialogItems[0].required = true;
        this.outDialogItems[0].mold = "tree-select";
        this.getMaskItemList();
        this.getSelectUserList();
        this.$refs.outDialog.showAddDialog(
        
          (data) => {
            console.log(data);
            const { userNo, id } = data
            this.$http.post(getApiList.saveMaskItemPerm, {
              "userNo": userNo,
              "maskItemId": id,
            }).then(() => {
              this.$message.success(t("mask.general.add_success"));
              this.$refs.outDialog.hideDialog()
              this.queryMaskItemPermPage({});
              // this.$refs.maskItemPage.formQueryPage();
            });

          },
          () => {
            this.$refs.outDialog.hideDialog()
          },
        );

      },

      getMaskItemList() {
        this.$http.post(getApiList.queryAllMaskItem).then((res) => {
          maskItemList.length = 0;
          res.data.forEach(item => {
              maskItemList.push({
              value: item.id,
              label: item.maskItemName,
            });
          });
    
        });

      },
      
      getSelectUserList() {
        this.$http["post"](this.getApiList.queryUserInfoSimple, {
          searchStr: "",
          pageNum: 0,
          pageSize: 0,
          operExtAttr: "",
        }).then((res) => {
          const selectItem = this.outDialogItems[0];
        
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

      queryMaskItemPermPage(param) {

        this.$http.post(getApiList.queryMaskItemPerm, {
          "pageSize": this.pageStatus.pageSize,
          "pageNum": this.pageStatus.pageNum,
          "userNo": this.queryParam.userNo,
          "maskItemId": this.queryParam.maskItemId,
        }).then((res) => {
  
          this.tableData = res.data;
          this.pageStatus.total = res.total;
    
        });
      },

      onQueryPage(data) {
        this.queryParam.maskItemId = data.id;
        this.queryParam.userNo = data.userNo;
        this.queryMaskItemPermPage({
          "pageSize": this.pageStatus.pageSize,
          "pageNum": this.pageStatus.pageNum,
          "userNo": data.userNo,
          "maskItemId": data.id,
        });
      },

      onPageChange() {
     
        this.queryMaskItemPermPage({
          "pageSize": this.pageStatus.pageSize,
          "pageNum": this.pageStatus.pageNum,
        });
      },

      onOutRemove(data) {
     
        this.$http.post(getApiList.removeMaskItemPerm, {
          "userNo": data.userNo,
        }).then(() => {
          this.$message.success(t("mask.general.remove_success"));
          this.queryMaskItemPermPage({});
        });
      },

      onInRemove(data) {

        this.$http.post(getApiList.removeMaskItemPerm, {
          "userNo": data.userNo,
          "maskItemId": data.maskItemId,
        }).then(() => {
          this.$message.success(t("mask.general.remove_success"));
          this.queryMaskItemPermPage({});
        });
      },

      onOutAdd(data) {

        this.outDialogItems[0].disabled = true;
        this.outDialogItems[0].mold = "input";
        this.outDialogItems[0].value = data.userName;
        this.outDialogItems[0].required = false;
        this.$refs.outDialog.showAddDialog(
        
          (param) => {
       
            const { id } = param
            this.$http.post(getApiList.saveMaskItemPerm, {
              "userNo": data.userNo,
              "maskItemId": id,
            }).then(() => {
              this.$message.success(t("mask.general.add_success"));
              this.$refs.outDialog.hideDialog()
              this.queryMaskItemPermPage({});
              // this.$refs.maskItemPage.formQueryPage();
            });

          },
          () => {
            this.$refs.outDialog.hideDialog()
          },
        );
      },

      onNoMaskMenuSetting(row) {
          this.curRow = row;
          const { userNo, maskItemId } = row;
          this.drawerTitle = t("mask.user.user") + "【" + this.curRow.userName + "】" + 
            t("mask.item.mask_item") + "【" + this.curRow.maskItemName + "】" + t("mask.item.no_mask_menu");
          this.drawerVisible = true;
          this.drawerSize = "380";

          this.menuLoading = true;
          
          this.$http.post(getApiList.queryMaskItemPermPenu, {
            userNo, maskItemId
          }).then((res) => {
    
            if (Array.isArray(res.data)) {
              const rootMenu = {
                menuId: "root",
                menuName: t("mask.item.no_mask_menu"),
                menuType: "0",
                parentMenu: "",
                prevMenu: "",
                children: res.data,
              };
              this.menuData = [rootMenu];
              this.$nextTick(() => {
                // const arr = map(res.data, "menuId");
                const re = [];
                const mapMenuData = function (menuData) {
                  if (menuData.menuId) {

                    if (menuData.noMask === true) {
            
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
                this.oldMenuIds = re;
  
                this.oldMenuIds.forEach((id) => {
                  this.$refs.menuTree.setChecked(id, true, false);
                });
              });
            }
          });
          
        },

        okDrawer() {
          const { userNo, maskItemId } = this.curRow;
          // console.log(this.oldMenuIds);
          // 设置免脱敏菜单
          let menuIds = this.$refs.menuTree.getCheckedKeys();
          const halfMenuIds = this.$refs.menuTree.getHalfCheckedKeys();
 
          menuIds = menuIds.concat(halfMenuIds);
          const rootIndex = menuIds.indexOf("root");
          if (rootIndex > -1) {
            menuIds.splice(rootIndex, 1);
          }
          const delMenu = difference(this.oldMenuIds, menuIds);
          const addMenu = difference(menuIds, this.oldMenuIds);

          if (delMenu.length === 0 && addMenu.length === 0) {
            this.$message.warning(t("mask.general.not_upt_yet"));
            return;
          }
          // console.log(delMenu);
  
          const menus = map(delMenu, (menuId) => {
            return { menuId: menuId, noMask: false };
          }).concat( 
            map (addMenu, (menuId) => {
              return { menuId: menuId, noMask: true };
          }));

          console.log(menus);
          this.$http
            .post(this.getApiList.saveMaskItemPerm, {
              userNo,
              maskItemId,
              menus,
            })
            .then(() => {
              this.$message.success(t("mask.general.modify_success"));
              this.drawerVisible = false;
              this.queryMaskItemPermPage({});
            });

            this.menuData = [];
        },

    
      },

  };

</script>

<style lang="scss">
 
</style>
