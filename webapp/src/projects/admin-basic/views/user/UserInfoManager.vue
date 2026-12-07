<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="page"
      :title="t('user.user.renyuan_xinxi')"
      remote-pagi
      :query-url="getApiList.queryUserInfoAll"
      :auto-query="false"
      :form-prop="formProp"
      :table-prop="tableProp"
    >
      <template #userName="{ row }">
        <kui-button :key="row.userName" type="text" :data="row" @click="userNameClick(row)">
          {{ row.userName }}
        </kui-button>
      </template>
    </kui-page>
    <kui-import
      v-model="importDialogVisible"
      template-id="user-import"
      row-key="user_code"
      :template-url="getApiList.tempDownload"
      :upload-url="getApiList.fileUploadAndAnalysis"
      :import-url="getApiList.fileImport"
    />
    <!-- 人员信息详情-->
    <kui-dialog v-model="detailVisible" width="900" :title="detailTitle">
      <kui-sform
        label-width="100"
        item-width="270"
        :model="detailModel"
        :items="detailItems"
        :field-arr="detailFieldArr"
      />
    </kui-dialog>
    <!-- 设置角色 设置机构 设置厂商 菜单权限-->
    <kui-drawer
      ref="drawer"
      v-model="drawerVisible"
      class="user-manager-drawer"
      :title="drawerTitle"
      :btns="drawerBtns"
      :size="drawerSize"
      btn-close-test-id="close-drawer"
    >
      <kui-transfer
        v-if="drawerType === '1'"
        v-model="userRoles"
        :titles="[t('user.user.daixuan_juese'), t('user.user.yi_yongyou_juese')]"
        :data="roleArr"
        :filter-placeholder="t('user.user.qing_shuru_sousuo_neirong')"
        height="100%"
        value-key="roleNo"
        label-key="roleName"
        :filter-method="filterMethod"
        test-id="transfer"
        :is-test="true"
      />
      <kui-tree
        v-if="drawerType === '2'"
        ref="orgTree"
        :loading="orgLoading"
        :data="orgData"
        :height="treeHeight"
        :label-width="300"
        node-key="orgCode"
        highlight-current
        :props="{ label: 'orgName' }"
      />
      <MenuAuth
        v-if="drawerType === '3'"
        :menuData="menuData"
        :menuLoading="menuLoading"
        ref="menuTree"
      />
      <kui-form
        v-if="drawerType === '4'"
        ref="pwdForm"
        :model="pwdModel"
        :items="pwdItems"
        :inline="false"
        :is-test="true"
      />
      <kui-form
        v-if="drawerType === '5'"
        ref="allPwdForm"
        :model="allPwdModel"
        :items="allPwdItems"
        :is-test="true"
      />
      <!-- 设置厂商 -->
      <div v-if="drawerType === '6'" class="vendor-drawer">
        <div class="vendor-search">
          <kui-input
            v-model="vendorKeyword"
            :prefix-icon="searchIcon"
            :placeholder="t('user.user.qing_shuru_changshang_mingcheng')"
            clearable
            style="flex: 1"
            @keyup.enter="searchVendorList"
            @clear="searchVendorList"
          />
          <kui-button type="primary" @click="searchVendorList">
            {{ t("user.user.chaxun") }}
          </kui-button>
        </div>
        <kui-table
          ref="vendorTable"
          :data="vendorList"
          :items="vendorTableItems"
          :loading="vendorLoading"
          row-key="vendorId"
          highlight-current-row
          :current-row-key="selectedVendorId"
          max-height="320"
          @row-click="handleVendorRowClick"
        />
        <div class="vendor-pagination">
          <kui-pagination
            layout="total, prev, pager, next"
            :total="vendorTotal"
            :page-size="vendorPageSize"
            :current-page="vendorPageNum"
            @current-change="handleVendorPageChange"
          />
        </div>
      </div>
    </kui-drawer>
    <!-- 人员信息 新增，修改 -->
    <user-info-dialog ref="userInfoDialog" @refresh-table="handleRefreshTable" />
  </page-wrapper>
</template>

