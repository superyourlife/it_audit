<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="date-manage-field">
      <kui-field is-block>
        <kui-loading :visible="loading" style="top: 70px" />
        <template #title>
          <div class="field-title">{{ t("setting.datemanage.jiejiari_guanli") }} </div>
          <div class="title-tips">{{ t("setting.datemanage.title_tips") }}</div>
        </template>
        <template #title-right>
          <div class="title-right" style="min-width: 300px">
            <span>{{ t("setting.datemanage.xuanze_nianfen") }}</span>
            <kui-date
              v-model="year"
              popper-class="date-right"
              format="YYYY"
              value-format="YYYY"
              type="year"
              style="width: 100px; margin-left: 8px"
            />
            <kui-button size="mini" plain style="margin-left: 8px" @click="initDays"
              >{{ t("setting.datemanage.chushihua_jiejiari") }}
            </kui-button>
          </div>
        </template>
        <div>
          <div class="calendar-top">
            <div class="label">图例</div>
            <div class="color-square-wrapper">
              <div class="color-square"></div>
            </div>
            <div class="label">{{ t("setting.datemanage.gongzuori") }}</div>
            <div class="color-square-wrapper" style="margin-left: 50px">
              <div class="color-square" style="background: #f98d89"></div>
            </div>
            <div class="label">{{ t("setting.datemanage.feigongzuori") }}</div>
            <div class="color-square-wrapper" style="margin-left: 50px">
              <div class="color-square" style="background: #f4f4f4"></div>
            </div>
            <div class="label">{{ t("setting.datemanage.daishezhi") }}</div>
          </div>
          <kui-scrollbar :height="getContentHeight - 148">
            <div class="calendar-content">
              <div v-for="item in 12" :key="'calendar-' + item" class="calendar-wrapper">
                <kui-calendar class="date-manage-calendar" :model-value="year + '-' + item">
                  <template #date-cell="{ data }">
                    <kui-popover
                      placement="top"
                      trigger="hover"
                      :persistent="false"
                      :offset="-1"
                      :disabled="isPreviousDay(data.day)"
                      popper-class="calendar-popover"
                    >
                      <ul class="opts">
                        <li
                          v-if="
                            weekends.includes(data.day.split('-').join('')) ||
                            ![...weekends, ...weekdays].includes(data.day.split('-').join(''))
                          "
                          @click="sysCalendar(data.day.split('-').join(''), daySign.weekday)"
                          >{{ t("setting.datemanage.shewei_gongzuori") }}</li
                        >
                        <li
                          v-if="
                            weekdays.includes(data.day.split('-').join('')) ||
                            ![...weekends, ...weekdays].includes(data.day.split('-').join(''))
                          "
                          @click="sysCalendar(data.day.split('-').join(''), daySign.weekend)"
                          >{{ t("setting.datemanage.shewei_feigongzuori") }}</li
                        >
                        <li
                          v-if="[...weekends, ...weekdays].includes(data.day.split('-').join(''))"
                          @click="sysCalendar(data.day.split('-').join(''), '')"
                          >{{ t("setting.datemanage.chongzhi") }}</li
                        >
                      </ul>
                      <template #reference>
                        <span
                          :class="[
                            'day',
                            weekdays.includes(data.day.split('-').join('')) ? 'weekday' : '',
                            weekends.includes(data.day.split('-').join('')) ? 'weekend' : '',
                            isPreviousDay(data.day) ? 'previous-day' : '',
                          ]"
                          >{{ data.day.split("-")[2] }}</span
                        >
                      </template>
                    </kui-popover>
                  </template>
                </kui-calendar>
              </div>
            </div>
          </kui-scrollbar>
        </div>
      </kui-field>
    </div>
  </page-wrapper>
</template>
<script lang="ts" setup name="DateManage">
  import { useGlobal, useI18n, usePageContext } from "@szkingdom.koca/template/hooks";
  import { computed, onMounted, ref, watch } from "vue";

  import apiList from "./url.config";

  enum daySign {
    weekday = "0",
    weekend = "1",
  }

  const { t } = useI18n();

  const getContentHeight = computed(() => usePageContext().contentHeight.value);

  const { $http } = useGlobal();

  // PERMISSIONS = Object.freeze(PERMISSIONS);
  const year = ref(new Date().getFullYear() + "");
  const loading = ref(false);
  const weekdays = ref<any[]>([]);
  const weekends = ref<any[]>([]);
  const getApiList = computed(() => apiList);

  watch(year, () => {
    calendarQuery();
  });

  async function initDays() {
    const params = {
      beginDate: year.value + "0101",
      calendarType: "market",
      endDate: year.value + "1231",
      otherDaySet: {},
      weekdaySign: daySign.weekday,
      weekendSign: daySign.weekend,
    };
    loading.value = true;
    await $http.post(getApiList.value.calendarInitializeVo, params);
    calendarQuery();
    loading.value = false;
  }

  async function calendarQuery() {
    const params = {
      beginDate: year.value + "0101",
      calendarSign: "",
      calendarType: "market",
      endDate: year.value + "1231",
    };
    const { data } = await $http.post(getApiList.value.calendarQuery, params);
    weekdays.value = data.calendarData
      .filter((m) => m.calendarSign === daySign.weekday)
      .map((m) => m.calendarDate);
    weekends.value = data.calendarData
      .filter((m) => m.calendarSign === daySign.weekend)
      .map((m) => m.calendarDate);
  }

  async function sysCalendar(calendarDate, calendarSign) {
    const params = [
      {
        calendarDate: calendarDate,
        calendarSign: calendarSign,
        calendarType: "market",
        remark: "",
      },
    ];
    await $http.post(getApiList.value.sysCalendar, params, {
      successMsg: t("setting.datemanage.xiugai_chenggong"),
    });
    calendarQuery();
  }

  const isPreviousDay = (day: string) => {
    return new Date(`${day} 23:59:59`) < new Date();
  }

  onMounted(() => {
    loading.value = true;
    calendarQuery();
    loading.value = false;
  });
