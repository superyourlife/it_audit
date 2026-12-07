<!--
 * @Description: 密码规则页面
 * @Author:
 * @Date: 2020-7-16
 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-field class="pwd-wrap" is-block>
      <div class="pwd-content">
        <kui-form
          ref="formRef"
          :model="form.data"
          :inline="false"
          :disabled="action === 'RV'"
          label-width="140px"
          item-width="auto"
        >
          <!-- 默认密码 -->
          <kui-form-item
            :label="t('setting.setting.moren_mima')"
            prop="DEFAULT_PASSWORD"
            :rules="rules"
          >
            <kui-input
              v-model="form.data.DEFAULT_PASSWORD"
              :maxlength="32"
              width="554px"
              :show-password="true"
              :placeholder="t('setting.setting.shuru_mima') + t('setting.setting.moren_mima')"
            />
          </kui-form-item>
          <!-- 密码长度 -->
          <kui-form-item :label="t('setting.setting.mima_changdu')">
            <div class="length-content">
              <number-wrap
                v-model="form.data['PASSWORD_MIN_LENGTH']"
                :left-text="t('setting.setting.zuixiao_mima')"
                :right-text="t('setting.setting.mima_wei')"
                width="218px"
                :min="1"
                :max="form.data['PASSWORD_MAX_LENGTH']"
              />
              <span>～</span>
              <number-wrap
                v-model="form.data['PASSWORD_MAX_LENGTH']"
                :left-text="t('setting.setting.zuida_mima')"
                :right-text="t('setting.setting.mima_wei')"
                width="218px"
                :min="checked.length > 0 ? checked.length : form.data['PASSWORD_MIN_LENGTH']"
                :max="32"
              />
            </div>
          </kui-form-item>
          <!-- 密码构成复选框 -->
          <kui-form-item :label="t('setting.setting.mima_guize')" class="password-checkbox">
            <el-checkbox-group v-model="checked" :min="0" :max="form.data['PASSWORD_MAX_LENGTH']">
              <div class="check-wrap">
                <el-checkbox
                  v-for="(item, index) in checkItems1"
                  :key="index"
                  v-model="form.data[item.name]"
                  :name="item.name"
                  :label="item.label"
                >
                  <span v-if="item.name == 'SPECIAL_CHARACTER_NECESSARY'" class="contain-tips">
                    <span style="padding-right: 5px">{{ containContent }}</span>
                    <kui-tooltip
                      :content="t('setting.setting.zifu_baokuo') + '~!@#$%^\*()_+|<>,.?/:;[]{}'"
                    >
                      <el-icon class="text-12px">
                        <Question />
                      </el-icon>
                    </kui-tooltip>
                  </span>
                  <span v-else>{{ item.label }}</span>
                </el-checkbox>
              </div>
            </el-checkbox-group>
            <div v-for="(item, index) in checkItems2" :key="index">
              <el-checkbox v-model="form.data[item.name]" :name="item.name" :label="item.label">
                <span v-if="item.name == 'SPECIAL_CHARACTER_NECESSARY'" class="contain-tips">
                  <span style="padding-right: 5px">{{ containContent }}</span>
                </span>
                <span v-else>{{ item.label }}</span>
              </el-checkbox>
            </div>
          </kui-form-item>
          <!-- 次数限制 -->
          <kui-form-item v-for="(item, index) in items" :key="index">
            <template #label>
              <div class="flex items-center">
                <span>{{ item.label }}</span>
                <kui-tooltip v-if="item.tips" :content="item.content">
                  <kui-icon class="text-12px ml-5px">
                    <Question />
                  </kui-icon>
                </kui-tooltip>
              </div>
            </template>
            <number-wrap
              v-model="form.data[item.prop]"
              :right-text="item.rightText"
              :width="item.width"
              :min="item.min"
              :max="item.max"
            />
          </kui-form-item>
        </kui-form>
      </div>
      <!-- 保存按钮 -->
      <div class="pwd-footer">
        <component :is="renderReviewBtn" v-if="isReviewMode" />
        <div v-else>
          <kui-button class="footer-cancel" type="default" @click="cancel">
            {{ t("setting.setting.quxiao") }}
          </kui-button>
          <kui-button @click="save">
            {{ t("setting.setting.baocun") }}
          </kui-button>
        </div>
      </div>
    </kui-field>
  </page-wrapper>
