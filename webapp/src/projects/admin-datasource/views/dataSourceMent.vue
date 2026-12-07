<template>
  <page-wrapper fixed-height content-full-height class="dataDriven">
    <ui-com-split :left-fold="true">
      <template #left>
        <ui-com-container style="padding: 5px 12px" type="split">
          <kui-field
            :title="t('datasource.dataSource.title')"
            :hairline="false"
            height="100%"
            :btns="btns"
            class="main-field-area"
          >
            <div class="search">
              <kui-input
                v-model="name"
                class="searchinput"
                :placeholder="t('datasource.dataSource.pleaseInputConnection')"
              >
                <template #append>
                  <kui-button
                    type="default"
                    :loading="treeLoading"
                    icon="kui-icon-search"
                    @click="queryList"
                  />
                </template>
              </kui-input>
              <kui-button
                id="addBtn"
                :auth="permission.dataSourceMent.add"
                icon="kui-icon-plus"
                type="default"
                @click="addhandle"
              />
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
                :btns="nodeBtns"
                children-key="dataSourceConnectionVos"
                :hover-show-check="true"
                value-key="id"
                label-key="name"
                style="width: 100%"
                height="100%"
                @node-click="handleNodeClick"
                @node-mouseenter="mouseHover"
              />
            </div>
          </kui-field>
          <!-- <div class="leftareal">
            <p style="font-size: 1.2rem">数据连接</p>
           
          </div> -->
        </ui-com-container>
      </template>
      <template #right>
        <div>
          <div class="formShow" :style="{ height: height + 'px' }">
            <div class="title-hearder" style="margin-left: 10px">
              <div>
                <kui-image
                  style="width: 25px; height: 25px; margin-right: 10px; vertical-align: middle"
                  :src="dynamicSrc(driverlogo)"
                />
                <span style="font-weight: 600; letter-spacing: 2px; color: #0082cf">{{
                  title + "/" + driverName
                }}</span>
              </div>
            </div>
            <div class="right-content">
              <ment-form ref="mentFormRef" />
            </div>
            <kui-button-group class="footerbtn" :btns="btnsRight" />
            <!-- </kui-field> -->
          </div>
        </div>
      </template>
    </ui-com-split>
    <!-- 新增编辑弹框 -->
    <ment-form-add ref="mentFormAddRef" @saveform="queryList" />
    <DataMigration v-model="showExport" />
  </page-wrapper>
</template>

