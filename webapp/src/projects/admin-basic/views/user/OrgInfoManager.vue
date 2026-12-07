<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout class="org-manager" is-block aside-width="280" main-not-block>
      <template #aside>
        <div class="aside-header">
          <div style="font-size: 16px; font-weight: bold">{{ t("user.org.ji_gou") }}</div>
          <div>
            <kui-button
              type="text"
              test-id="reset"
              tip="导入"
              :icon="Upload"
              :is-test="true"
              @click="showImportDialog"
            />
            <kui-popover v-model:visible="allVisible" placement="right" :width="260">
              <template #default>
                <div style="padding-top: 10px">
                  <div class="exportHeader">
                    <div style="text-align: start; margin-bottom: 5px">{{
                      t("user.org.xuanzhe_daochu_geshi")
                    }}</div>
                    <kui-radio-group v-model="allExportType" :options="exportOpts" />
                  </div>
                  <div style="text-align: right; margin-top: 5px">
                    <kui-button
                      size="small"
                      type="default"
                      :is-test="true"
                      test-id="exportCancel"
                      @click="allVisible = false"
                      >{{ t("user.org.qu_xiao") }}</kui-button
                    >
                    <kui-button
                      type="primary"
                      size="small"
                      :is-test="true"
                      test-id="exportOrg"
                      @click="exportOrginfo"
                      >{{ t("user.org.que_ren") }}</kui-button
                    >
                  </div>
                </div>
              </template>
              <template #reference>
                <span style="margin-left: 10px; text-align: start">
                  <kui-button
                    type="text"
                    test-id="export"
                    :icon="Import"
                    tip="导出"
                    :is-test="true"
                    @click="allVisible = true"
                  />
                </span>
              </template>
            </kui-popover>
          </div>
        </div>

        <div class="aside-content">
          <kui-input
            v-model="filterVal"
            class="tree-input"
            :placeholder="t('user.org.shuru_guanjianzi_guolv')"
            :suffix-icon="Search"
            :is-test="true"
            width="100%"
            fill
          />
          <kui-scrollbar :height="bodyHeight - 160">
            <kui-tree
              ref="tree"
              class="org-manager-tree mt-20px"
              :loading="loading"
              :data="data"
              width="100%"
              :props="{ label: 'orgName' }"
              value-key="orgCode"
              label-key="orgName"
              node-key="orgCode"
              :expand="1"
              highlight-current
              :is-test="true"
              test-id="tree"
              :filter-node-method="filterNode"
              @node-click="orgClick"
            >
              <template #btns="{ node }">
                <kui-tooltip effect="dark" :content="tooltip2">
                  <kui-button
                    :icon="Plus"
                    class="add-menu-btn"
                    type="text"
                    :is-test="true"
                    test-id="addSon"
                    @click="addSonOrg(node.data)"
                  />
                </kui-tooltip>
              </template>
            </kui-tree>
          </kui-scrollbar>
        </div>
      </template>
      <kui-field
        :loading="formLoading"
        :title="fieldTitle"
        is-block
        height="100%"
        style="overflow: auto"
      >
        <template #title-right>
          <kui-button
            class="view-btn"
            type="text"
            :icon="Group"
            :text="t('user.org.chakan_jigou_renyuan')"
            :is-test="true"
            test-id="user"
            @click="showOrgUser"
          />
        </template>

        <kui-form
          ref="form"
          :model="model"
          :items="items"
          :label-width="95"
          :col-num="2"
          :is-test="true"
        />
      </kui-field>
      <div class="org-btns-form">
        <kui-button
          v-if="!showEditBtn"
          key="back"
          :type="null"
          :text="t('user.org.qu_xiao')"
          :is-test="true"
          test-id="back"
          @click="returnOrgInfo"
        />
        <kui-button
          v-if="showEditBtn"
          key="edit"
          :icon="Edit"
          :text="t('user.org.bian_ji')"
          :is-test="true"
          test-id="edit"
          @click="goOrgEdit"
        />
        <kui-button
          v-if="!showEditBtn"
          key="collection"
          :text="t('user.org.bao_cun')"
          :is-test="true"
          test-id="collection"
          @click="saveOrgInfo"
        />
      </div>
      <kui-drawer
        ref="drawer"
        v-model="visible"
        size="600"
        :title="title"
        btn-close-test-id="close-drawer"
      >
        <kui-page
          ref="page1"
          :title="t('user.org.jigou_renyuan_xinxi')"
          :is-block="false"
          :query-url="queryOrgUserInfo"
          :del-url="saveOrgUserInfo"
          :add-url="saveOrgUserInfo"
          delete-key="userNo"
          :trans-query-data="transQueryData"
          :trans-add-data="transAddData"
          :trans-del-data="transDelData"
          :form-prop="formProp"
          :table-prop="tableProp"
          :dialog-prop="dialogProp"
        />
      </kui-drawer>
      
      <kui-dialog
        v-model="importDialogVisible"
        width="468px"
        :title="importDialogTitle"
        :show-cancel-btn="false"
        :show-ok-btn="false"
        :before-close="cancleImportDialogOkCallback"
        :ok-callback="importDialogOkCallback"
        :cancel-callback="cancleImportDialogOkCallback"
        :btns="importDialogBtns"
      >
        <div style="position: relative">
          <kui-loading :visible="importDialogLoading" :text="importDialogText" />
          <kui-upload-pro
            ref="orgInfoImport"
            :action="orgInfoImportAction"
            :file-list="fileList"
            :headers="importHeaders"
            template-id="org-import"
            width="100%"
            :auto-upload="false"
            :is-reconnect="false"
            :websocket="false"
            :on-success="orgInfoImportSuccess"
            :on-error="orgInfoImportError"
            :before-upload="orgInfoImportBeforeUpload"
            :on-change="orgInfoImportChange"
          >
            <kui-button size="small" type="primary" :icon="Files" :stop-click="false">{{
              t("user.org.xuanze_wenjian")
            }}</kui-button>

          </kui-upload-pro>
          <div class="upload-tips file" v-text="tooltip1"></div>
        </div>
        <template #footer>
          <div class="dialog-btns">
            <kui-popover
              v-model="templatePopoverVisible"
              placement="top"
              width="260"
              style="margin-left: 10px; text-align: start"
            >
              <div style="padding-top: 10px">
                <div class="exportHeader">
                  <div style="text-align: start; margin-bottom: 5px">{{
                    t("user.org.xuanzhe_wenjian_geshi")
                  }}</div>
                  <kui-radio-group v-model="templateType" :options="templateTypeOpts" />
                </div>
                <div style="text-align: right; margin-top: 5px">
                  <kui-button size="small" type="quxiao" @click="templatePopoverVisible = false">{{
                    t("user.org.qu_xiao")
                  }}</kui-button>
                  <kui-button type="primary" size="small" @click="templateDownload">{{
                    t("user.org.que_ren")
                  }}</kui-button>
                  
                </div>
              </div>
              <template #reference>
                <kui-button
                  class="download-template-btn"
                  :text="t('user.org.xiazai_muban')"
                  type="text"
                />
              </template>
            </kui-popover>
            <div>
              <kui-button key="cancle" type="default" @click="cancleImportDialogOkCallback">{{
                t("user.org.qu_xiao")
              }}</kui-button>
              <kui-button key="import" @click="importDialogOkCallback">{{
                t("user.org.daoru")
              }}</kui-button>
            </div>
          </div>
        </template>
      </kui-dialog>
    </kui-layout>
  </page-wrapper>