</template>
<script setup lang="ts" name="PasswordStrategy">
  import { Question } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useReview } from "@szkingdom.koca/ui";
  import { getCurrentInstance, nextTick, onMounted, reactive, ref } from "vue";
  import { useRouter } from "vue-router";

  import NumberWrap from "./components/number.vue";
  import getApiList from "./url.config";
  const { t } = useI18n();
  const router = useRouter();
  const formRef = ref();
  const containContent = t("setting.setting.baohan_zifu");
  const checked = ref<any[]>([]);
  const { proxy } = getCurrentInstance()!;
  const form = reactive({
    data: {
      DEFAULT_PASSWORD: "",
      PASSWORD_LOCK_COUNT: 0,
      PASSWORD_LOCK_TIME: 0,
      PASSWORD_MAX_LENGTH: 8,
      PASSWORD_MIN_LENGTH: 0,
      PASSWORD_HISTORY_COUNT: 0,
      NUMBER_NECESSARY: false,
      LOWER_CASE_NECESSARY: false,
      UPPER_CASE_NECESSARY: false,
      SPECIAL_CHARACTER_NECESSARY: false,
      CONTINUOUS_LETTER_FORBID: false,
      ADJACENT_LETTERS_SAME_FORBID: false,
      CONTAIN_SAME_LETTER_FORBID: false,
    },
  });
  const rules = [
    {
      required: true,
      message: t("setting.setting.moren_mima"),
      trigger: "blur",
    },
  ];
  const items = [
    {
      prop: "PASSWORD_LOCK_COUNT",
      width: "146px",
      min: 0,
      max: 1000,
      rightText: t("setting.setting.mima_ci"),
      tips: true,
      content: t("setting.setting.bu_suoding"),
      controlsPosition: "right",
      label: t("setting.setting.mima_suoding"),
    },
    {
      prop: "PASSWORD_LOCK_TIME",
      min: 0,
      max: 1000,
      rightText: t("setting.setting.mima_fenzhong"),
      width: "146px",
      tips: true,
      content: t("setting.setting.bu_yuesu"),
      controlsPosition: "right",
      label: t("setting.setting.suoding_shijian"),
    },
    {
      prop: "PASSWORD_HISTORY_COUNT",
      width: "146px",
      min: 0,
      max: 20,
      rightText: t("setting.setting.mima_ci"),
      tips: true,
      controlsPosition: "right",
      content: t("setting.setting.bu_xianzhi"),
      label: t("setting.setting.mima_congfu"),
    },
  ];
  const checkItems1 = [
    {
      name: "NUMBER_NECESSARY",
      label: t("setting.setting.baohan_shuzi"),
    },
    {
      name: "LOWER_CASE_NECESSARY",
      label: t("setting.setting.baohan_xiaoxie"),
    },
    {
      name: "UPPER_CASE_NECESSARY",
      label: t("setting.setting.baohan_daxie"),
    },
    {
      name: "SPECIAL_CHARACTER_NECESSARY",
      label: t("setting.setting.baohan_zifu"),
    },
  ];
  const checkItems2 = [
    {
      name: "CONTINUOUS_LETTER_FORBID",
      label: t("setting.setting.lianxu_zifu"),
    },
    {
      name: "ADJACENT_LETTERS_SAME_FORBID",
      label: t("setting.setting.xianglin_zifu"),
    },
    {
      name: "CONTAIN_SAME_LETTER_FORBID",
      label: t("setting.setting.xiangtong_zifu"),
    },
  ];
  onMounted(() => {
    getData();
  });
  async function getData() {
    const { data } = (await proxy?.$http.post(getApiList.getPwd, {})) as any;
    const formData = {};
    const check: any[] = [];
    console.log(data)
    // 组装form数据，复选框1为已勾选，0为取消勾选
    data.forEach((item) => {
      const find = [...checkItems1, ...checkItems2].find((items) => items.name === item.parCode);
      if (find) {
        formData[item.parCode] = Number(item.parVal) === 1;
      } else {
        formData[item.parCode] = item.parVal;
      }
    });
    // 设置复选框群组
    checkItems1.forEach((item) => {
      if (formData[item.name]) {
        check.push(item.label);
      }
    });
    checked.value = check;
    nextTick(() => {
      form.data = { ...form.data, ...formData };
    });
  }
  async function save() {
    try {
      const isValid = await formRef.value.validate();
      if (isValid) {
        const param: any[] = [];
        // 过滤复选框，已选为1，未选为0
        Object.keys(form.data).forEach((item) => {
          const find = checkItems2.find((items) => items.name === item);
          const find1 = checkItems1.find((items) => items.name === item);
          if (find && item === find.name) {
            param.push({
              parCode: item,
              parVal: form.data[item] ? 1 : 0,
            });
          } else if (find1 && item === find1.name) {
            param.push({
              parCode: item,
              parVal: checked.value.indexOf(find1.label) >= 0 ? 1 : 0,
            });
          } else {
            param.push({
              parCode: item,
              parVal: String(form.data[item]).replace(/\s/g, ""),
            });
          }
        });

        await proxy?.$http.post(
          getApiList.updatePwd,
          { passwordParameters: param, dataId: "10100303" },
          {
            waiting_tip: 1,
            successMsg: t("setting.setting.baocun_chenggong"),
            headers: {
              MenuId: router.currentRoute.value.meta.menuId,
              ActionId: "U",
            },
          },
        );
      }
    } catch (err) {
      console.error(err);
    }
  }
  function cancel() {
    getData();
    formRef.value.clearValidate();
  }

  // 处理个性化页面复核
  const { action, renderReviewBtn, isReviewMode } = useReview(formRef, {});
  /**
   * @description: reviewData
   * @param {*} action 复核操作类型：R-复核、RE-复核编辑、RV-复核查看
   * @param {*} title 复核标题
   * @param {*} reviewDetail 复核明细数据，用于给表单赋值
   * @param {*} submitAction 提交时操作类型：A-新增、U-修改、D-删除，用于区分当前表单为新增/修改表单
   * @param {*} checkSno 当前复核数据的流水号
   * @return {*}
   */
  function initReviewData(reviewData) {
    action.value = reviewData.action;
    Object.assign(form.data, reviewData);
  }
  function getSubmitData() {
    return {
      ...form.data,
    };
  }

  defineExpose({
    initReviewData,
    getSubmitData,
  });
