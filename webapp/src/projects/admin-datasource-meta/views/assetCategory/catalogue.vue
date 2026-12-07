<template>
  <page-wrapper fixed-height content-full-height>
    <ui-com-split v-show="showMain && hideHistory" :left-fold="true">
      <template #left>
        <ui-com-container type="split">
          <div class="leftareal">
            <h2>{{ t("datasourceMeta.catalogue.title") }}</h2>
            <div class="search">
              <kui-input
                v-model="name"
                class="searchinput"
                :placeholder="t('datasourceMeta.catalogue.searchPlaceholder')"
              >
                <template #append>
                  <kui-button :type="null" icon="kui-icon-search" @click="queryList" />
                </template>
              </kui-input>
            </div>
            <div class="sourcelist">
              <kui-tree
                ref="treeRef"
                :data="datalist"
                :loading="treeLoading"
                :render-content="renderNodeLabel"
                :is-current-show-check="false"
                :expand-on-click-node="true"
                :expand="true"
                children-key="dataSourceConnectionVos"
                :hover-show-check="true"
                value-key="id"
                label-key="name"
                style="width: 100%"
                height="100%"
                @node-click="handleNodeClick"
              />
            </div>
          </div>
        </ui-com-container>
      </template>
      <template #right>
        <ui-com-page
          ref="pageRef"
          :form-model="formModel"
          :form-items="formItems"
          :columns="columns"
          :query-url="queryUrl"
          :page-padding="0"
          :auto-query="false"
          :queryBtnText="t('datasourceMeta.kace.chaxun')"
          @selection-change="handleRowSelect"
        >
          <template #tableTopLeft>
            <div class="toolbartable">
              <div class="btntool">
                <kui-button
                  :auth="permission.catalogue.getCatalogue"
                  type="primary"
                  icon="kui-icon-offline"
                  :text="t('datasourceMeta.catalogue.collectButton')"
                  @click="reSetmenu"
                />
                <kui-button
                  :auth="permission.catalogue.manualInput"
                  :type="null"
                  style="margin-left: 5px"
                  icon="kui-icon-plus"
                  :text="t('datasourceMeta.catalogue.manualInput')"
                  @click="handleAdd"
                />
                <kui-button
                  :auth="permission.catalogue.del"
                  :type="null"
                  style="margin-left: 5px"
                  icon="kui-icon-delete"
                  class="btn-hover-danger"
                  :text="t('datasourceMeta.catalogue.batchDelete')"
                  @click="handleDelete"
                />
                <kui-button
                  :auth="permission.catalogue.import"
                  :type="null"
                  style="margin-left: 5px"
                  icon="kui-icon-upload"
                  :text="t('datasourceMeta.catalogue.importButton')"
                  @click="importClick"
                />
                <kui-button
                  :auth="permission.catalogue.export"
                  :type="null"
                  style="margin-left: 5px"
                  icon="kui-icon-download"
                  :text="t('datasourceMeta.catalogue.exportButton')"
                  @click="handleDownload('1')"
                />
                <!-- <kui-popover
                  :auth="permission.catalogue.export"
                  placement="bottom-start"
                  :append-to-body="false"
                  style="margin-left: 5px"
                  trigger="hover"
                >
                  <template #reference>
                    <kui-button :type="null" icon="kui-icon-download" text="{{ t('datasourceMeta.catalogue.exportButton') }}" />
                  </template>

                  <div ref="exportMenuListRef">
                    <p
                      v-for="item in exportTypeList"
                      :key="item.key"
                      class="menuExport"
                      align="left"
                    >
                      <kui-button
                        class="exportBtn"
                        :text="item.name"
                        type="text"
                        @click="handleDownload(item.exportType)"
                      />
                    </p>
                  </div>
                </kui-popover> -->
              </div>
              <div v-show="percentage > 0 && percentage < 100" class="progressareal">
                <div>{{ t("datasourceMeta.catalogue.progressText") }}</div>
                <div class="progresstool">
                  <kui-tooltip effect="dark" :content="msg" placement="bottom">
                    <kui-progress :percentage="percentage" />
                  </kui-tooltip>
                </div>
              </div>
            </div>
          </template>
        </ui-com-page>
      </template>
    </ui-com-split>
    <catalogue-page
      v-show="!showMain"
      ref="cataloguePageRef"
      @change-show-main-page="showMainPage"
    />
    <kui-drawer
      ref="drawerRef"
      v-model="visible"
      :title="t('datasourceMeta.catalogue.drawerTitle')"
      :btns="drawerbtns"
      @closed="closedDialog"
    >
      <!-- <kui-input disabled style="width:100%" placeholder="请确定采集以下选择范围内数据"></kui-input> -->
      <div class="scama">
        <div>
          <kui-input
            v-model="filterText"
            style="width: 100%; margin-bottom: 10px"
            :placeholder="t('datasourceMeta.catalogue.filterPlaceholder')"
          />
        </div>
        <!-- <div class="checkareal">
              <el-checkbox v-model="checkAll" :indeterminate="isIndeterminate" @change="handleCheckAllChange">全选</el-checkbox>
              <el-checkbox-group v-model="schemaNames" @change="handleCheckedCitiesChange">
                <el-checkbox v-for="schema in schemaOpts" :key="schema" :label="schema">{{ schema }}</el-checkbox>
              </el-checkbox-group>
            </div> -->
        <div class="checkareal">
          <kui-tree
            v-if="visible"
            ref="elTreeRef"
            class="dida-el-tree"
            node-key="id"
            style="width: 100%"
            :props="treeProps"
            :default-expanded-keys="['all']"
            :filter-node-method="filterNode"
            :load="loadNode"
            lazy
            show-checkbox
          />
        </div>
      </div>
    </kui-drawer>
    <import-dialog ref="importDialogRef" accept="xlsx" @success-action="importSuccess" />
    <!-- 引用列表 -->
    <kui-dialog
      v-model="showImportList"
      :title="t('datasourceMeta.catalogue.importListTitle')"
      width="65%"
      :show-ok-btn="false"
      :show-cancel-btn="false"
    >
      <kui-table
        ref="tableRef"
        v-loading="tableLoading"
        style="width: 100%"
        :max-height="400"
        :data="importList"
        :items="importTablecolumns"
      />
    </kui-dialog>
    <!-- 变更历史 -->
    <ui-com-page
      v-show="!hideHistory"
      ref="pageHistoryRef"
      :form-model="formModel"
      :form-items="[]"
      :columns="columns"
      :show-paging="false"
      :btns="btns"
      :query-url="queryUrlHistory"
      :auto-query="false"
      use-virtual
    />
  </page-wrapper>
