package com.mvp.base.util;

import android.text.TextUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/6/21)
 */
public class DataConversionUtil {

    public static double parseDoubleWithString(String value) {
        if (TextUtils.isEmpty(value)) {
            return 0;
        }

        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int valueOfString(String value) {
        if (TextUtils.isEmpty(value)) {
            return 0;
        }

        try {
            return Integer.valueOf(value);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static boolean booleanValueOfString(String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }

        try {
            return Boolean.valueOf(value);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String getNumUnit(String number) {
        double value = DataConversionUtil.parseDoubleWithString(number);
        if (value >= 10000) {
            return "万";
        }

        if (value >= 1000) {
            return "千";
        }

        return "";
    }

    public static String getNum(String number) {
        double value = DataConversionUtil.parseDoubleWithString(number);
        if (value < 1000) {
            return NumberFormatUtil.formatValueFromString(number);
        }

        if (value >= 1000 && value < 10000) {
            double n = value/1000;
            return NumberFormatUtil.formatValueFromDouble(n);
        }

        double n = value/10000;
        return NumberFormatUtil.formatValueFromDouble(n);
    }

    /**
     * 保留中间的空格，过滤字符串前后的空格
     *
     * @param str
     * @return
     */
    public static String saveStrInnerSpace(String str) {
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        str = str.trim();
        while (str.startsWith(" ")) {
            str = str.substring(1, str.length()).trim();
        }
        while (str.endsWith(" ")) {
            str = str.substring(0, str.length() - 1).trim();
        }
        return str;
    }

    public static long stringToLong(String time) {
        if (TextUtils.isEmpty(time)) {
            return 0;
        }

        try {
            return Long.parseLong(time);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public static String getEncryptPhone(String p) {
        String phone = p;
        if (phone != null && phone.length() == 11) {
            phone = phone.substring(0, 3) + "****" + phone.substring(7,
                    phone.length());
        }

        return phone;
    }

    /**
     * 日期时间字符串转换成毫秒
     *
     * @param date
     * @return
     */
    public static long DateToMillis(String date) {
        Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return calendar.getTimeInMillis();
    }
}
