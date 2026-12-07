package com.szkingdom.audit.util;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import static java.lang.Integer.parseInt;

public class MyDateUtils {
    // 获取当天的0点到23点59分59秒，最后时间格式是Timestamp
    public static Timestamp getStartTime(LocalDateTime now) {
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        return Timestamp.valueOf(startOfDay);
    }

    public static Timestamp getEndTime(LocalDateTime now) {
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59, 0);
        return Timestamp.valueOf(endOfDay);
    }

    public static Timestamp getNowTime() {
        return Timestamp.valueOf(LocalDateTime.now());
    }

    public static Timestamp getTodayStartTime() {
        return getStartTime(LocalDateTime.now());
    }

    public static Timestamp getTodayEndTime() {
        return getEndTime(LocalDateTime.now());
    }

    // 获取当年的0点到23点59分59秒，最后时间格式是Timestamp
    public static Timestamp getYearStartTime(LocalDateTime now) {
        LocalDateTime startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        return Timestamp.valueOf(startOfYear);
    }

    public static Timestamp getYearEndTime(LocalDateTime now) {
        LocalDateTime endOfYear = now.withDayOfYear(now.toLocalDate().lengthOfYear()).withHour(23).withMinute(59).withSecond(59).withNano(0);
        return Timestamp.valueOf(endOfYear);
    }

    public static Timestamp getYearStartTime() {
        return getYearStartTime(LocalDateTime.now());
    }

    public static Timestamp getYearEndTime() {
        return getYearEndTime(LocalDateTime.now());
    }

    // 获取一年以前的那天的的0点，最后时间格式是Timestamp
    public static Timestamp getOneYearAgoStartTime(LocalDateTime now) {

        return getNYearAgoStartTime(now, 1);
    }

    public static Timestamp getOneYearAgoStartTime() {
        return getNYearAgoStartTime(LocalDateTime.now(), 1);
    }

    public static Timestamp getNYearAgoStartTime(LocalDateTime now, Integer n) {
        LocalDateTime startOfYear = now.minusYears(n).withHour(0).withMinute(0).withSecond(0).withNano(0);
        return Timestamp.valueOf(startOfYear);
    }

    public static Timestamp getNYearAgoStartTime(Timestamp now, Integer n) {
        LocalDateTime endLocalDateTime = now.toLocalDateTime();
        return getNYearAgoStartTime(endLocalDateTime, n);
    }


    public static Timestamp getNMonthAgoStartTime(LocalDateTime now, Integer n) {
        LocalDateTime startOfYear = now.minusMonths(n).withHour(0).withMinute(0).withSecond(0).withNano(0);
        return Timestamp.valueOf(startOfYear);
    }

    public static Timestamp getNMonthAgoStartTime(Timestamp now, Integer n) {
        LocalDateTime endLocalDateTime = now.toLocalDateTime();
        return getNMonthAgoStartTime(endLocalDateTime, n);
    }

    public static Timestamp getNYearAgoStartTime(Integer n) {
        return getNYearAgoStartTime(LocalDateTime.now(), n);
    }