</template>

<script setup name="catalogue" lang="ts">
  import { nextTick, onBeforeUnmount, onMounted, reactive, ref, resolveComponent } from "vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource-meta/config/system_const";
  import * as api from "@/projects/admin-datasource-meta/api/api.js";
  import importDialog from "@/projects/admin-datasource-meta/components/import-dialog.vue";
  import permission from "@/projects/admin-datasource-meta/config/permission";
  import { formatDate } from "@/projects/admin-datasource-meta/utils/utils.js";
  import cataloguePage from "./cataloguePage.vue";

  // const $permission = usePermissionStoreWithOut();
  const { t } = useI18n();

  const status = [
    { value: "0", label: t("datasourceMeta.catalogue.unchanged") },
    { value: "1", label: t("datasourceMeta.catalogue.changed") },
  ];

  const treeProps = {
    label: "name",
    children: "children",
    isLeaf: "leaf",
  };

  const filterText = ref("");
  const checkAll = ref(false);
  const isIndeterminate = ref(true);
  const queryUrl = api.metaDataQueryPage;
  const queryUrlHistory = api.metadataHisQueryByTableId;
  const name = ref("");
  const msg = ref("");
  const schemaNames = ref([]);
  const visible = ref(false);
  const showImportList = ref(false);
  const tableLoading = ref(false);
  const datalist = ref([]);
  const selectData = ref([]);
  const importList = ref([]);
  const treeLoading = ref(false);
  const schemaOpts = ref([]);
  const showMain = ref(true);
  const hideHistory = ref(true);
  const percentage = ref(0);
  const treeRef = ref();
  const pageRef = ref();
  const exportMenuListRef = ref();
  const cataloguePageRef = ref();
  const drawerRef = ref();
  const elTreeRef = ref();
  const importDialogRef = ref();
  const tableRef = ref();
  const pageHistoryRef = ref();

  const progressTime = ref();

  const formModel = reactive({
    name: "",
    type: "",
    connectionId: "",
    tableId: "",
    changedStatus: "",
  });
  const btns = ref([
    {
      type: null,
      label: t("datasourceMeta.catalogue.back"),
      icon: "kui-icon-back",
      click: () => {
        hideHistory.value = true;
      },
    },
  ]);
  const drawerbtns = ref([
    {
      text: t("datasourceMeta.catalogue.cancel"),
      key: "cancel",
      type: null,
      click: () => {
        drawerRef.value.closeDrawer();
      },
    },
    {
      text: t("datasourceMeta.catalogue.confirm"),
      key: "ok",
      click: () => {
        confirmReSetmenu();
      },
    },
  ]);
  const exportTypeList = ref([
    { name: t("datasourceMeta.catalogue.exportTypeTable"), key: "table", exportType: "1" },
    // { name: "原子指标导出", key: "indices", exportType: "2" },
  ]);

  // Computed
  const columns = computed(() => {
    return [
      {
        type: "selection",
        align: "center",
        visible: showMain.value && hideHistory.value,
      },
      {
        prop: "name",
        label: t("datasourceMeta.catalogue.tableName"),
        minWidth: "180",
        align: "left",
      },
      {
        prop: "chineseName",
        label: t("datasourceMeta.catalogue.tableChineseName"),
        minWidth: "180",
        align: "left",
      },
      {
        prop: "changedStatus",
        label: t("datasourceMeta.catalogue.changeFlag"),
        width: "100",
        visible: showMain.value && hideHistory.value,
        // formatter: (row)=>{
        //   return status.find(el=> el.value === row.changedStatus)?.label;
        // },
        render: renderStatus,
        align: "center",
      },
      {
        prop: "collectFlag",
        label: t("datasourceMeta.catalogue.collectType"),
        width: "100",
        formatter: (row) => {
          return row.collectFlag === "1"
            ? t("datasourceMeta.catalogue.autoCollect")
            : t("datasourceMeta.catalogue.manualCollect");
        },
        align: "center",
      },
      {
        prop: "type",
        label: t("datasourceMeta.catalogue.storageType"),
        dict: "DATASOURCE_STORAGE_TYPE",
        width: "100",
        align: "center",
      },
      {
        prop: "dbName",
        label: t("datasourceMeta.catalogue.database"),
        width: "140",
        align: "center",
      },
      {
        prop: "schemaName",
        label: t("datasourceMeta.catalogue.schemaName"),
        width: "140",
        align: "center",
      },
      {
        prop: "createTime",
        label: t("datasourceMeta.catalogue.createTime"),
        minWidth: "190",
        formatter: (row) => {
          return formatDate(new Date(row.createTime), "fullData", "-", ":");
        },
        align: "center",
      },
      {
        prop: "updateTime",
        label: t("datasourceMeta.catalogue.updateTime"),
        minWidth: "190",
        formatter: (row) => {
          return formatDate(new Date(row.updateTime), "fullData", "-", ":");
        },
        align: "center",
      },
      {
        prop: "operation",
        label: t("datasourceMeta.catalogue.operation"),
        width: 150,
        // visible: $permission.isAuth(permission.catalogue.edit),
        align: "center",
        fixed: "left",
        showOverflowTooltip: false,
        render: renderAction,
      },
    ];
  });

  const formItems = computed(() => {
    return [
      {
        type: "kui-input",
        prop: "name",
        label: t("datasourceMeta.catalogue.tableName"),
      },
      {
        type: "kui-select",
        prop: "type",
        label: t("datasourceMeta.catalogue.storageType"),
        props: {
          dict: "DATASOURCE_STORAGE_TYPE",
        },
      },
      {
        type: "kui-select",
        prop: "changedStatus",
        label: t("datasourceMeta.catalogue.changeFlag"),
        props: {
          options: status,
          labelKey: "label",
          valueKey: "value",
        },
      },
    ];
  });

  const importTablecolumns = computed(() => {
    return [
      {
        prop: "didaModuleName",
        label: t("datasourceMeta.catalogue.moduleName"),
        minWidth: "180",
        "show-overflow-tooltip": true,
        align: "left",
      },
      {
        prop: "id",
        label: t("datasourceMeta.catalogue.taskId"),
        minWidth: "180",
        "show-overflow-tooltip": true,
        align: "left",
      },
      {
        prop: "name",
        label: t("datasourceMeta.catalogue.taskName"),
        minWidth: "180",
        "show-overflow-tooltip": true,
        align: "left",
      },
    ];
  });

  //watch
  watch(filterText, (val) => {
    elTreeRef.value.filter(val);
  });

  // Methods
  const filterNode = (value, data) => {
    if (!value) return true;
    return data.name.toLowerCase().indexOf(value.toLowerCase()) !== -1;
  };

  const loadNode = (node, resolve) => {
    if (node.level === 0) {
      return resolve([{ name: t("datasourceMeta.catalogue.selectAll"), leaf: false, id: "all" }]);
    }
    if (node.level > 1) {
      // console.log(node);
      // Replace httpClient with your HTTP request library
      // Replace api.getAllTable with your API endpoint
      httpClient
        .post(api.getAllTable, {
          connectionId: formModel.connectionId,
          schemaNames: [`${node.data.name}`],
        })
        .then((res) => {
          const data = res.data.map((el) => ({
            name: el.name,
            id: el.id,
            schema: node.data.name,
            leaf: true,
          }));
          resolve(data);
        });
      return resolve([]);
    }
    const data = schemaOpts.value.map((el) => ({
      name: el,
      id: el,
      // leaf: true
    }));
    resolve(data);
  };

  const handleCheckAllChange = (val) => {
    schemaNames.value = val ? schemaOpts.value : [];
    isIndeterminate.value = false;
  };

  const handleCheckedCitiesChange = (value) => {
    const checkedCount = value.length;
    checkAll.value = checkedCount === schemaOpts.value.length;
    isIndeterminate.value = checkedCount > 0 && checkedCount < schemaOpts.value.length;
  };

  const renderStatus = (h, { row }) => {
    return h(
      "span",
      {
        style: {
          color: row.changedStatus === "0" ? "" : "#67C23A",
        },
      },
      status.find((el) => el.value === row.changedStatus)?.label,
    );
  };

  const queryList = () => {
    treeLoading.value = true;
    httpClient
      .post(api.dataSourceConnectionQueryAll, { name: name.value })
      .then((res) => {
        datalist.value = res.data;
        if (res.data.length === 0 || !res.data) {
          treeLoading.value = false;
          return;
        }
        nextTick(() => {
          treeLoading.value = false;
          treeRef.value.setCurrentKey(res.data[0]?.dataSourceConnectionVos[0]?.id);
          handleNodeClick(res.data[0]?.dataSourceConnectionVos[0]);
        });
      })
      .catch(() => {
        treeLoading.value = false;
      });
  };
  const dynamicSrc = (imageName) => {
    let re = new URL(`../../images/db/${imageName}`, import.meta.url);
    return re.href;
  };
  const renderNodeLabel = (h, node) => {
    if (node.data.dataSourceConnectionVos) {
      return h("span", [
        h("span", {
          class: node.data.icon || "icon-shujuyuan1",
          style: { color: "#4a83dc", "margin-right": "4px" },
        }),
        node.data.name,
      ]);
    } else {
      return h(
        "div",
        {
          props: {
            style: { display: "flex", "align-items": "center" },
          },
        },
        [
          h(resolveComponent("kui-image"), {
            style: {
              width: "25px",
              height: "25px",
              "margin-right": "10px",
              "vertical-align": "middle",
            },
            src: dynamicSrc(node.data.logo),
          }),
          h("span", node.data.name),
        ],
      );
    }
  };

  const handleNodeClick = (data) => {
    if (data.dataSourceConnectionVos) return;
    formModel.connectionId = data?.id;
    pageRef.value.handleQuery();
    queryProgress();
  };

  const handleAdd = () => {
    showMain.value = false;
    nextTick(() => {
      cataloguePageRef.value.changeShowStatus(true, "A");
    });
  };

  const handleDelete = () => {
    const ids = selectData.value.map((item) => item.id);
    if (ids.length === 0) {
      ElMessage({
        type: "info",
        message: t("datasourceMeta.catalogue.selectAtLeastOne"),
      });
      return;
    }
    ElMessageBox.confirm(
      t("datasourceMeta.catalogue.deleteConfirmMessage"),
      t("datasourceMeta.catalogue.tip"),
      {
        confirmButtonText: "确定",
        cancelButtonText: t("datasourceMeta.catalogue.cancel"),
        type: "warning",
      },
    )
      .then(() => {
        httpClient
          .post(api.metaDataRemoveBatch, { ids })
          .then(() => {
            pageRef.value.handleQuery();
          })
          .catch(() => {});
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: t("datasourceMeta.catalogue.deleteCanceled"),
        });
      });
  };

  const handleRowSelect = (data) => {
    selectData.value = data;
  };

  const handleUpdate = async (row) => {
    const { data } = await httpClient.post(api.metaDataQueryByPrimaryKey, row);
    cataloguePageRef.value.changeShowStatus(true, "U", data);
    showMain.value = false;
  };

  const handleDetail = async (row) => {
    const url = hideHistory.value ? api.metaDataQueryByPrimaryKey : api.metadataHisQueryById;
    const { data } = await httpClient.post(url, row);
    cataloguePageRef.value.changeShowStatus(true, "V", data);
    showMain.value = false;
  };

  const renderAction = (h, { row }) => {
    return hideHistory.value
      ? h("p", [
          h(resolveComponent("kui-button"), {
            type: SYS_PAGE_CONST.TABLE.UPD_TYPE,
            tip: t(SYS_PAGE_CONST.TABLE.UPD_TEXT),
            icon: SYS_PAGE_CONST.TABLE.UPD_ICON,
            // vShow: hideHistory.value,
            auth: permission.catalogue.edit,
            style: {
              height: "100%",
              padding: "0px",
              marginRight: "5px",
            },
            directives: [
              {
                name: "permission",
                value: permission.catalogue.edit,
              },
              {
                name: "show",
                value: hideHistory.value,
              },
            ],
            onClick: () => {
              handleUpdate(row);
            },
          }),
          h(resolveComponent("kui-button"), {
            type: "text",
            tip: t("datasourceMeta.catalogue.detail"),
            icon: "kui-icon-document",

            style: {
              marginRight: "5px",
              height: "100%",
              padding: "0px",
            },
            onClick: () => {
              handleDetail(row);
            },
          }),
          h(resolveComponent("kui-button"), {
            type: "text",
            tip: t("datasourceMeta.catalogue.importList"),
            icon: "kui-icon-vision",

            style: {
              marginRight: "5px",
              height: "100%",
              padding: "0px",
            },
            directives: [
              {
                name: "show",
                value: hideHistory.value,
              },
            ],

            onClick: () => {
              showImportListDialog(row);
            },
          }),
          h(resolveComponent("kui-button"), {
            type: "text",
            tip: t("datasourceMeta.catalogue.changeHistory"),
            icon: "kui-icon-server",

            style: {
              height: "100%",
              padding: "0px",
            },
            directives: [
              {
                name: "show",
                value: hideHistory.value,
              },
            ],
            onClick: () => {
              formModel.tableId = row.id;
              hideHistory.value = false;
              (pageHistoryRef.value as any).handleQuery();
            },
          }),
        ])
      : h("p", [
          h(resolveComponent("kui-button"), {
            type: "text",
            tip: t("datasourceMeta.catalogue.detail"),
            icon: "kui-icon-document",
            style: {
              marginRight: "5px",
              height: "100%",
              padding: "0px",
            },
            onClick: () => {
              handleDetail(row);
            },
          }),
        ]);
  };

  const showMainPage = () => {
    showMain.value = true;
    pageRef.value.handleQuery();
  };

  const closedDialog = () => {
    filterText.value = "";
    schemaNames.value = [];
  };

  const reSetmenu = () => {
    if (selectData.value.length === 0) {
      httpClient
        .post(api.metaDataCollectListSchema, {
          connectionId: formModel.connectionId,
        })
        .then((res) => {
          schemaOpts.value = res.data;
          filterText.value = "";
          visible.value = true;
        });
    } else {
      const tableIds = selectData.value.map((item) => item.id);
      httpClient.post(api.reCollectMetadataDetail, { tableIds }).then(() => {
        ElMessage.success(t("datasourceMeta.catalogue.collectSuccess"));
      });
    }
  };

  const confirmReSetmenu = () => {
    // console.log(treeRef.value.getCheckedNodes(false, false));
    const data = elTreeRef.value.getCheckedNodes(false, false).filter((el) => el.id !== "all");
    if (data.length === 0) {
      ElMessage.info(t("datasourceMeta.catalogue.noSchemaSelected"));
    } else {
      const obj = {};
      const checkAllSchame = data.filter((el) => !el.schema);
      const arr = checkAllSchame.map((item) => item.name);
      const halfCheckData = data.filter((el) => el.schema).filter((op) => !arr.includes(op.schema));
      arr.map((item) => {
        obj[item] = ["CheckAll"];
      });
      halfCheckData.map((item) => {
        if (obj[item.schema]) {
          obj[item.schema].push(item.name);
        } else {
          obj[item.schema] = [`${item.name}`];
        }
      });
      httpClient
        .post(api.collectMetadata, {
          connectionId: formModel.connectionId,
          schemaNames: obj,
        })
        .then(() => {
          ElMessage.success(t("datasourceMeta.catalogue.collectingMetadata"));
          drawerRef.value.closeDrawer();
          visible.value = false;
          queryProgress();
        });
    }
  };

  const getProgress = () => {
    progressTime.value = setTimeout(() => {
      queryProgress();
    }, 5000);
  };

  const queryProgress = () => {
    if (formModel.connectionId === "") return;
    httpClient
      .post(api.collectMetadataGetCollectProgress, {
        connectionId: formModel.connectionId,
      })
      .then((res) => {
        percentage.value = res.data.progress;
        msg.value = res.data.msg;
        if (res.data.status === "2") {
          clearTimeout(progressTime.value);
          progressTime.value = null;
          pageRef.value.handleQuery();
        } else {
          getProgress();
        }
      })
      .catch(() => {});
  };

  const handleDownload = async (exportType) => {
    const apiUrl = exportType === "1" ? api.metaDataExportMetaData : api.metaDataExportAtomIndices;
    if (selectData.value.length) {
      const param = {
        connectionId: formModel.connectionId,
        tableIds: selectData.value.map((item: any) => item.id),
      };
      httpClient.post(apiUrl, param, { downloadFile: true }).then(() => {});
    } else {
      ElMessageBox.alert(
        t("datasourceMeta.catalogue.selectAtLeastOne"),
        t("datasourceMeta.catalogue.tip"),
        {
          confirmButtonText: t("datasourceMeta.catalogue.confirm"),
          confirmButtonClass: "kui-icon-check",
          type: "warning",
        },
      );
    }
  };

  const importClick = () => {
    importDialogRef.value.changeShowStatus(true);
  };

  const importSuccess = (res) => {
    httpClient
      .post(api.metaDataImportMetaData, {
        fileCode: res.body.fileCode,
        connectionId: formModel.connectionId,
      })
      .then(() => {
        pageRef.value.handleQuery();
      });
  };

  const showImportListDialog = async (row) => {
    showImportList.value = true;
    tableLoading.value = true;
    const { data } = await httpClient.post(api.metadataQueryDependRelation, {
      tableId: row.id,
    });
    importList.value = data;
    tableLoading.value = false;
  };

  onMounted(() => {
    queryList();
  });

  onBeforeUnmount(() => {
    clearTimeout(progressTime.value);
    progressTime.value = null;
  });
