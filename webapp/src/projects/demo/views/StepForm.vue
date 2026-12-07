<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block>
      <template #header>
        <div class="step-wrap">
          <div v-for="(item, index) in stepData" :key="item.key" :class="getActiveStepBg(index)">
            <kui-icon>
              <Edit v-if="item.key === 'base'" />
              <Warning v-if="item.key === 'valid'" />
              <Star v-if="item.key === 'connect'" />
              <Setting v-if="item.key === 'other'" />
            </kui-icon>
            {{ item.stepName }}
          </div>
        </div>
      </template>
      <kui-layout-field content-direction="column" class="content-warp">
        <kui-layout-field height="100%">
          <kui-scrollbar
            ref="scrollbarRef"
            style="width: 100%"
            :height="formHeight"
            @scroll="scroll"
          >
            <kui-form
              ref="formRef"
              class="form-wrap"
              :height="formHeight"
              :items="activeObj.formItems"
              :btns="formBtns"
              btns-align="left"
              :model="activeObj.formModel"
              :field-arr="activeObj.formFieldArr"
              :label-width="120"
              :col-num="2"
            />
          </kui-scrollbar>
        </kui-layout-field>
        <kui-layout-field width="232px">
          <kui-timeline class="timeline-wrap">
            <kui-timeline-item
              v-for="(item, index) in activeObj.formFieldArr"
              :key="index"
              hollow
              hide-timestamp
              :class="timeLineActiveIndex === index ? 'active-item' : ''"
              :type="timeLineActiveIndex === index ? 'primary' : 'default'"
            >
              {{ item.title }}
            </kui-timeline-item>
          </kui-timeline>
        </kui-layout-field>
      </kui-layout-field>
      <!-- <template #footer><kui-button>提交</kui-button></template> -->
    </kui-layout>
  </page-wrapper>