</script>

<style lang="scss" scoped>
  .pwd-wrap {
    position: relative;
    min-height: 100%;
    .password-checkbox .el-form-item__content {
      & > div {
        width: 100%;
      }
    }
    .contain-tips {
      display: flex;
      align-items: center;
    }
    .check-wrap {
      width: 554px;
      display: flex;
      flex-wrap: wrap;
      justify-content: space-between;
    }
    :deep(.el-checkbox) {
      margin-right: 0;
      .el-checkbox__label {
        padding-left: 5px;
      }
      &.is-checked {
        .el-checkbox__label {
          color: #111111;
        }
      }
      &.is-disabled {
        .el-checkbox__label {
          color: #606266;
        }
      }
    }
    .length-content {
      display: flex;
      justify-content: space-between;
      width: 554px;
    }
    .kui-icon-question {
      cursor: pointer;
      color: #8e9095;
      font-size: 14px;
    }
    .pwd-content {
      padding: 20px 24px;
      padding-bottom: 0;
      overflow: auto;
      margin-bottom: 82px;
    }
    .pwd-footer {
      position: absolute;
      left: 0;
      bottom: 0;
      height: 48px;
      padding: 8px 30px 8px 8px;
      width: 100%;
      text-align: right;
      box-shadow: 0px -4px 4px -1px rgba(0, 0, 0, 0.09);
      .kui-button.kui-button--easy {
        padding: 8px 15px;
        width: 64px;
      }
    }
  }
</style>