</script>

<style lang="scss" scoped>
  :deep(.ui-com-container) {
    padding: 0px !important;
  }
  :deep(.drawer-main) > div {
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  .leftareal {
    height: 100%;
    width: 100%;
    display: flex;
    padding: 5px;
    flex-direction: column;
    .sourcelist {
      flex: 1;
      margin-top: 8px;
      overflow: auto;
    }
    .search {
      display: flex;
      margin-top: 10px;
      .searchinput {
        margin-right: 5px;
        flex: 1;
      }
    }
  }
  .scama {
    height: 100%;
    width: 100%;
    display: flex;
    flex-direction: column;
    > div {
      padding: 0px;
    }
    .checkareal {
      flex: 1;
      overflow: scroll;
    }
  }
  :deep(.form-toolbar-content) > div {
    width: 100%;
  }
  .toolbartable {
    width: 100%;
    display: flex;
    justify-content: space-between;
    .progressareal {
      width: 400px;
      display: flex;
      align-items: center;
      > div {
        line-height: var(--form-height);
      }
      .progresstool {
        padding-left: 8px;
        flex: 1;
      }
    }
  }
  .menuExport {
    border-bottom: 1px solid var(--top-border-color);
  }
  .exportBtn {
    margin: 0px var(--dac-menu-padding);
    height: var(--form-height) !important;
    line-height: var(--form-height) !important;
    color: var(--top-user-color);
  }
  .menuExport:hover {
    background-color: rgba(250, 235, 215, 0.3);
  }
  .exportBtn:hover {
    color: var(--color-primary);
  }
</style>
