<template>
  <div class="message-record">
    <kui-page
      ref="pageRef"
      :title="t('message.record.xiaoxi_jilu')"
      remote-pagi
      :op-type="false"
      :auto-query="false"
      :query-url="queryMessageRecord"
      :del-url="deleteMessageRecord"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
    >
      <template #messageBody="{ row }">
        <kui-button 
          :key="row.sNo"
          type="text"
          :data="row"
          @click="showMessageBody"
        >
          {{ t('message.record.chakan') }}
        </kui-button>
      </template>
    </kui-page>
    <kui-dialog 
      ref="kDialog" 
      :title="t('message.record.xiaoxi_baowen')" 
      v-model="dialogVisible"
      :show-cancel-btn="false"
    >
      <kui-json-editor
        ref="editor"
        v-model="editorData"
        height="200"
        mode="read"
      ></kui-json-editor>
    </kui-dialog>
  </div>
</template>
<script lang="ts" setup name="MessageRecordManage">
  import { onMounted, ref } from "vue";
  import { ElMessage, ElMessageBox } from 'element-plus';
  import getApiList from "./url.config";
  import { useI18n, useGlobal } from "@szkingdom.koca/template/hooks";
  const { $http } = useGlobal();
  const { t } = useI18n();
  const pageRef = ref();
  const editorData = ref("");
  const dialogVisible = ref(false);

  const deleteMessageRecord = getApiList.deleteMessageRecord;
  const updateMessageRecord = getApiList.updateMessageRecord;
  const queryMessageRecord = getApiList.queryMessageRecord;
  const resendMessageRecord = getApiList.resendMessageRecord;

  const getMessageRecord = (pageNum: number = 1, pageSize: number = 10) => {
    const { tableProp, formProp } = pageRef.value;
    const { 
      messageId,
      messageErrorType,
      messageStatus,
      timeRange
    } = formProp.model;
    const params = {
      messageId,
      messageErrorType,
      messageStatus,
      startTime: timeRange ? timeRange[0] : '',
      endTime: timeRange ? timeRange[1] : '',
      pageSize,
      pageNum
    }
    tableProp.loading = true;
    $http["post"](queryMessageRecord, params).then((res) => {
      const { tablePage, tableProp } = pageRef.value;
      if (res.response.status === 200) {
        tablePage.loadData(res.data, res.total, pageNum, pageSize);
        tableProp.loading = false;
      }
    });
  };

  const showEditMessageDialog = (row) => {
    const { dialogPage } = pageRef.value;
    dialogPage.showUpdateDialog();
    setTimeout(() => {
      dialogPage.showUpdateDialog(row, () => {
        const params = dialogPage.form.model;
        $http["post"](updateMessageRecord, params).then((res) => {
          if (res.response.status === 200) {
            ElMessage.success(t('message.record.xiugai_chenggong'));
            dialogPage.hideDialog();
            getMessageRecord();
          } else {
            ElMessage.error(t('message.record.xiugai_shibai'));
          }
        });
      }, () => {
        dialogPage.hideDialog();
      })
    }, 300)
  }

  const resend = (data) => {
    ElMessageBox.confirm(
      t('message.record.queren_chongfa'),
      t('message.record.xiaoxi_chongfa'),
      {
        confirmButtonText: t('message.record.queren'),
        cancelButtonText: t('message.record.quxiao'),
        type: "warning"
      }
    )
      .then(() => {
        const { sNo } = data;
        $http["post"](resendMessageRecord, { sNo }).then((res) => {
          if (res.response.status === 200) {
            ElMessage.success(t('message.record.chongfa_chenggong'));
            getMessageRecord();
          } else {
            ElMessage.error(t('message.record.chongfa_shibai'));
          }
        });
      })
      .catch(() => {
      })
  };

  const btnFilter = (row, btn) => {
    if (btn.key === "resend" || btn.key === "update") {
      return row.status === "0";
    }
    return true;
  };

  const showMessageBody = (row) => {
    dialogVisible.value = true;
    editorData.value = row.messageBody;
  };

  const formProp = {
    labelWidth: 75,
    items: [
      {
        mold: "date",
        type: "daterange",
        align: "left",
        "value-format": "YYYY-MM-DD",
        prop: "timeRange",
        width: 350,
        clearable: true,
        label: t("message.record.qizhi_shijian"),
        "range-separator": "~",
      },
      {
        mold: "input",
        prop: "messageId",
        label: t("message.record.xiaoxi_id"),
      },
      {
        mold: "select",
        prop: "messageErrorType",
        label: t("message.record.cuowu_leixing"),
        options: [
          { value: "p", label: "生产端" },
          { value: "c", label: "消费端" },
        ],
      },
      {
        mold: "select",
        prop: "messageStatus",
        label: t("message.record.xiaoxi_zhuangtai"),
        options: [
          { value: "0", label: "未处理" },
          { value: "1", label: "已处理" },
        ],
      },
    ],
    btns: [
      {
        key: "query",
        text: t('message.record.chaxun'),
        click: () => getMessageRecord(),
      },
    ],
  };
  const tableProp = {
    showHeader: true,
    items: [
      {
        prop: "sNo",
        label: t("message.record.liushuihao"),
      },
      {
        prop: "messageId",
        label: t("message.record.xiaoxi_id"),
        "min-width": 180
      },
      {
        prop: "messageChannel",
        label: t("message.record.xiaoxi_xindao"),
        "min-width": 150
      },
      {
        prop: "messageBody",
        label: t("message.record.xiaoxi_baowen"),
        "min-width": 90
      },
      {
        prop: "producerName",
        label: t("message.record.shengchanzhe_fuwuming"),
        "min-width": 110
      },
      {
        prop: "consumerName",
        label: t("message.record.xiaofeizhe_fuwuming"),
        "min-width": 110
      },
      {
        prop: "status",
        label: t("message.record.xiaoxi_zhuangtai"),
        options: [
          { value: "0", label: "未处理" },
          { value: "1", label: "已处理" },
        ],
        "min-width": 90
      },
      {
        prop: "errorType",
        label: t("message.record.cuowu_leixing"),
        options: [
          { value: "p", label: "生产端" },
          { value: "c", label: "消费端" },
        ],
        "min-width": 90
      },
      {
        prop: "errorDetail",
        label: t("message.record.cuowu_xiangqing"),
        "min-width": 150
      },
      {
        prop: "updateTime",
        label: t("message.record.gengxin_shijian"),
        "min-width": 160
      },
      {
        prop: "createTime",
        label: t("message.record.chuangjian_shijian"),
        "min-width": 160
      },
      {
        prop: "remark",
        label: t("message.record.beizhu"),
        "min-width": 120
      },
      {
        type: "button",
        width: "180px",
        fixed: "right",
        btns: [
          {
            key: "resend",
            text: t("message.record.chongfa"),
            click: resend,
          },
          {
            key: "update",
            text: t("message.record.xiugai"),
            click: showEditMessageDialog,
          },
          {
            key: "delete",
            text: t("message.record.shanchu")
          }
        ],
        btnFilter,
      },
    ],
    onCurrentPageChange: (pageNum: number, pageSize: number) => {
      getMessageRecord(pageNum, pageSize);
    },
    onSizeChange: (pageNum: number, pageSize: number) => {
      getMessageRecord(pageNum, pageSize);
    }
  };
  const dialogProp = {
    items: [
      {
        mold: "input",
        prop: "sNo",
        label: t("message.record.liushuihao"),
        editFlag: "3",
        required: true,
        labelWidth: 100,
        itemWidth: 360,
      },
      {
        mold: "json-editor",
        prop: "messageBody",
        label: t("message.record.xiaoxi_baowen"),
        required: true,
        moldProps: {
          copyBtnVisible: false,
          type: "json",
          width: "400px",
        },
        itemVisible: true,
        labelWidth: 100,
        itemWidth: 480,
      },
      {
        mold: "input",
        prop: "messageChannel",
        label: t("message.record.xiaoxi_xindao"),
        required: true,
        labelWidth: 100,
        itemWidth: 360,
      },
      {
        mold: "input",
        type: "textarea",
        prop: "remark",
        label: t("message.record.beizhu"),
        labelWidth: 100,
        itemWidth: 360,
      },
    ],
  };
  onMounted(() => {
    getMessageRecord();
  });
</script>
<style lang="scss" scoped>
  .message-record {
    padding: 10px;
    background-color: #f1f5f8;
    width: 100%;
    height: 600px;
  }
</style>