</template>
<script>
  import {
    Edit,
    Files,
    Group,
    Import,
    OfficeBuilding,
    Plus,
    Question,
    Search,
    Upload,
  } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useAppStore } from "@szkingdom.koca/template/store/modules/app";
  import { getLocalStorage } from "@szkingdom.koca/template/utils";
  import { cloneDeep, isEqual } from "lodash-es";
  import { usePageContext } from "@szkingdom.koca/template/hooks";

  import getApiList from "./url.config";
  const { t } = useI18n();
  export default {
    name: "OrgInfoManager",
    data() {
      return {
        // PERMISSIONS: Object.freeze(PERMISSIONS),
        OfficeBuilding,
        Search,
        Upload,
        Plus,
        Group,
        Edit,
        Files,
        Import,
        getApiList,
        t,
        preview: true,
        fileList: [],
        templatePopoverVisible: false,
        templateType: "xlsx",
        templateTypeOpts: [
          {
            value: "xlsx",
            label: "xlsx",
          },
          {
            value: "txt",
            label: "txt",
          },
        ],
        allExportType: "xlsx",
        exportOpts: [
          {
            value: "xlsx",
            label: "xlsx",
          },
          {
            value: "txt",
            label: "txt",
          },
        ],
        tooltip1: t("user.org.tooltip1"),
        tooltip2: t("user.org.tianjia_zijigou"),
        allVisible: false,
        importDialogVisible: false,
        importDialogTitle: t("user.org.daoru_jigou_xinxi"),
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
        title: t("user.org.jigou_renyuan_xinxi"),
        queryOrgUserInfo: "",
        saveOrgUserInfo: "",
        visible: false,
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          items: [
            {
              prop: "userNo",
              label: t("user.org.renyuan_bianhao"),
              rules: { valid: "length[1,8]" },
            },
          ],
        },
        tableProp: {
          "is-test": true,
          showPagi: false,
          showSmallPagi: false,
          btns: [
            {
              key: "add",
              text: t("kui.form.add"),
              icon: Plus,
              click: this.addOrgUser,
            },
          ],
          items: [
            {
              prop: "orgCode",
              label: t("user.org.jigou_daima"),
              editFlag: "4",
            },
            {
              mold: "autocomplete",
              prop: "userNo",
              label: t("user.org.renyuan_bianhao"),
              itemWidth: "100%",
              inputWidth: "400",
              minWidth: 120,
              sortable: true,
              required: true,
              // queryUrl: ApiList.queryUserInfoSimple,
              // queryKey: "searchStr",
              // filterable: true,
              valueKey: "userNo",
              labelKey: ["userNo", "userName"],
              placeholder: t("user.org.renyuan_bianhao_tishi"),
              fetchSuggestions: this.fetchSuggestions,
              rules: [{ required: true, trigger: ["blur", "change"] },{
                validator: (rule, value, callback) => { 
                  const tableData = this.$refs.page1.getData();
                  if(tableData.some(item => item.userNo === value)){
                    callback(new Error('该用户已添加至本机构'));
                  }else{
                    callback();
                  }
                },
                trigger: ["blur", "change"],
              }],
            },
            {
              prop: "userName",
              label: t("user.org.renyuan_xingming"),
              editFlag: "4",
            },
          ],
        },
        dialogProp: {
          "is-test": true,
        },
        filterVal: "",
        treeHeight: "calc(100% - 430px)",
        loading: false,
        formLoading: false,
        data: [],
        fieldTitle: t("user.org.zengjia_jigou_xinxi"),
        model: {
          orgCode: "",
          orgStatus: "0",
          orgType: "0",
          parentOrg: "",
          orgName: "",
          orgFullName: "",
          address: "",
          zipCode: "",
          tel: "",
          remark: "",
        },
        items: [
          {
            prop: "orgCode",
            label: t("user.org.jigou_daima"),
            required: true,
            rules: { valid: "num[1,8]" },
          },
          {
            mold: "select",
            prop: "orgStatus",
            label: t("user.org.jigou_zhuangtai"),
            required: true,
            dict: "ORG_STATUS",
          },
          {
            mold: "select",
            prop: "orgType",
            label: t("user.org.jigou_leixing"),
            required: true,
            dict: "ORG_TYPE",
          },
          {
            mold: "input",
            prop: "parentOrg",
            label: t("user.org.shangji_jigou"),
            disabled: true,
          },
          {
            prop: "orgName",
            label: t("user.org.jigou_mingcheng"),
            rules: [{ valid: "chEnNum[1,32]" }],
            required: true,
            width: 435,
            colspan: 2,
          },
          {
            prop: "orgFullName",
            label: t("user.org.jigou_quancheng"),
            rules: [{ valid: "chEnNum[1,64]" }],
            required: true,
            width: 435,
            colspan: 2,
          },
          {
            prop: "address",
            label: t("user.org.di_zhi"),
            rules: [{ valid: "chEnNum[1,64]" }],
            width: 435,
            colspan: 2,
          },
          {
            prop: "zipCode",
            label: t("user.org.you_bian"),
            rules: { valid: "num[6,6]" },
          },
          {
            prop: "tel",
            label: t("user.org.dian_hua"),
            rules: { valid: "length[0,16]" },
          },
          {
            mold: "textarea",
            prop: "remark",
            label: t("user.org.beizhu_xinxi"),
            width: 445,
            colspan: 2,
            maxlength: 64,
            // showWordLimit: true,
            rules: { valid: "length[1,64]" },
          },
        ],
        editFlag: false,
        curNode: null,
        showEditBtn: true,
        importHeaders: {},
        importDialogLoading: false,
        importDialogText: t("user.org.daoruzhong") + "...",
        importDialogBtns: [
          {
            key: "cancle",
            text: t("user.org.qu_xiao"),
            type: null,
            click: this.cancleImportDialogOkCallback,
          },
          {
            key: "import",
            text: t("user.org.daoru"),
            click: this.importDialogOkCallback,
          },
        ],
        orgInfoImportAction: "",
      };
    },
    computed: {
      appStore() {
        return useAppStore();
      },
      bodyHeight() {
        const { contentHeight } = usePageContext();
        return contentHeight.value;
      },
    },
    watch: {
      filterVal(val) {
        this.$refs.tree.filter(val);
      },
    },
    created() {
      this.queryOrgUserInfo = this.getApiList.queryOrgUserInfo;
      this.saveOrgUserInfo = this.getApiList.saveOrgUserInfo;
      this.orgInfoImportAction = (this.appStore.apiPrefix.USER_URL_PREFIX || "") + "import";
      this.originalModel = cloneDeep(this.model);
    },
    mounted() {
      this.$nextTick(() => {
        this.queryOrgTree();
      });
    },
    methods: {
      filterNode(value, data) {
        if (!value) return true;
        return data.orgName?.indexOf(value) !== -1;
      },
      templateDownload() {
        this.templatePopoverVisible = false;
        this.$http
          .post(
            this.getApiList.templateDownload,
            { displayName: "org_template." + this.templateType },
            { downloadFile: true },
          )
          .then(() => {});
      },
      getBaseUrl(url) {
        if (url !== "") {
          if (url.substring(0, 1) === "/") {
            url = url.substring(1);
          }
          if (url.substring(url.length - 1) !== "/") {
            url = url + "/";
          }
        }
        return url;
      },
      fetchSuggestions(queryString, callback) {
        this.$http["post"](this.getApiList.queryUserInfoSimple, {
          searchStr: "",
          pageNum: 0,
          pageSize: 0,
        }).then((res) => {
          callback(res.data);
        });
      },
      importDialogOkCallback() {
        if (typeof this.$refs.orgInfoImport.submit === "function") {
          this.$refs.orgInfoImport.submit();
        } else {
          this.$refs.orgInfoImport.$refs.upload.$refs.upload.submit();
        }
      },
      orgInfoImportChange(file, fileList) {
        let isReady = false;
        for (let i = 0; i < fileList.length; i++) {
          const item = fileList[i];
          let isSplice = false;
          if (item.name.split(".").length) {
            const fileSuffix = item.name.split(".")[item.name.split(".").length - 1];
            const prohibitArr = ["txt", "xlsx", "xls"];
            if (prohibitArr.indexOf(fileSuffix.toLowerCase()) === -1) {
              this.$message.info(t("user.org.wenjian_leix_bupipei"));
              fileList.splice(i, 1);
              isSplice = true;
            }
          } else {
            fileList.splice(i, 1);
            isSplice = true;
          }
          if (item.size >= 30 * 1024 * 1024 && !isSplice) {
            this.$message.info(t("user.org.chaoguo_wenjian_daxiao_xianzhi") + "(30M)");
            fileList.splice(i, 1);
          } else {
            if (item.status === "ready") {
              this.importDialogBtns[1].disabled = false;
              this.$refs.orgInfoImport.message = 0;
              isReady = true;
            }
          }
        }
        if (!isReady) {
          this.importDialogBtns[1].disabled = true;
        }
      },
      orgInfoImportBeforeUpload() {
        this.importDialogBtns[1].text = t("user.org.daoruzhong");
        this.importDialogBtns[1].disabled = true;
        this.importDialogLoading = true;
      },
      orgInfoImportSuccess(param) {
        this.$message.info(param.msg);
        this.importDialogBtns[1].text = t("user.org.daoru");
        this.importDialogBtns[1].disabled = false;
        this.importDialogLoading = false;
      },
      orgInfoImportError() {
        this.$message.error(t("user.org.jigou_shuju_daoru_shibai"));
        this.importDialogBtns[1].text = t("org.daoru");
        this.importDialogBtns[1].disabled = false;
        this.importDialogLoading = false;
      },
      cancleImportDialogOkCallback() {
        this.$refs.orgInfoImport.fileList = [];
        if (typeof this.$refs.orgInfoImport.clearFiles === "function") {
          this.$refs.orgInfoImport.clearFiles();
        } else {
          this.$refs.orgInfoImport.$refs.upload.$refs.upload.clearFiles();
        }
        this.$refs.orgInfoImport.message = 0;
        this.importDialogVisible = false;
        this.importDialogBtns[1].text = t("user.org.daoru");
        this.importDialogBtns[1].disabled = false;
        this.importDialogLoading = false;
        this.queryOrgTree();
      },
      showImportDialog() {
        if (getLocalStorage("token", false) !== null && getLocalStorage("token", false) !== "") {
          this.importHeaders = {
            Lang: getLocalStorage("language") || "zh-CN",
            Authorization: "Bearer " + (getLocalStorage("token") || ""),
          };
        }
        this.importDialogVisible = true;
      },
      exportOrginfo() {
        this.$http["post"](
          this.getApiList.basicExport,
          {
            bexRequestParam: {
              serviceName: "",
              apiUrl: "/api/queryOrgInfoList",
              param: {},
            },
            data: [],
            fileType: this.allExportType,
            columnInfos: [
              { propertyName: "orgCode", displayName: "机构编号" },
              { propertyName: "orgStatus", displayName: "机构状态" },
              { propertyName: "orgType", displayName: "机构类型" },
              { propertyName: "parentOrg", displayName: "上级机构" },
              { propertyName: "orgName", displayName: "机构名称" },
              { propertyName: "orgFullName", displayName: "机构全称" },
              { propertyName: "address", displayName: "地址" },
              { propertyName: "zipCode", displayName: "邮编" },
              { propertyName: "tel", displayName: "电话" },
              { propertyName: "remark", displayName: "备注" },
            ],
          },
          {
            downloadFile: true,
            successMsg: t("user.org.jigou_shuju_daochu_chenggong"),
          },
        );
      },
      addOrgUser() {
        this.$refs.page1.dialogPage.showAddDialog(
          (data) => {
            typeof this.$refs.page1.transAddData === "function" &&
              this.$refs.page1.transAddData(data);
            this.$refs.page1.dialogProp.loading = true;

            // 添加判断
            // 人员信息查询
            this.$http["post"](this.getApiList.queryUserInfoSimple, { searchStr: data.userNo })
              .then((res) => {
                let flag = false;
                res.data.forEach((element) => {
                  if (element.userNo === data.userNo) {
                    flag = true;
                  }
                });
                // 人员存在
                if (flag) {
                  this.$http[this.$refs.page1.addType](this.$refs.page1.addUrl, data, {
                    successMsg: t("kui.page.add.success", { key: data.userNo }),
                  })
                    .then(() => {
                      this.$refs.page1.dialogProp.loading = false;
                      this.$refs.page1.dialogPage.hideDialog();
                      this.$refs.page1.dialogPage.form.clearValidate();
                      this.$refs.page1.dialogPage.form.clearFields();
                      this.$refs.page1.formQueryPage();
                    })
                    .catch(() => {
                      this.$refs.page1.dialogProp.loading = false;
                    });
                } else {
                  // 人员不存在
                  this.$message.error(t("user.org.renyuan_bucunzai"));
                  this.$refs.page1.dialogProp.loading = false;
                }
              })
              .catch(() => {
                this.$refs.page1.dialogProp.loading = false;
              });
          },
          () => {
            this.$refs.page1.dialogProp.loading = false;
            this.$refs.page1.dialogPage.hideDialog();
            this.$refs.page1.dialogPage.form.clearValidate();
            this.$refs.page1.dialogPage.form.clearFields();
          },
        );
      },
      addSonOrg(data) {
        this.editFlag = false;
        this.showEditBtn = false;
        this.fieldTitle = `${t("user.org.ji_gou")}【${data.orgName}】-${t(
          "user.org.tianjia_zijigou",
        )}`;
        this.$refs.form.resetFields();
        this.$refs.form.enabledFields([
          "orgCode",
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
        this.model.parentOrg = data.orgCode;
      },
      saveOrgInfo() {
        const url = this.editFlag ? this.getApiList.updateOrgInfo : this.getApiList.addOrgInfo;
        if (!isEqual(this.model, this.curNode)) {
          this.$refs.form.valid(() => {
            this.$http
              .post(url, this.model, { successMsg: t("user.org.shuju_baocun_chenggong") })
              .then(() => {
                this.queryOrgTree(this.model.orgCode);
              });
          });
        } else {
          this.$message.warning(t("user.org.shuju_meiyou_xiugai"));
        }
      },
      returnOrgInfo() {
        this.showOrgInfo(this.curNode);
      },
      goOrgEdit() {
        this.editFlag = true;
        this.showEditBtn = false;
        this.fieldTitle = `${t("user.org.ji_gou")}【${this.curNode.orgName}】${t(
          "user.org.xin_xi",
        )}-${t("user.org.xiu_gai")}`;
        this.$refs.form.enabledFields([
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
      },
      queryOrgTree(orgCode) {
        this.filterVal = "";
        this.loading = true;
        return this.$http.post(this.getApiList.queryOrgTreeUrl, {}).then((res) => {
          this.loading = false;
          if (Array.isArray(res.data)) {
            const curOrgCode = orgCode || res.data[0]?.orgCode;
            this.data = res.data;
            this.$nextTick(() => {
              this.$refs.tree.setCurrentKey(curOrgCode);
              this.curNode = this.$refs.tree.getCurrentNode();
              this.showOrgInfo(this.curNode);
            });
          }
        });
      },
      orgClick(data) {
        this.curNode = data;
        this.showOrgInfo(data);
      },
      showOrgInfo(data) {
        if (data.orgCode) {
          this.$refs.form.clearValidate();
          this.formLoading = true;
          this.$http.post(this.getApiList.queryOrgDetail, { orgCode: data.orgCode }).then((res) => {
            const re = cloneDeep(res.data);
            this.model = Object.assign(cloneDeep(this.originalModel), re);
            this.formLoading = false;
            this.fieldTitle = `${t("user.org.ji_gou")}【${data.orgName}】${t("user.org.xin_xi")}`;
            this.$refs.form.disabledFields();
            this.showEditBtn = true;
          });
        }
      },
      showOrgUser() {
        this.visible = true;

        this.title = `${t("user.org.ji_gou")}【${this.curNode.orgName}】${t(
          "user.org.renyuan_xinxi",
        )}`;
        this.$nextTick(() => {
          if (this.$refs.page1.formEl) {
            this.$refs.page1.formEl.resetFields();
            this.$refs.page1.formQueryPage(1);
          }
        });
      },
      transQueryData(data) {
        data.orgCode = this.curNode?.orgCode;
      },
      transAddData(data) {
        data.orgCode = this.curNode?.orgCode;
        data.userNos = [{ userNo: data.userNo, action: "A" }];
      },
      transDelData(data) {
        data.orgCode = this.curNode?.orgCode;
        data.userNos = [{ userNo: data.userNo, action: "D" }];
      },
      resize() {
        this.$nextTick(() => {
          // this.treeHeight = calcEleFitHeight(this.$refs.tree.$el, 'kui-aside');
        });
      },
    },
  };
</script>
<style lang="scss" scoped>
  .org-manager {
    .el-scrollbar {
      position: absolute;
      height: calc(100% - 64px);
      width: calc(100% - 8px);
    }
  }
  // height: calc(100vh - #{$topbar-height} - #{$tabnav-height}  - #{$content-margin} * 2) !important;
  .org-manager-tree .kui-tree-node {
    .el-button--text {
      color: #66686c;
    }
    > .node-content {
      height: 36px;
      .custom-tree-node .node-icon {
        color: #d9d9d9;
        &.kui-icon-office-building {
          color: #7fb3ff;
        }
      }
      &.is-current {
        .custom-tree-node .node-icon {
          &.kui-icon-office-building {
            color: #3261ff;
          }
        }
      }
    }
  }
  .kui-loading-relative {
    min-height: unset !important;
  }

  .org-btns-form {
    position: absolute;
    bottom: 0;
    left: 0;
    width: 100%;
    height: 48px;
    padding: 8px 16px;
    box-shadow: 0px -4px 4px -1px rgba(0, 0, 0, 0.09);
    text-align: right;
    box-sizing: border-box;
  }
  .kui-field {
    .view-btn {
      margin-right: 8px;
      font-size: 14px !important;
      color: #111;
      i {
        color: var(--color-primary);
        font-size: 14px;
      }
    }
  }
  :deep(.kui-aside) {
    padding: 0 !important;
    .aside-header {
      display: flex;
      justify-content: space-between;
      padding: 0px 16px;
      padding-top: 20px;
      color: #1d2129;
      align-items: center;
      // line-height: 48px;
      h4 {
        display: inline-block;
        margin: 0;
        font-size: calc(var(--font-size-base) + 2px);
      }
    }
    .aside-content {
      padding: 16px 16px 16px 16px;
      .filter-header {
        display: flex;
        justify-content: space-between;
      }
      .tree-input {
        .el-input__wrapper {
          border-radius: 2px;
          .el-input__inner {
            border: none;
          }
          .el-input--mini .el-input__icon {
            line-height: 28px;
          }
        }
      }
      .el-tree-node__content {
        border-radius: 2px;
      }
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
  :deep(.kui-main) {
    position: relative;
  }
  .upload-tips {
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
  .dialog-btns {
    display: flex;
    justify-content: space-between;
  }
  .download-template-btn {
    color: #111 !important;
    left: 30px;
    &:hover {
      color: var(--kui-color-primary) !important;
    }
  }
  .add-menu-btn {
    position: absolute;
    right: 8px;
  }
</style>
<style lang="scss">
  // @import 'scss/mixin/layout-variables.scss';
  .custom-tree-node {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 14px;
    padding-right: 8px;
  }
</style>
