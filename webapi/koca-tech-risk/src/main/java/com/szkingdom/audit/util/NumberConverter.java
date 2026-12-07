package com.szkingdom.audit.util;

public class NumberConverter {
    private static final String[] CHINESE_NUMBERS = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
    private static final String[] CHINESE_UNITS = {"", "十", "百", "千"};

    public static String toChinese(int num) {
        if (num < 1) {
            return "";
        }
        String[] chineseDigits = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};
        if (num <= 10) {
            return chineseDigits[num];
        } else if (num < 20) {
            // 11-19 应显示为“十一”到“十九”（省略前面的“一”）
            return "十" + chineseDigits[num - 10];
        } else {
            // 20及以上数字的处理（可根据需求扩展）
            int tens = num / 10;
            int units = num % 10;
            String res = chineseDigits[tens] + "十";
            if (units != 0) {
                res += chineseDigits[units];
            }
            return res;
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 10; i++) {
            System.out.println(i + " -> " + toChinese(i));
        }
    }
}