</script>
<style lang="scss">
  .date-right {
    .el-year-table td {
      // &.current .el-calendar-day:hover {
      //   transform: scale(1.2);
      //   display: inline-block;
      // }
      &.current:not(.disabled) {
        .cell {
          color: #fff !important;
          font-weight: 500;
          background: #3261ff;
        }
      }
      .cell {
        width: 54px;
        height: 22px;
        line-height: 22px;
        border-radius: 11px;
        &:hover {
          background: #3261ff17;
          color: #111111ff;
        }
      }
    }
  }
  .calendar-popover {
    padding: 5px 0px !important;
    .opts {
      line-height: 30px;
      list-style: none;
      padding: 0;
      > li {
        cursor: pointer;
        padding: 0 30px 0 16px;
        height: 36px;
        line-height: 36px;
        &:hover {
          background: #f5f7fa;
        }
      }
    }
  }
</style>
<style lang="scss" scoped>
  .date-manage-field {
    height: 100%;
    .el-input--mini .el-input__inner {
      height: 28px;
      line-height: 28px;
    }
    :deep(.field-header) {
      height: auto !important;
      align-items: center;
      .field-title-wrap {
        margin: 16px 0;
        .title-tips {
          font-size: 10px;
          color: #c3c2cf;
          line-height: 10px;
        }
      }
      .field-title-right {
        .header-btns {
          display: flex;
          align-items: center;
        }
      }
    }
  }
  .calendar-wrapper {
    width: 15%;
    // min-width: 200px;
    box-shadow: 0px 1px 4px 0px rgba(0, 0, 0, 0.06);
    display: inline-block;
    margin-bottom: 20px;
    margin-right: 20px;
  }
  @media screen and (max-width: 1920px) {
    .calendar-wrapper {
      width: calc(16.66667% - 17.5px);
      &:nth-child(6) {
        margin-right: 0;
      }
      &:nth-child(12) {
        margin-right: 0;
      }
    }
  }

  @media screen and (max-width: 1366px) {
    .calendar-wrapper {
      width: calc(25% - 9.75px);
      margin-right: 12px;
      &:nth-child(4),
      &:nth-child(8),
      &:nth-child(12) {
        margin-right: 0;
      }
      &:nth-child(6) {
        margin-right: 12px;
      }
    }
  }
  :deep(.date-manage-calendar) {
    .el-calendar__button-group {
      display: none;
    }
    .el-calendar-table td {
      border: none;
      &.is-selected {
        background-color: transparent !important;
      }
      &.is-today {
        span {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          color: #fff;
          background: var(--kui-color-primary) !important;
        }
      }
    }
    .el-calendar-table .el-calendar-day {
      height: 24px;
      width: 24px;
      padding: 0;
      text-align: center;
      line-height: 24px;
      border-radius: 50%;
      &:hover {
        background-color: #3261ff17;
        transform: scale(1.3);
      }
    }
    .el-calendar-table:not(.is-range) td.prev,
    .el-calendar-table:not(.is-range) td.next {
      visibility: hidden;
    }
    .el-calendar__header {
      background: #8e9ab1;
      border-radius: 5px 5px 0px 0px;
    }
    .el-calendar-table th {
      color: var(--kui-color-primary) !important;
    }
    .el-calendar__title {
      color: #fff;
    }
    .el-calendar__body {
      padding: 8px;
      color: #333;
      font-weight: 400;
      border: none;
      border-top: none;
      border-radius: 0px 0px 5px 5px;
    }
  }
  .calendar-top {
    height: 32px;
    display: flex;
    text-align: center;
    justify-content: center;
    .label {
      color: #66686c;
      height: 20px;
      line-height: 20px;
    }
  }
  .calendar-content {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-start;
  }
  .color-square-wrapper {
    width: 20px;
    height: 20px;
    margin-right: 2px;
    padding: 5px;
    border-radius: 4px;

    .color-square {
      width: 100%;
      height: 100%;
      background: #bacdfb;
      line-height: 14px;
    }
  }
  .title-right {
    display: flex;
    align-items: center;
    min-width: 300px;
  }
  .el-tooltip__trigger {
    &.weekend {
      background-color: #f98d89;
    }
    &.weekday {
      background-color: #bacdfb;
    }
    &.previous-day {
      opacity: 0.6;
      cursor: no-drop;
    }
    padding: 2px;
  }
  .date-manage-field .kui-field > .field-header > .field-title-wrap {
    > .field-title {
      white-space: nowrap;
    }
    > .title-tips {
      line-height: 1rem;
    }
  }
</style>