<script>
  import { Import, Plus, Question, RefreshLeft, Search } from "@szkingdom.koca/icons-vue";
  import { PageWrapper } from "@szkingdom.koca/template/components/Page";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useGlobSetting } from "@szkingdom.koca/template/hooks";
  import { useAppStore } from "@szkingdom.koca/template/store/modules/app";
  import { encrypt_ECB } from "@szkingdom.koca/template/utils";
  import { dateFormat } from "@szkingdom.koca/template/utils/date";
  import { difference, map } from "lodash-es";
  import MenuAuth from "./components/MenuAuth.vue";
  import avatarSvg from "../../images/avatar.svg";
  import UserInfoDialog from "./components/UserInfoDialog.vue";
  import getApiList from "./url.config";
  import vendorApiList from "./vendor.url.config";

  const { t } = useI18n();
  export default {
    name: "UserInfoManager",
    components: {
      UserInfoDialog,
      PageWrapper,
      MenuAuth,
    },
    inject: ["contentHeight"],
    data() {
      return {
        dialogLoading: true,
        t,
        getApiList,
        vendorApiList,
        searchIcon: Search,
        exportUrl: "admin/export",
        importDialogVisible: false,
        questionBtn: [
          {
            key: "question",
            text: "",
            type: "text",
            color: "#ccc",
            size: "medium",
            icon: Question,
          },
        ],
        userInfoDialogVisible: false,
        userInfoDialogMode: "",
        currentUserNo: "",
        orgNameSuggestionRequestId: 0,
        formProp: {
          class: "user-manager-query-form",
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 70,
          auth: {
            query: "10101102",
          },
          items: [
            {
              prop: "orgCode",
              label: t("user.user.jigou_daima"),
              rules: { valid: "numEn[1,8]" },
              labelWidth: 70,
              "is-test": true,
            },
            {
              mold: "autocomplete",
              prop: "orgName",
              label: t("user.user.jigou_mingcheng"),
              labelWidth: 70,
              clearable: true,
              triggerOnFocus: false,
              debounce: 300,
              valueKey: "value",
              labelKey: "label",
              fetchSuggestions: this.fetchOrgNameSuggestions,
            },
            {
              prop: "userNo",
              label: t("user.user.renyuan_bianhao"),
              rules: { valid: "numEn[1,8]" },
              labelWidth: 70,
            },
            {
              prop: "userName",
              label: t("user.user.xing_ming"),
              rules: { valid: "chEnNum[1,32]" },
              labelWidth: 70,
            },
            {
              mold: "select",
              prop: "userStatus",
              label: t("user.user.zhuang_tai"),
              dict: "USER_STATUS",
              clearable: true,
              labelWidth: 70,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          exportTable: true,
          exportProp: {
            text: t("user.user.daochu"),
            fileName: t("user.user.daochu"),
            auth: "10101105",
            api: getApiList.queryUserInfoAll,
            exportUrl: getApiList.fileExport,
            fileNameLimit: 16,
          },
          tableProp: {
            rowKey: "userNo",
          },
          btns: [
            {
              key: "add",
              text: t("user.user.renyuan_xinzeng"),
              icon: Plus,
              click: this.userInfoAdd,
              "is-test": true,
              auth: "10101103",
            },
            {
              key: "pwdReset",
              text: t("user.user.mima_chongzhi"),
              icon: RefreshLeft,
              click: this.resetPwd,
              type: "default",
              "is-test": true,
              auth: "10101109",
            },
            {
              key: "import",
              text: t("user.user.daoru"),
              icon: Import,
              click: this.showImportDialog,
              type: "default",
              auth: "10101104",
              "is-test": true,
            },
          ],
          items: [
            {
              type: "select",
              reserveSelection: true,
            },
            {
              prop: "userNo",
              label: t("user.user.renyuan_bianhao"),
              sortable: true,
              minWidth: 120,
            },
            {
              prop: "userName",
              label: t("user.user.xing_ming"),
            },
            {
              prop: "userStatus",
              label: t("user.user.zhuang_tai"),
              dict: "USER_STATUS",
              badgeObj: {
                0: { status: "success", text: "正常" },
                1: { status: "warning", text: "冻结" },
                2: { status: "danger", text: "注销" },
                3: { status: "warning", text: "锁定" },
              },
              minWidth: 120,
            },
            {
              prop: "userRoles",
              label: t("user.user.jue_se"),
              minWidth: 150,
              options: [],
              multiple: true,
              valueKey: "roleNo",
              labelKey: "roleName",
            },
            {
              prop: "orgCode",
              label: t("user.user.jigou_daima"),
              sortable: true,
              minWidth: 120,
            },
            {
              prop: "orgName",
              label: t("user.user.jigou_mingcheng"),
              minWidth: 150,
            },
            {
              prop: "vendorName",
              label: t("user.user.changshang_mingcheng"),
              minWidth: 180,
            },
            {
              prop: "mobileTel",
              label: t("user.user.shouji_haoma"),
              minWidth: 130,
            },
            {
              prop: "email",
              label: t("user.user.you_xiang"),
              minWidth: 180,
            },
            {
              prop: "idType",
              label: t("user.user.zhengjian_leixing"),
              dict: "ID_TYPE",
              minWidth: 120,
            },
            {
              prop: "idCode",
              label: t("user.user.zhengjian_haoma"),
              minWidth: 190,
            },
            {
              type: "button",
              fixed: "right",
              minWidth: 250,
              btnFilter: this.btnFilter,
              "is-test": true,
              btns: [
                {
                  key: "update",
                  text: t("user.user.bian_ji"),
                  click: this.userInfoEdit,
                  auth: "10101106",
                },
                {
                  key: "role",
                  text: t("user.user.shezhi_juese"),
                  click: this.changeUserRole,
                  auth: "10101107",
                },
                {
                  key: "org",
                  text: t("user.user.shezhi_jigou"),
                  click: this.changeUserOrg,
                  auth: "10101108",
                },
                {
                  key: "vendor",
                  text: t("user.user.shezhi_changshang"),
                  click: this.changeUserVendor,
                  auth: "10101114",
                },
                {
                  key: "pwdReset",
                  text: t("user.user.mima_chongzhi"),
                  click: this.changeUserPwd,
                  auth: "10101109",
                },
                {
                  key: "menuAuth",
                  text: t("user.user.caidan_quanxian"),
                  click: this.changeUserMenuAuth,
                  auth: "10101110",
                },
                {
                  key: "freeze",
                  text: t("user.user.yonghu_dongjie"),
                  click: this.userFreeze,
                  auth: "10101113",
                },
                {
                  key: "unfreeze",
                  text: t("user.user.yonghu_jiedong"),
                  click: this.userUnFreeze,
                  auth: "10101111",
                },
                {
                  key: "cancel",
                  text: t("user.user.yonghu_zhuxiao"),
                  click: this.userCancel,
                  auth: "10101112",
                },
              ],
            },
          ],
        },
        detailVisible: false,
        detailTitle: t("user.user.renyuan_xiangqing"),
        detailModel: {},
        detailItems: [
          {
            prop: "userIcon",
            label: t("user.ownInfo.tou_xiang"),
            labelWidth: "100",
            valueWidth: "calc(100% - 100px)",
            styleItem: {
              marginBottom: "20px",
            },
            renderValue(h, val) {
              return h("img", {
                src: val ? val : avatarSvg,
                class: "avatar-img",
                style: {
                  width: "100px",
                  height: "100px",
                  borderRadius: "50%",
                },
              });
            },
          },
          {
            prop: "userNo",
            label: t("user.user.renyuan_bianhao"),
          },
          {
            prop: "userName",
            label: t("user.user.xing_ming"),
          },
          {
            prop: "userStatus",
            label: t("user.user.zhuang_tai"),
            dict: "USER_STATUS",
          },
          {
            prop: "mobileTel",
            label: t("user.user.shouji_haoma"),
          },
          {
            prop: "email",
            label: t("user.user.you_xiang"),
          },
          {
            prop: "idType",
            label: t("user.user.zhengjian_leixing"),
            dict: "ID_TYPE",
          },
          {
            prop: "idCode",
            label: t("user.user.zhengjian_haoma"),
          },
          {
            prop: "idBeginDate",
            label: t("user.user.zhengjian_kaishi_riqi"),
            formatter: this.formatter,
          },
          {
            prop: "idExpDate",
            label: t("user.user.zhengjian_jieshu_riqi"),
            formatter: this.formatter,
          },
          {
            prop: "idAddress",
            label: t("user.user.zhengjian_dizhi"),
            colspan: 2,
            valueWidth: 440,
          },
          {
            prop: "idIssAgcy",
            label: t("user.user.fazheng_jiguan"),
            colspan: 2,
            valueWidth: 440,
          },
          {
            prop: "address",
            label: t("user.user.lianxi_dizhi"),
            colspan: 2,
            valueWidth: 440,
          },
          {
            prop: "userCode",
            label: t("user.user.renyuan_daima"),
          },
          {
            prop: "userType",
            label: t("user.user.renyuan_leixing"),
            dict: "USER_TYPE",
          },
          {
            prop: "createDate",
            label: t("user.user.zhuce_riqi"),
            formatter: this.formatter,
          },
          {
            prop: "cancelDate",
            label: t("user.user.zhuxiao_riqi"),
            formatter: this.formatter,
          },
          {
            prop: "birthday",
            label: t("user.user.chusheng_riqi"),
            formatter: this.formatter,
          },
          {
            prop: "sex",
            label: t("user.user.xing_bie"),
            dict: "SEX",
          },
          {
            prop: "nationality",
            label: t("user.user.min_zu"),
            dict: "NATIONALITY",
          },
          {
            prop: "citizenship",
            label: t("user.user.guo_ji"),
            dict: "CITIZENSHIP",
          },
          {
            prop: "education",
            label: t("user.user.xue_li"),
            dict: "EDUCATION",
          },
          {
            prop: "nativePlace",
            label: t("user.user.ji_guan"),
          },
          {
            prop: "zipCode",
            label: t("user.user.you_bian"),
          },
          {
            prop: "remark",
            label: t("user.user.beizhu_xinxi"),
            colspan: 2,
            valueWidth: 440,
          },
          {
            prop: "jobNo",
            label: t("user.user.gong_hao"),
          },
          {
            prop: "officeTel",
            label: t("user.user.bangong_dianhua"),
          },
          {
            prop: "QQ",
            label: t("user.user.QQ"),
          },
          {
            prop: "fax",
            label: t("user.user.chuan_zhen"),
          },
        ],
        detailFieldArr: [
          {
            title: t("user.user.jiben_xinxi"),
            propArr: [
              "userNo",
              "userName",
              "userStatus",
              "idType",
              "idCode",
              "mobileTel",
              "email",
              "address",
              "idIssAgcy",
              "idAddress",
              "idBeginDate",
              "idExpDate",
            ],
          },
          {
            title: t("user.user.qita_xinxi"),
            propArr: [
              "userCode",
              "userType",
              "createDate",
              "cancelDate",
              "birthday",
              "sex",
              "nationality",
              "citizenship",
              "education",
              "nativePlace",
              "zipCode",
              "remark",
            ],
          },
          {
            title: t("user.user.tuozhan_xinxi"),
            propArr: ["jobNo", "officeTel", "QQ", "fax"],
          },
        ],
        // 设置角色，设置机构，设置菜单权限 抽屉变量
        drawerVisible: false,
        drawerTitle: "",
        drawerBtns: [
          {
            key: "cancel",
            text: t("user.user.qu_xiao"),
            type: null,
            click: this.cancelDrawer,
            "is-test": true,
            "test-id": "cancel-drawer",
          },
          {
            key: "ok",
            text: t("user.user.que_ren"),
            click: this.okDrawer,
            "is-test": true,
            "test-id": "ok-drawer",
          },
        ],
        drawerType: "1",
        drawerSize: "500",
        treeHeight: 300,
        roleArr: [],
        userRoles: [],
        orgLoading: false,
        orgData: [],
        // 设置厂商
        vendorLoading: false,
        vendorKeyword: "",
        vendorList: [],
        vendorPageNum: 1,
        vendorPageSize: 20,
        vendorTotal: 0,
        selectedVendorId: "",
        selectedVendorName: "",
        vendorTableItems: [
          {
            prop: "vendorName",
            label: t("user.user.changshang_mingcheng"),
            minWidth: 220,
          },
          {
            prop: "vendorId",
            label: t("user.user.changshang_bianhao"),
            width: 120,
          },
        ],
        menuLoading: false,
        menuData: [],
        // 重置密码 变量
        pwdModel: {
          pwd: "",
          pwd2: "",
        },
        // 表格上方批量重置密码
        allPwdModel: {
          pwd: "",
          pwd2: "",
          type: "0",
        },
        pwdItems: [
          {
            prop: "pwd",
            label: t("user.user.xin_mima"),
            showPassword: true,
            required: true,
            itemWidth: 320,
            labelWidth: 80,
            rules: { valid: "nch[0,32]" },
          },
          {
            prop: "pwd2",
            label: t("user.user.queren_mima"),
            showPassword: true,
            required: true,
            itemWidth: 320,
            labelWidth: 80,
            rules: { valid: "nch[0,32]" },
          },
        ],
        allPwdItems: [
          {
            prop: "type",
            mold: "radio-group",
            label: t("user.user.chongzhi_leixing"),
            required: true,
            options: [
              { value: "0", label: t("user.user.suo_you_yong_hu") },
              { value: "1", label: t("user.user.yi_gou_xuan_yong_hu") },
            ],
            itemWidth: 320,
            labelWidth: 80,
          },
          {
            prop: "pwd",
            label: t("user.user.xin_mima"),
            showPassword: true,
            required: true,
            itemWidth: 320,
            labelWidth: 80,
            rules: { valid: "nch[0,32]" },
          },
          {
            prop: "pwd2",
            label: t("user.user.queren_mima"),
            showPassword: true,
            required: true,
            itemWidth: 320,
            labelWidth: 80,
            rules: { valid: "nch[0,32]" },
          },
        ],
      };
    },
    computed: {
      appStore() {
        return useAppStore();
      },
      globalSetting() {
        return useGlobSetting();
      },
    },
    created() {
      this.detailFieldArr[0].propArr.unshift("userIcon");
    },
    mounted() {
      this.$nextTick(() => {
        this.tableProp.loading = true;
        this.$http
          .post(this.getApiList.queryRoleInfoSimple, {})
          .then((res) => {
            this.roleArr = res.data || [];
            const index = this.tableProp.items.findIndex(function (item) {
              return item.prop === "userRoles";
            });
            if (index > -1) {
              this.tableProp.items[index].options = this.roleArr;
            }
          })
          .catch(() => {})
          .finally(() => {
            this.tableProp.loading = false;
            this.$refs.page.formQueryPage(1);
          });
      });
    },
    methods: {
      resetPwd() {
        const selectedUser = this.$refs.page.tableEl.getSelectionRows();
        this.allPwdModel = {
          pwd: "",
          pwd2: "",
          type: selectedUser.length ? "1" : "0",
        };
        this.curRow = {};
        this.drawerTitle = `${t("user.user.renyuan_xinxi")}-${t(
          "user.user.piliang_mima_chongzhi",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "5";
        this.drawerSize = "390";
      },
      fetchOrgNameSuggestions(queryString, callback) {
        const requestId = ++this.orgNameSuggestionRequestId;
        const orgName = queryString.trim();
        if (!orgName) {
          callback([]);
          return;
        }
        this.$http
          .get(this.getApiList.queryOrgNames, { orgName })
          .then((res) => {
            if (requestId !== this.orgNameSuggestionRequestId) {
              return;
            }
            // 旧请求也可能在下一次防抖查询前返回，需同时校验当前输入。
            if (queryString !== this.formProp.model.orgName) {
              callback([]);
              return;
            }
            const names = Array.isArray(res.data) ? res.data : [];
            callback(names.map((name) => ({ value: name, label: name })));
          })
          .catch(() => {
            if (requestId === this.orgNameSuggestionRequestId) {
              callback([]);
            }
          });
      },
      filterMethod(query, item) {
        return item.roleName.indexOf(query) > -1;
      },
      loadVendorList() {
        this.vendorLoading = true;
        this.$http
          .post(this.vendorApiList.vendorPage, {
            keyword: this.vendorKeyword,
            pageNum: this.vendorPageNum,
            pageSize: this.vendorPageSize,
          })
          .then((res) => {
            this.vendorList = res.data || [];
            this.vendorTotal = Number(res.total || this.vendorList.length);
            const selected =
              this.vendorList.find(
                (item) => String(item.vendorId) === String(this.selectedVendorId),
              ) ||
              this.vendorList.find((item) => item.vendorName === this.selectedVendorName);
            if (selected) {
              this.selectedVendorId = selected.vendorId;
              this.selectedVendorName = selected.vendorName;
            }
          })
          .catch(() => {
            this.vendorList = [];
            this.vendorTotal = 0;
          })
          .finally(() => {
            this.vendorLoading = false;
          });
      },
      searchVendorList() {
        this.vendorPageNum = 1;
        this.loadVendorList();
      },
      handleVendorPageChange(pageNum) {
        this.vendorPageNum = pageNum;
        this.loadVendorList();
      },
      handleVendorRowClick(row) {
        this.selectedVendorId = row.vendorId;
        this.selectedVendorName = row.vendorName;
      },
      showImportDialog() {
        this.importDialogVisible = true;
      },
      // 过滤行按钮
      btnFilter(row, btn) {
        let flag = true;
        if (row.userStatus === "2") {
          // 注销之后不能进行操作
          flag = false;
        } else if (btn.key === "freeze") {
          flag = row.userStatus === "0";
        } else if (btn.key === "unfreeze") {
          flag = row.userStatus === "1";
        } else if (btn.key === "cancel") {
          flag = row.userStatus !== "2";
        }
        return flag;
      },
      handleRefreshTable() {
        this.$refs.page.formQueryPage();
      },
      userInfoAdd() {
        this.$refs.userInfoDialog.add();
      },
      userInfoEdit(row) {
        this.$refs.userInfoDialog.edit(row);
      },
      userNameClick(row) {
        const { userNo, userName } = row;
        this.$http.post(this.getApiList.queryUserDetailBex, { userNo }).then(async (res) => {
          const userIcon = res.data.userIcon;
          this.detailModel = { ...res.data, userIcon: null };
          try {
            if (userIcon) {
              const data = await this.$http.post(
                this.getApiList.avatarDownload,
                { fileCode: userIcon },
                { config: { responseType: "blob" } },
              );
              const blob = data.response.data;
              const reader = new FileReader();
              reader.readAsDataURL(blob);
              reader.onload = (e) => {
                this.$nextTick(() => {
                  this.detailModel.userIcon = e.target.result;
                });
              };
            }
          } catch (err) {
            this.detailModel.userIcon = null;
            console.log("获取用户头像出错: ", err);
          }
          this.detailTitle = `${t("user.user.renyuan_xiangqing")}-【${userNo}-${userName}】`;
          this.detailVisible = true;
        });
      },
      okDrawer() {
        const { userNo } = this.curRow;
        if (this.drawerType === "1") {
          // 设置角色
          const oldRoles = this.curRow.userRoles ? this.curRow.userRoles.split(",") : [];
          const dif1 = difference(oldRoles, this.userRoles);
          const dif2 = difference(this.userRoles, oldRoles);
          if (dif1.length === 0 && dif2.length === 0) {
            this.$message.warning(t("user.user.juese_meiyou_xiugai"));
            return;
          }
          this.$http
            .post(
              this.getApiList.saveUserRole,
              { userNo, roleNos: this.userRoles },
              { successMsg: t("user.user.juese_shezhi_chenggong") },
            )
            .then(() => {
              this.drawerVisible = false;
              this.$refs.page.formQueryPage();
            });
        } else if (this.drawerType === "2") {
          // 设置机构
          const oldOrg = this.curRow?.orgCode;
          const curOrg = this.$refs.orgTree.getCurrentNode();
          if (!curOrg) {
            return;
          }
          const userOrg = curOrg?.orgCode;
          if (oldOrg === userOrg) {
            this.$message.warning(t("user.user.jigou_meiyou_xiugai"));
            return;
          }
          this.$http
            .post(
              this.getApiList.saveUserOrg,
              { userNo, orgCode: userOrg },
              { successMsg: t("user.user.jigou_shezhi_chenggong") },
            )
            .then(() => {
              this.drawerVisible = false;
              this.$refs.page.formQueryPage();
            });
        } else if (this.drawerType === "6") {
          // 设置厂商
          if (!this.selectedVendorId) {
            this.$message.warning(t("user.user.qing_xuanze_changshang"));
            return;
          }
          const currentVendorName = this.curRow.vendorName || "";
          if (currentVendorName && currentVendorName === this.selectedVendorName) {
            this.$message.warning(t("user.user.changshang_meiyou_xiugai"));
            return;
          }
          this.$http
            .post(
              this.vendorApiList.assignVendor,
              { userNo, vendorId: this.selectedVendorId },
              { successMsg: t("user.user.changshang_shezhi_chenggong") },
            )
            .then(() => {
              this.drawerVisible = false;
              this.$refs.page.formQueryPage();
            });
        } else if (this.drawerType === "3") {
          // 设置菜单权限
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
            this.$message.warning(t("user.user.caidanquanxian_meiyou_xiugai"));
            return;
          }
          const menus = map(delMenu, (menuId) => {
            return { menuId: menuId, action: "D" };
          }).concat(
            map(addMenu, (menuId) => {
              return { menuId: menuId, action: "A" };
            }),
          );
          this.$http
            .post(
              this.getApiList.saveUserMenuExec,
              { userNo, menus },
              { successMsg: t("user.user.caidanquanxian_shezhi_chenggong") },
            )
            .then(() => {
              this.drawerVisible = false;
            });
        } else if (this.drawerType === "4") {
          // 重置密码
          this.$refs.pwdForm.valid(() => {
            if (this.pwdModel.pwd !== this.pwdModel.pwd2) {
              this.$message.error(t("user.user.mima_butong"));
            } else {
              this.$confirm(t("user.user.queren_chongzhi_mima"), t("user.user.tishi"), {
                type: "warning",
              })
                .then(() => {
                  this.$http
                    .post(
                      this.getApiList.userPwdReset,
                      { userNo, pwd: encrypt_ECB(this.pwdModel.pwd) },
                      { successMsg: t("user.user.mima_chongzhi_chenggong") },
                    )
                    .then(() => {
                      this.drawerVisible = false;
                    });
                })
                .catch(() => {});
            }
          });
        } else if (this.drawerType === "5") {
          // 批量重置密码
          this.$refs.allPwdForm.valid(async () => {
            if (this.allPwdModel.pwd !== this.allPwdModel.pwd2) {
              this.$message.error(t("user.user.mima_butong"));
              return;
            }
            let userNoList = [];
            // 重置表格已勾选用户
            if (this.allPwdModel.type === "1") {
              userNoList = this.$refs.page.tableEl.getSelectionRows().map((item) => item.userNo);
              if (!userNoList.length) {
                this.$message.error(t("user.user.meiyou_gouxuan_yonghu"));
                return;
              }
            }
            this.$confirm(t("user.user.queren_chongzhi_mima"), t("user.user.tishi"), {
              type: "warning",
            })
              .then(async () => {
                await this.$http.post(
                  this.getApiList.batchPwdReset,
                  { userNoArray: userNoList, plainPwd: encrypt_ECB(this.allPwdModel.pwd) },
                  { successMsg: t("user.user.mima_chongzhi_chenggong") },
                );
                this.drawerVisible = false;
              })
              .catch(() => {});
          });
        }
      },
      cancelDrawer() {
        this.drawerVisible = false;
      },
      // 设置角色
      changeUserRole(row) {
        this.curRow = row;
        const { userNo, userName } = row;
        this.drawerTitle = `${t("user.user.ren_yuan")}【${userNo}-${userName}】-${t(
          "user.user.shezhi_juese",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "1";
        this.drawerSize = "auto";
        this.userRoles = row.userRoles ? row.userRoles.split(",") : [];
      },
      // 设置机构
      changeUserOrg(row) {
        this.curRow = row;
        const { userNo, userName, orgCode } = row;
        this.drawerTitle = `${t("user.user.ren_yuan")}【${userNo}-${userName}】-${t(
          "user.user.shezhi_jigou",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "2";
        this.drawerSize = "auto";
        if (this.orgData.length > 0) {
          this.$refs.orgTree.setCurrentKey(orgCode);
        } else {
          this.orgLoading = true;
          this.$http.post(this.getApiList.queryOrgTreeUrl, {}).then((res) => {
            this.orgLoading = false;
            if (Array.isArray(res.data)) {
              this.orgData = res.data;
              this.$nextTick(() => {
                this.$refs.orgTree.setCurrentKey(orgCode);
              });
            }
          });
        }
      },
      // 设置厂商
      changeUserVendor(row) {
        this.curRow = row;
        const { userNo, userName } = row;
        this.drawerTitle = `${t("user.user.ren_yuan")}【${userNo}-${userName}】-${t(
          "user.user.shezhi_changshang",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "6";
        this.drawerSize = "640";
        this.selectedVendorId = "";
        this.selectedVendorName = row.vendorName || "";
        this.vendorKeyword = row.vendorName || "";
        this.vendorPageNum = 1;
        this.vendorList = [];
        this.vendorTotal = 0;
        this.loadVendorList();
      },
      changeUserPwd(row) {
        this.pwdModel = {
          pwd: "",
          pwd2: "",
        };
        this.curRow = row;
        const { userNo, userName } = row;
        this.drawerTitle = `${t("user.user.ren_yuan")}【${userNo}-${userName}】-${t(
          "user.user.mima_chongzhi",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "4";
        this.drawerSize = "auto";
      },
      changeUserMenuAuth(row) {
        this.curRow = row;
        const { userNo, userName } = row;
        this.drawerTitle = `${t("user.user.ren_yuan")}【${userNo}-${userName}】-${t(
          "user.user.shezhi_caidanquanxian",
        )}`;
        this.drawerVisible = true;
        this.drawerType = "3";
        this.drawerSize = "auto";
        this.$nextTick(() => {
          if (this.menuData.length > 0) {
            this.loadUserMenuAuth(userNo);
          } else {
            this.menuLoading = true;
            const queryMenu =
              this.appStore.apiPrefix.PARAM_URL_PREFIX + this.appStore.getFrameUrlList.queryMenu;
            this.$http.post(queryMenu, {}).then((res) => {
              this.orgLoading = false;
              if (Array.isArray(res.data)) {
                const rootMenu = {
                  loadType: "0",
                  menuIcon: "kui-icon-menu",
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
                  this.loadUserMenuAuth(userNo);
                });
              }
            });
          }
        });
      },
      // 查询人员的菜单权限
      loadUserMenuAuth(userNo) {
        this.menuLoading = true;
        // 重置状态
        this.$refs.menuTree.treeRef.setCheckedKeys([], false);
        this.$http
          .post(this.getApiList.queryUserMenuExec, {
            userNo,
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
      // 冻结
      userFreeze(row) {
        const { userNo, userName } = row;
        this.$confirm(
          t("user.user.que_ren") + `【${userNo}-${userName}】` + t("user.user.dong_jie") + "?",
          t("user.user.yonghu_dongjie"),
          {
            type: "warning",
          },
        ).then(() => {
          this.$http
            .post(
              this.getApiList.userFreezeUrl,
              { userNo },
              { successMsg: t("user.user.dong_jie") + t("user.user.cheng_gong") + "!" },
            )
            .then(() => {
              row.userStatus = "1";
              this.$refs.page.formQueryPage();
            });
        });
      },
      // 解冻
      userUnFreeze(row) {
        const { userNo, userName } = row;
        this.$confirm(
          t("user.user.que_ren") + `【${userNo}-${userName}】` + t("user.user.jie_dong") + "?",
          t("user.user.yonghu_jiedong"),
          {
            type: "warning",
          },
        ).then(() => {
          this.$http
            .post(
              this.getApiList.userUnfreezeUrl,
              { userNo },
              { successMsg: t("user.user.jie_dong") + t("user.user.cheng_gong") + "!" },
            )
            .then(() => {
              row.userStatus = "0";
              this.$refs.page.formQueryPage();
            });
        });
      },
      // 注销
      userCancel(row) {
        const { userNo, userName } = row;
        this.$confirm(
          t("user.user.que_ren") + `【${userNo}-${userName}】` + t("user.user.zhu_xiao") + "?",
          t("user.user.yonghu_zhuxiao"),
          {
            type: "warning",
          },
        ).then(() => {
          this.$http
            .post(
              this.getApiList.userCancelUrl,
              { userNo },
              { successMsg: t("user.user.zhu_xiao") + t("user.user.cheng_gong") + "!" },
            )
            .then(() => {
              row.userStatus = "2";
              this.$refs.page.formQueryPage();
            });
        });
      },
      formatter(val) {
        if (!val || val === undefined) {
          return "";
        }
        if ((val.indexOf("-") === -1 || val.indexOf("/") === -1) && val.length === 8) {
          val = val.substring(0, 4) + "/" + val.substring(4, 6) + "/" + val.substring(6);
        }
        const re = dateFormat(val, t("user.ownInfo.dateFormat")) || val;
        return re;
      },
    },
  };
</script>
<style lang="scss">
  .user-manager-query-form.kui-form.el-form--inline .el-form-item {
    margin-right: 24px;
  }

  .vendor-drawer {
    height: 100%;
  }
  .vendor-search {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;

    .kui-input {
      flex: 1;
    }
  }
  .vendor-pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 12px;
  }
  .user-manager-drawer .kui-tree-node > .node-content .custom-tree-node .node-icon {
    color: #d9d9d9;
  }
  .user-manager-drawer .el-button.el-button--primary.el-transfer__button {
    // padding: 10px;
  }
  .upload-tips.file {
    position: absolute;
    top: 10px;
    right: 0;
    width: 310px;
    padding-left: 12px;
    line-height: 13px;
    font-size: 13px;
    color: #8e9095;
    word-break: break-word;
  }
  .download-template-btn {
    position: absolute;
    bottom: 30px;
    color: #111 !important;
    left: 30px;
    &:hover {
      color: var(--kui-color-primary) !important;
    }
  }
</style>