<script setup lang="ts">
  import { computed, nextTick, onMounted, reactive, ref, resolveComponent, onUnmounted } from "vue";
  import { usePermission, useI18n } from "@szkingdom.koca/template/hooks";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage, ElMessageBox } from "element-plus";
  import {
    SYS_PAGE_CONST,
    isIE,
  } from "@/projects/admin-datasource/config/system_const";
  import * as api from "@/projects/admin-datasource/api/api.js";
  import permission from "@/projects/admin-datasource/config/permission";
  import DataMigration from "./data-migration";
  // 引入密码加密所需
  import mentFormAdd from "./addMentFormDialog.vue";
  import mentForm from "./sourceMentForm.vue";
  import { usePageContext } from "@szkingdom.koca/template/hooks";

  const $permission = usePermission();
  const { t } = useI18n();
  const dynamicSrc = (imageName) => {
    let re = new URL(`../images/db/${imageName}`, import.meta.url);
    return re.href;
  };
  const treeRef = ref();
  const mentFormRef = ref();
  const mentFormAddRef = ref();

  const showExport = ref(false);

  const name = ref("");
  const treeLoading = ref(false);
  const showdetail = ref(false);
  const title = ref("DB2");
  const driverlogo = ref("db2_name.jpg");
  const driverName = ref("oracle");
  const tableDataDetail = ref([]);
  const treeBtns = ref([]);
  const datalist = ref([]);
  const tableSelectData = ref([]);
  const windowHeight = ref(document.documentElement.clientHeight);

  const nowData = reactive({
    category: "",
  });

  const formDetail = ref({
    name: "",
    type: "",
    database: "",
    schema: "",
  });
  const itemsDetail = ref([]);

  const btns = [
    {
      text: t("datasource.dataMigration.exportMetadata"),
      type: "text",
      icon: "kui-icon-export",
      size: "small",
      click() {
        showExport.value = true;
      },
    },
  ];

  // 表格列控制
  const tableClums = ref([
    {
      type: "selection",
    },
    {
      type: "index",
      label: t("datasource.tag.serialNumber"),
      align: "center",
      minWidth: 100,
      index: (idx) => {
        return idx + 1;
      },
    },
    { prop: "name", label: t("datasource.dataSource.objectName"), minWidth: 100 },
    {
      prop: "type",
      label: t("datasource.dataSource.objectType"),
      minWidth: 100,
      dict: "DATASOURCE_STORAGE_TYPE",
      align: "center",
    },
    { prop: "database", label: t("datasource.dataSource.database"), minWidth: 150 },
    {
      prop: "schema",
      label: t("datasource.dataSource.username"),
      minWidth: 100,
    },
    {
      prop: "recordCount",
      label: t("datasource.dataSource.rowCount"),
      minWidth: 100,
      align: "center",
    },
    { prop: "describe", label: t("datasource.dataSource.description"), minWidth: 100 },
    {
      type: "action",
      width: 70,
      label: t("datasource.common.operation"),
      align: "center",
      btns: [
        {
          // key: "update",
          label: t("datasource.common.view"),
          onClick: (row) => {
            httpClient.post(api.dapMetaDataColumnQuery, { tableId: row.id }).then((res) => {
              tableDataDetail.value = res.data;
              formDetail.value = row;
              (itemsDetail.value[0] as any)["label"] =
                nowData.category === "18"
                  ? t("datasource.dataSource.topicName")
                  : t("datasource.dataSource.tableName");
              (itemsDetail.value[1] as any)["dict"] =
                nowData.category === "18" ? "58034" : "DATASOURCE_STORAGE_TYPE";
              (itemsDetail.value[1] as any)["dict"] = nowData.category !== "18";

              // if(this.nowData.category==="18"){
              // nextTick(() => {
              //   const arr =
              //     nowData.category === '18'
              //       ? ['name', 'type']
              //       : ['name', 'type', 'database', 'schema'];

              //   意味不明的ref，vue2代码中也未定义
              //   this.$refs.detailform.hideFields();
              //   this.$refs.detailform.showFields(arr);
              // });
              // }
              showdetail.value = true;
            });
          },
        },
      ],
    },
  ]);
  // 表格顶部按钮
  const tablebtns = ref([
    {
      label: t("datasource.dataSource.reCollect"),
      type: "primary",
      onClick: () => {
        const tableIds = tableSelectData.value.map((item) => item.id);
        if (tableIds.length === 0) {
          ElMessage({
            type: "info",
            message: t("datasource.common.pleaseSelectData"),
          });
          return;
        }
        ElMessageBox.confirm(
          t("datasource.common.confirmReCollect"),
          t("datasource.common.prompt"),
          {
            confirmButtonText: t("datasource.common.confirm"),
            cancelButtonText: t("datasource.common.cancel"),
            type: "warning",
          },
        )
          .then(() => {
            httpClient
              .post(api.metadataTableDetailAgainGet, { tableIds }, { timeout: 300000 })
              .then(() => {
                ElMessage({
                  message: t("datasource.common.collectSuccess"),
                  type: "success",
                });
                // this.queryCallback();
                // this.$refs.table.handleQuery();
              });
          })
          .catch(() => {
            ElMessage({
              type: "info",
              message: t("datasource.common.cancelDelete"),
            });
          });
      },
    },
  ]);
  const btnsRight = ref([
    {
      text: t("datasource.dataSource.testConnection"),
      type: null,
      // permissionId: permission.dataSourceMent.test,
      click: () => {
        mentFormRef.value.testConnect();
      },
    },
    {
      text: t("datasource.common.save"),
      // permissionId: permission.dataSourceMent.save,
      click: () => {
        mentFormRef.value.saveForm((param) => {
          queryList(true, param.id);
        });
      },
    },
  ]);

  const height = computed(() => {
    const pageContext = usePageContext();
    const contentHeight = pageContext?.contentHeight?.value;
    const framePadding = getContentMargin();
    if (!contentHeight) {
      // 使用响应式的windowHeight替代直接获取clientHeight
      const frameNavHeight = getFrameBarHeight();
      return windowHeight.value - framePadding * 2 - (isIE() ? 0 : frameNavHeight);
    } else {
      return contentHeight;
    }
  });


  const handleResize = () => {
    windowHeight.value = document.documentElement.clientHeight;
  };

  onMounted(() => {
    queryList();
    if (window.localStorage.getItem("dataSourceMent") === null) {
      window.localStorage.setItem("dataSourceMent", "1");
    }
    // 添加resize事件监听
    window.addEventListener("resize", handleResize);
    // openProcess();
  });

  onUnmounted(() => {
    window.removeEventListener("resize", handleResize);
  });

  // const openProcess = () => {
  //   if (window.localStorage.getItem('dataSourceMent') === '2') return;

  //   const notice = this.$kuiNotify({
  //     title: '开始界面引导',
  //     message: h(
  //       'div',
  //       {
  //         style: {
  //           display: 'flex',
  //         },
  //       },
  //       [
  //         h('kui-button', {
  //           props: {
  //             type: null,
  //             text: '不再提示',
  //           },
  //           on: {
  //             click: () => {
  //               notice.close();
  //               window.localStorage.setItem('dataSourceMent', '2');
  //             },
  //           },
  //         }),
  //         h('kui-button', {
  //           props: {
  //             text: '开始引导',
  //           },
  //           on: {
  //             click: () => {
  //               notice.close();
  //               showInstruction();
  //             },
  //           },
  //         }),
  //       ],
  //     ),
  //   });
  // };

  // const showInstruction = () => {
  //   setTimeout(() => {
  //     this.$driver.highlight({
  //       element: '#addBtn',
  //       popover: {
  //         title: '新增',
  //         description: '点击新增驱动信息',
  //         position: 'right',
  //       },
  //     });
  //   }, 300);
  // };

  const mouseHover = (data, node) => {
    if (data.dataSourceConnectionVos) {
      treeBtns.value = [];
    } else {
      treeBtns.value = nodeBtns.value.filter((el) => $permission.isAuth(el.permissionId || ""));
      // console.log(treeBtns.value);
    }
  };

  const handleNodeClick = (data) => {
    if (data?.dataSourceConnectionVos) return;
    updateProject(data);
  };

  const addhandle = () => {
    mentFormAddRef.value.changeShowStatus(true);
  };

  // const saveKafka = () => {
  //   if (tableDataDetail.value.filter((item) => item.name === '').length > 0) {
  //     ElMessage({
  //       type: 'info',
  //       message: '列名不能为空',
  //     });
  //     return;
  //   }
  //   const param = {
  //     dapMetaDataTable: {
  //       id: formDetail.value.id,
  //       type: formDetail.value.type,
  //     },
  //     dapMetaDataColumns: tableDataDetail.value,
  //   };
  //   httpClient.post(api.dapMetaDataColumnModify, param).then((res) => {
  //     ElMessage({
  //       type: 'success',
  //       message: '保存成功',
  //     });
  //     showdetail.value = false;
  //   });
  // };

  // const delKafka = () => {
  //   ElMessageBox.confirm('此操作将删除勾选数据, 是否继续?', '提示', {
  //     confirmButtonText: '确定',
  //     cancelButtonText: '取消',
  //     type: 'warning',
  //   })
  //     .then(() => {
  //       const selectData = this.$refs.detailtable.getSelected();
  //       const data = tableDataDetail.value.filter((item) => selectData.indexOf(item) < 0);
  //       tableDataDetail.value = data;
  //     })
  //     .catch(() => {
  //       ElMessage({
  //         type: 'info',
  //         message: '已取消删除操作',
  //       });
  //     });
  // };

  // const addKafka = () => {
  //   const data = tableDataDetail.value;
  //   data.push({
  //     name: '',
  //     type: '9',
  //     length: '0',
  //     precision: '0',
  //   });
  //   tableDataDetail.value = data;
  // };

  // const selectData = (data) => {
  //   kafkaData.value = data;
  // };

  // 查询驱动列表
  const queryList = (flag = false, id = "") => {
    treeLoading.value = true;
    httpClient
      .post(api.dataSourceConnectionQueryAll, { name: name.value })
      .then((res) => {
        // console.log(res);
        datalist.value = res.data;
        if (res.data.length === 0 || !res.data) {
          treeLoading.value = false;
          return;
        }
        nextTick(() => {
          treeLoading.value = false;

          if (flag && id) {
            // 当 flag = true 时，根据传入的 id 查找对应的项
            let targetItem = null;
            for (const group of res.data) {
              if (group.dataSourceConnectionVos) {
                targetItem = group.dataSourceConnectionVos.find((item) => item.id === id);
                if (targetItem) {
                  break;
                }
              }
            }

            if (targetItem) {
              treeRef.value.setCurrentKey(targetItem.id);
              updateProject(targetItem);
            } else {
              // 如果没找到对应的 id，则使用默认逻辑
              treeRef.value.setCurrentKey(res.data[0]?.dataSourceConnectionVos[0]?.id);
              updateProject(res.data[0]?.dataSourceConnectionVos[0]);
            }
          } else {
            // 默认逻辑：使用第一个
            treeRef.value.setCurrentKey(res.data[0]?.dataSourceConnectionVos[0]?.id);
            updateProject(res.data[0]?.dataSourceConnectionVos[0]);
          }
        });
      })
      .catch(() => {
        treeLoading.value = false;
      });
  };

  // const queryTable = () => {
  //   this.$refs.table.handleQuery();
  // };

  // 删除左侧驱动目录项
  const deleteProject = (obj) => {
    ElMessageBox.confirm(
      t("datasource.common.confirmDeleteDataSource"),
      t("datasource.common.prompt"),
      {
        confirmButtonText: t("datasource.common.confirm"),
        cancelButtonText: t("datasource.common.cancel"),
        type: "warning",
      },
    )
      .then(() => {
        httpClient.post(api.dipDataSourceConnectionRemove, obj).then(() => {
          ElMessage({
            message: t("datasource.common.deleteSuccess"),
            type: "success",
          });
          queryList();
        });
      })
      .catch(() => {
        ElMessage({
          type: "info",
          message: t("datasource.common.cancelDelete"),
        });
      });
  };

  // 点击列表获取数据
  // const changeSelsect = (obj, idx = 0) => {
  //   title.value = obj.name;
  //   driverName.value = obj.driverName;
  //   driverlogo.value = obj.logo;
  //   nowData = obj;
  //   queryform.value.connectionId = obj.id;
  //   queryTable();
  // };

  const updateProject = (row) => {
    mentFormRef.value.initForm(row);
    title.value = row.name;
    driverName.value = row.driverName;
    driverlogo.value = row.logo;
  };

  const renderNodeLabel = (h, node) => {
    // console.log("0-----node", node);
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
        "span",
        {
          class: "custom-tree-node",
        },
        h("span", { class: "custom-tree-node-name-label" }, [
          h(resolveComponent("kui-image"), {
            style: {
              width: "18px",
              height: "18px",
              "margin-right": "10px",
              "vertical-align": "middle",
            },
            src: dynamicSrc(node.data.logo),
          }),
          h(resolveComponent("ui-com-ellipsis"), {
            class: "name-label-span",
            content: node.data.name,
            tooltipWidth: "140px",
          }),
        ]),
        h(resolveComponent("kui-button"), {
          type: "text",
          icon: "kui-icon-delete",
          tip: t("datasource.common.delete"),
          color: "red",
          auth: permission.dataSourceMent.del,
          onClick: () => {
            deleteProject(node.data);
          },
        }),
      );
    }
  };

  const nodeBtns = ref([
    {
      type: SYS_PAGE_CONST.TABLE.DEL_TYPE,
      icon: SYS_PAGE_CONST.TABLE.DEL_ICON,
      color: "#ff0000",
      auth: permission.dataSourceMent.del,
      onClick: deleteProject,
    },
  ]);

  /**
   * 获取框架栏高度
   */
  function getFrameBarHeight(): number {
    const rootElement = document.documentElement;
    const headerHeight = getComputedStyle(rootElement)
      .getPropertyValue("--header-height")
      .replace("px", "");
    const multipleHeight = getComputedStyle(rootElement)
      .getPropertyValue("--multiple-height")
      .replace("px", "");

    const headerHeightNum = Number(headerHeight) || 0;
    const multipleHeightNum = Number(multipleHeight) || 0;

    return headerHeightNum + multipleHeightNum;
  }

  /**
   * 获取content-margin
   */
  function getContentMargin(): number {
    const rootElement = document.documentElement;
    const contentMargin = getComputedStyle(rootElement)
      .getPropertyValue("--content-margin")
      .replace("px", "");

    const contentMarginNum = Number(contentMargin) || 0;

    return contentMarginNum;
  }