</template>
<script>
  import { Edit, Setting, Star, Warning } from "@szkingdom.koca/icons-vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  // import getApiList from '../utils/url.config';

  const { t } = useI18n();

  export default {
    name: "StepForm",
    data() {
      return {
        // PERMISSIONS: Object.freeze(PERMISSIONS),
        Edit,
        Warning,
        Star,
        Setting,
        t,
        // getApiList,
        // 右侧时间轴激活项
        timeLineActiveIndex: 0,
        //stepData中的激活项key值
        activeStepKey: "base",
        // 每一步表单数据model、配置items和分组信息formFieldArr
        stepData: [
          {
            key: "base",
            stepName: "基本信息",
            formModel: {},
            formItems: [
              {
                prop: "userIcon",
                label: t("user.ownInfo.tou_xiang"),
              },
              {
                prop: "userNo",
                label: t("user.user.renyuan_bianhao"),
                required: true,
              },
              {
                prop: "userName",
                label: t("user.user.xing_ming"),
                required: true,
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
                required: true,
                dict: "ID_TYPE",
              },
              {
                prop: "idCode",
                label: t("user.user.zhengjian_haoma"),
              },
              {
                prop: "idBeginDate",
                label: t("user.user.zhengjian_kaishi_riqi"),
                // formatter: this.formatter,
                required: true,
              },
              {
                prop: "idExpDate",
                label: t("user.user.zhengjian_jieshu_riqi"),
                // formatter: this.formatter,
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
                // formatter: this.formatter,
              },
              {
                prop: "cancelDate",
                label: t("user.user.zhuxiao_riqi"),
                // formatter: this.formatter,
              },
              {
                prop: "birthday",
                label: t("user.user.chusheng_riqi"),
                // formatter: this.formatter,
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
            formFieldArr: [
              {
                title: "基本信息",
                propArr: ["userIcon", "userNo", "userName", "userStatus"],
                color: "#fff000",
              },
              {
                title: "联系方式",
                propArr: ["mobileTel", "email", "idType", "idCode"],
              },
              {
                title: "证件信息",
                propArr: [
                  "idBeginDate",
                  "idExpDate",
                  "idAddress",
                  "idIssAgcy",
                  "address",
                  "userCode",
                  "userType",
                  "createDate",
                ],
              },
              {
                title: "其他信息",
                propArr: ["cancelDate", "birthday", "sex", "nationality"],
              },
              {
                title: "身份信息",
                propArr: ["citizenship", "education", "nativePlace", "zipCode"],
              },
              {
                title: "其他联系信息",
                propArr: ["remark", "jobNo", "officeTel", "QQ", "fax"],
              },
            ],
          },
          {
            key: "valid",
            stepName: "合规信息",
            formModel: {},
            formItems: [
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
            ],
            formFieldArr: [
              {
                title: "机构信息",
                propArr: ["orgCode", "orgStatus", "orgType"],
              },
              {
                title: "机构其他信息",
                propArr: ["parentOrg", "orgName", "orgFullName", "address"],
              },
            ],
          },
          {
            key: "connect",
            stepName: "干系人信息",
            formModel: {},
            formItems: [
              {
                prop: "userNo1",
                label: t("user.user.renyuan_bianhao"),
                required: true,
              },
              {
                prop: "userName1",
                label: t("user.user.xing_ming"),
                required: true,
              },
              {
                prop: "userStatus1",
                label: t("user.user.zhuang_tai"),
                dict: "USER_STATUS",
              },
              {
                prop: "mobileTel1",
                label: t("user.user.shouji_haoma"),
              },
              {
                prop: "email1",
                label: t("user.user.you_xiang"),
              },
            ],
            formFieldArr: [
              {
                title: "机构信息",
                propArr: ["userNo1", "userName1", "userStatus1", "mobileTel1", "email1"],
              },
            ],
          },
          {
            key: "other",
            stepName: "附件信息",
            formModel: {},
            formItems: [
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
            formFieldArr: [
              {
                title: "附加信息",
                propArr: ["zipCode", "tel", "textarea"],
              },
            ],
          },
        ],
        // 自定义表单按钮
        formBtns: [
          {
            text: "上一步",
            type: "default",
            disabled: true,
            click: this.handlePre,
          },
          {
            text: "下一步",
            type: "default",
            disabled: false,
            click: this.handleNext,
          },
          {
            text: "保存",
            type: "default",
            click: this.handleSave,
          },
          {
            text: "提交",
            click: this.handleSubmit,
          },
        ],
      };
    },
    computed: {
      // 表单滚动高度
      formHeight() {
        const { contentHeight } = usePageContext();
        return contentHeight.value - 163;
      },
      // 激活步骤的obj
      activeObj() {
        const [activeItem] = this.stepData.filter((item) => item.key === this.activeStepKey);
        return activeItem;
      },
    },
    watch: {
      activeStepKey(val) {
        // 处理上一步下一步按钮是否可点击
        // this.formBtns[0]和this.formBtns[1]为上一步和下一步按钮在formBtns中的index
        this.formBtns[0].disabled = val === this.stepData[0].key;
        this.formBtns[1].disabled = val === this.stepData[this.stepData.length - 1].key;
        // 切换步骤，都重置到顶部// ..todo..
        console.log(this.$refs.scrollbarRef);
        this.$refs.scrollbarRef.setScrollTop(0);
      },
    },
    mounted() {
      this.$nextTick(() => {});
    },
    methods: {
      // 上一步
      handlePre() {
        const stepKeyList = this.stepData.map((item) => item.key);
        const index = stepKeyList.indexOf(this.activeStepKey);
        this.activeStepKey = stepKeyList[index - 1];
      },
      // 下一步
      handleNext() {
        const stepKeyList = this.stepData.map((item) => item.key);
        const index = stepKeyList.indexOf(this.activeStepKey);
        this.$refs.formRef.validate((valid) => {
          // 表单校验通过才能下一步，可以根据需求修改逻辑
          if (valid) {
            this.activeStepKey = stepKeyList[index + 1];
          }
        });
      },
      // 保存
      handleSave() {
        console.log("save--", this.stepData);
        // todo: 暂存逻辑等等
      },
      // 提交
      handleSubmit() {
        console.log("sumit--", this.stepData);
        this.$refs.formRef.validate((valid) => {
          if (valid) {
            // 表单数据在this.stepData每一项的formModel中
            // todo：submit接口，submit成功或失败逻辑
          }
        });
      },
      // 获取步骤激活样式
      getActiveStepBg(index) {
        const stepKeyList = this.stepData.map((item) => item.key);
        const activeIndex = stepKeyList.indexOf(this.activeStepKey);
        return activeIndex >= index ? "step-item active" : "step-item";
      },
      scroll({ scrollTop }) {
        if (scrollTop === 0) {
          this.timeLineActiveIndex = 0;
        } else {
          let tempHeight = 0;
          for (let i = 0; i < document.querySelectorAll(".kui-field").length; i++) {
            tempHeight += document.querySelectorAll(".kui-field")[i].offsetHeight;
            if (tempHeight > scrollTop) {
              this.timeLineActiveIndex = i + 1;
              break;
            }
          }
        }
      },
    },
  };
</script>
<style lang="scss" scoped>
  .step-wrap {
    display: flex;
    .step-item {
      flex: 1;
      text-align: center;
      height: 36px;
      line-height: 36px;
      background-image: url("./images/step_bg.png");
      background-size: 100% 100%;
      &.active {
        color: #ffffff;
        background-image: url("./images/step_bg_blue.png");
      }
      .el-icon {
        vertical-align: middle;
      }
    }
  }
  .content-warp {
    position: relative;
    .form-wrap {
      width: 100%;
      // margin-right: 16px;
      // padding-bottom: 50px;
      :deep(.kui-field) {
        .field-header {
          background-color: var(--el-fill-color-light);
          .field-title {
            margin-left: 8px;
            padding-left: 8px;
            border-left: 3px solid var(--el-color-primary);
            border-radius: 2px;
          }
        }
        .field-body {
          padding: 16px 40px;
        }
      }
      :deep(.form-btns) {
        position: absolute;
        bottom: 8px;
        width: 100%;
      }
    }
    .timeline-wrap {
      margin-left: 12px;
      .active-item {
        :deep(.el-timeline-item__content) {
          color: var(--el-color-primary);
        }
      }
    }
  }
</style>