//    public static void main(String[] args) {
//        System.out.println(getNYearEndTime(LocalDateTime.now(),-1));
//
//
//    }


    public static Timestamp getNYearEndTime(LocalDateTime now, Integer n) {
        // 取明年的最后一天的23时59分59秒 0毫秒
        LocalDateTime endOfYear = now.minusYears(n).withDayOfYear(now.minusYears(n).toLocalDate().lengthOfYear()).withHour(23).withMinute(59).withSecond(59).withNano(0);

        return Timestamp.valueOf(endOfYear);
    }


    /**
     * 根据基线时间和频次计算下一次运行时间
     */
    public static Timestamp calculateNextProcessTime(Timestamp basicTime, String frequencyNum, String frequencyUnit, String frequencyCycle) {
        Timestamp startTime = basicTime;
        if (startTime == null) {
            startTime = new Timestamp(System.currentTimeMillis());
        }
        Timestamp endTime = new Timestamp(System.currentTimeMillis());
        LocalDate currentDate = startTime.toLocalDateTime().toLocalDate();
        LocalDate endDate = endTime.toLocalDateTime().toLocalDate();
        while (!currentDate.isAfter(endDate)) {
            switch (frequencyUnit) {
                case "1":
                    currentDate = currentDate.plusDays(parseInt(frequencyNum));
                    break;
                case "2":
                    currentDate = currentDate.plusWeeks(parseInt(frequencyNum));
                    break;
                case "3":
                    currentDate = currentDate.plusMonths(parseInt(frequencyNum));
                    break;
                case "4":
                    currentDate = currentDate.plusMonths(parseInt(frequencyNum) * 3L);
                    break;
                case "5":
                    currentDate = currentDate.plusYears(parseInt(frequencyNum));
                    break;
                default:
                    throw new IllegalArgumentException("无效的周期单位");
            }
        }
//        return Timestamp.valueOf(currentDate.atTime(0,0,0));

        return Timestamp.valueOf(LocalDate.of(2025, 1, 1).atTime(0, 0, 0));
    }

    public static Timestamp getLatestCheckpoint(Timestamp now, String frequencyUnit) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        // Date time = calendar.getTime();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int wday = calendar.get(Calendar.DAY_OF_WEEK); //
        int day = calendar.get(Calendar.DATE);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        Timestamp resultDate;
        switch (frequencyUnit) {
            case "半年":
                // 判断当前时间处于哪个时间段
                if (month >= 7) {
                    // 7-12月，最近的检查点是当年7月1日00:00:00
                    resultDate = createDateTimestamp(year, 7, 1, 0, 0, 0, 0);
                } else {
                    // 1-6月，最近的检查点是当年1月1日00:00:00
                    resultDate = createDateTimestamp(year, 1, 1, 0, 0, 0, 0);
                }
                break;
            case "周":
                if (wday == Calendar.SUNDAY && hour >= 12) {
                    // 周日12点之后 最近检查点时间为当日12:00:00
                    resultDate = createDateTimestamp(year, month, day, 12, 0, 0, 0);
                } else {
                    // 最近检查点时间为上周日12:00:00
                    // 回退天数
                    int minusDays = (wday + 5) % 7 + 1;
                    calendar.add(Calendar.DATE, -minusDays);
                    calendar.set(Calendar.HOUR_OF_DAY, 12);
                    calendar.set(Calendar.MINUTE, 0);
                    calendar.set(Calendar.SECOND, 0);
                    calendar.set(Calendar.MILLISECOND, 0);
                    resultDate = new Timestamp(calendar.getTimeInMillis());
                }
                break;
            default:
                throw new IllegalArgumentException("无效的周期单位");
        }
        return resultDate;
    }

    public static Timestamp getDeadline(Timestamp checkPointTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(checkPointTime);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH) + 7;
        return createDateTimestamp(year, month, day, 0, 0, 0, 0);
    }

    public static Timestamp getCheckStartTime(Timestamp checkpoint, String frequencyUnit) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(checkpoint);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        Timestamp checkStartTimestamp;
        switch (frequencyUnit) {
            case "半年":
                if (month == 1) {
                    // 1月1日的检查点，上一年7月1日T00:00:00开始检查
                    checkStartTimestamp = createDateTimestamp(year - 1, 7, 1, 0, 0, 0, 0);
                } else {
                    // 7月1日的检查点，当年1月1日T00:00:00开始检查
                    checkStartTimestamp = createDateTimestamp(year, 1, 1, 0, 0, 0, 0);
                }
                break;
            case "周":
                calendar.add(Calendar.DATE, -6);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                checkStartTimestamp = new Timestamp(calendar.getTimeInMillis());
                break;
            default:
                throw new IllegalArgumentException("无效的周期单位");
        }

        return checkStartTimestamp;
    }

    public static Timestamp getCheckEndTime(Timestamp checkpoint, String frequencyUnit) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(checkpoint);
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        Timestamp checkEndTimestamp;

        switch (frequencyUnit) {
            case "半年":
                if (month == 1) {
                    // 1月1日的检查点，上一年12月31日59:59:59检查结束
                    checkEndTimestamp = createDateTimestamp(year - 1, 12, 31, 23, 59, 59, 0);
                } else {
                    // 7月1日的检查点，当年6月30日T23:59:59检查结束
                    checkEndTimestamp = createDateTimestamp(year, 6, 30, 23, 59, 59, 0);
                }
                break;
            case "周":
                calendar.add(Calendar.DATE, -2);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                calendar.set(Calendar.MILLISECOND, 0);
                checkEndTimestamp = new Timestamp(calendar.getTimeInMillis());
                break;
            default:
                throw new IllegalArgumentException("无效的周期单位");
        }

        return checkEndTimestamp;
    }

    public static Timestamp getTestTime(int year, int month, int day) {
        Timestamp testTime = createDateTimestamp(year, month, day, 0, 0, 0, 0);
        return testTime;
    }

    /**
     * 创建指定日期的Timestamp对象（精确到00:00:00.000）
     *
     * @param year  年份
     * @param month 月份（1-12）
     * @param day   日期
     * @return 检查点时间的Timestamp对象
     */
    private static Timestamp createDateTimestamp(int year, int month, int day, int hour, int minute, int second, int millisecond) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, day, hour, minute, second);
        calendar.set(Calendar.MILLISECOND, millisecond);
        return new Timestamp(calendar.getTimeInMillis());
    }

    public static String dateTransformStr(Date date) {
        Instant instant = date.toInstant(); // Date 转 Instant
        LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        return localDate.format(formatter);
    }

    /*  public static void main(String[] args) {
          String dateString = "2025-11-23 12:00:00";
          SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
          Date parse = null;
          try {
              parse = dateFormat.parse(dateString);
          } catch (ParseException e) {
              throw new RuntimeException(e);
          }
          Timestamp timestamp = new Timestamp(parse.getTime());
          System.out.println(timestamp);
          Timestamp latestCheckpoint = DateUtils.getLatestCheckpoint(timestamp, "周");
          Timestamp checkStartTime = DateUtils.getCheckStartTime(latestCheckpoint, "周");
          Timestamp checkEndTime = DateUtils.getCheckEndTime(latestCheckpoint, "周");
          System.out.println(latestCheckpoint);
          System.out.println(checkStartTime);
          System.out.println(checkEndTime);

      }*/
    private static final Map<String, BiFunction<LocalDateTime, Long, LocalDateTime>> MINUS_UNIT_MAP = new HashMap<>();

    static {
        MINUS_UNIT_MAP.put("日", LocalDateTime::minusDays);
        MINUS_UNIT_MAP.put("周", LocalDateTime::minusWeeks);
        MINUS_UNIT_MAP.put("月", LocalDateTime::minusMonths);
        MINUS_UNIT_MAP.put("季度", (date, num) -> date.minusMonths(3L * num));
        MINUS_UNIT_MAP.put("半年", (date, num) -> date.minusMonths(6L * num));
        MINUS_UNIT_MAP.put("年", LocalDateTime::minusYears);
    }

    private static final Map<String, BiFunction<LocalDateTime, Long, LocalDateTime>> PLUS_UNIT_MAP = new HashMap<>();

    static {
        PLUS_UNIT_MAP.put("日", LocalDateTime::plusDays);
        PLUS_UNIT_MAP.put("周", LocalDateTime::plusWeeks);
        PLUS_UNIT_MAP.put("月", LocalDateTime::plusMonths);
        PLUS_UNIT_MAP.put("季度", (date, num) -> date.plusMonths(3L * num));
        PLUS_UNIT_MAP.put("半年", (date, num) -> date.plusMonths(6L * num));
        PLUS_UNIT_MAP.put("年", LocalDateTime::plusYears);
    }


    // 含时分秒
    public static LocalDateTime getDateAfterUnit(LocalDateTime currentDateTime, String unit, Long num) {
        BiFunction<LocalDateTime, Long, LocalDateTime> function = PLUS_UNIT_MAP.get(unit);
        return function == null ? currentDateTime : function.apply(currentDateTime, num);
    }

    // 不含时分秒
    public static LocalDate getDateAfterUnit(LocalDate currentDate, String unit, Long num) {
        LocalDateTime dateTime = currentDate.atStartOfDay();
        LocalDateTime result = getDateAfterUnit(dateTime, unit, num);
        return result.toLocalDate();
    }

    // 含时分秒：返回减去指定周期后的 LocalDateTime
    public static LocalDateTime getDateBeforeUnit(LocalDateTime currentDateTime, String unit, Long num) {
        BiFunction<LocalDateTime, Long, LocalDateTime> function = MINUS_UNIT_MAP.get(unit);
        return function == null ? currentDateTime : function.apply(currentDateTime, num);
    }

    // 不含时分秒：返回减去指定周期后的 LocalDate
    public static LocalDate getDateBeforeUnit(LocalDate currentDate, String unit, Long num) {
        LocalDateTime dateTime = currentDate.atStartOfDay();
        LocalDateTime result = getDateBeforeUnit(dateTime, unit, num);
        return result.toLocalDate();
    }
}