</script>

<style lang="scss" scoped>
  .dataDriven {
    :deep(.kui-field.is-block > .field-header) {
      margin-left: 0px;
      padding-right: 0px;
      height: 44px;
      line-height: 44px;
    }

    :deep(.kui-field.is-block > .field-body) {
      padding: 3px 3px;
    }

    :deep(.kui-aside) {
      padding: 3px 6px;

      .field-title {
        font-weight: 400 !important;
        color: #0082cf !important;
      }
    }

    :deep(.kui-layout.is-block > .kui-main),
    .kui-layout.is-block > .kui-header,
    .kui-layout.is-block > .kui-aside,
    .kui-layout.is-block > .kui-footer {
      background-color: #fff;
      padding: 3px 6px;
    }

    :deep(.kui-list) {
      overflow-y: scroll;

      .list-node {
        height: 36px !important;
        line-height: 36px !important;
      }
    }

    :deep(.el-table .kui-header-row th) {
      background-color: #f7f7f7 !important;
      padding: 3px 0 !important;
      color: #8e9095;
      font-size: 12px;
      // justify-content: space-between;
    }
  }

  .formShow {
    display: flex;
    flex-direction: column;

    .right-content {
      flex: 1;
      padding: 20px 0px;
      box-sizing: border-box;
      overflow-y: scroll;
      box-sizing: border-box;
      display: flex;
      justify-content: space-around;
    }
  }

  .dataDriven :deep(.el-icon-circle-plus-outline) {
    font-size: 18px;
  }

  .dataDriven :deep(.el-icon-delete) {
    font-size: 14px;
  }

  .dataDriven :deep(.el-icon-edit-outline) {
    font-size: 14px;
  }

  .datasource:hover {
    cursor: pointer;
    background-color: rgba($--color-primary, 0.1);

    .kui-button {
      display: inline-block;
    }
  }

  .datasource {
    box-sizing: border-box;

    // icon-btns{
    //   display: flex;
    // }
    .kui-button {
      width: 15px;
      display: none;
    }
  }

  ul :deep(.sourceClick) {
    background-color: rgba($--color-primary, 0.1);
    color: $--color-primary;
  }

  // .tabsShow :deep(.el-tabs__nav){
  //   transform: translateX(150%) !important;
  // }
  .detailDialog :deep(.el-dialog__body) {
    padding: 0px 10px;
  }

  .networkName {
    // width: "70%" !important;
    // display: inline-block;
    overflow: hidden; //超出隐藏
    // line-height: 20px;
    // text-overflow: ellipsis; //显示省略号
    white-space: nowrap; //强制不换行
  }

  .title-hearder {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px;
    border-bottom: 0.8px solid #eceef4;
  }

  .search {
    display: flex;

    .searchinput {
      margin-right: 5px;
      flex: 1;
    }
  }

  :deep(.main-field-area .field-body) {
    padding: 0;
  }

  :deep(.split) {
    overflow-y: hidden !important;
  }

  .footerbtn {
    // position: absolute;
    // bottom: 0px;
    padding: 10px 20px 10px 20px;
    border-top: 1px solid var(--top-border-color);
  }

  :deep(.custom-tree-node) {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    // font-size: 14px;
    padding-right: 8px;

    .custom-tree-node-name-label {
      display: flex;
      align-items: center;
      flex: 1;

      .name-label-span {
        display: inline-block;
        width: 140px;
      }
    }
  }
</style>
