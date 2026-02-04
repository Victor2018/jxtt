package cn.tfb.msshop.ttlibrary.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: DateUtil.java
 * Author: Victor
 * Date: 2019/9/23 11:06
 * Description:
 * -----------------------------------------------------------------
 */
public class DateUtil {
    private static String TAG = "DateUtil";
    /**
     * 获取昨天的日期
     * @return
     */
    public static String getDateOfYesterday() {
        Date date=new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(calendar.DATE,-1);
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String dateString = formatter.format(date);
        Loger.e(TAG, "getDateOfYesterday-dateString = " + dateString);
        return dateString;
    }

    /**
     * 获取今天的日期
     * @return
     */
    public static String getDateOfToday() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("MM月dd日");
        String today = formatter.format(date);
        today += " ";
        today += "今天";
        Loger.e(TAG, "getDateOfToday-today" + today);
        return today;
    }
    /**
     * 获取今天的日期
     * @return
     */
    public static String getToday() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String today = formatter.format(date);
        Loger.e(TAG, "getToday-today" + today);
        return today;
    }
    public static String getTodayByFormat(String format) {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        String today = formatter.format(date);
        Loger.e(TAG, "getToday-today" + today);
        return today;
    }

    /**
     * 获取明天的日期
     * @return
     */
    public static String getDateOfTomorrow() {
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(calendar.DATE,+1);//把日期往后增加一天，整数往后推，负数往前移动
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("MM月dd日");
        SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd");
        String dateString = formatter.format(date);
        dateString += " ";
        dateString += getWeek(formatter2.format(date));
        Loger.e(TAG, "getDateOfTomorrow-dateString = " + dateString);
        return dateString;
    }
    public static String getTomorrowDate() {
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(calendar.DATE,+1);//把日期往后增加一天，整数往后推，负数往前移动
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("MM月dd日");
        String dateString = formatter.format(date);
        Loger.e(TAG, "getDateOfTomorrow-dateString = " + dateString);
        return dateString;
    }
    /**
     * 获取后天的日期
     * @return
     */
    public static String getDateAfterTomorrow() {
        Date date=new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(calendar.DATE,+2);//把日期往后增加一天，整数往后推，负数往前移动
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("MM月dd日");
        SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd");
        String dateString = formatter.format(date);
        dateString += " ";
        dateString += getWeek(formatter2.format(date));
        Loger.e(TAG, "getDateAfterTomorrow-dateString = " + dateString);
        return dateString;
    }
    public static String getAfterTomorrowDate() {
        Date date=new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(calendar.DATE,+2);//把日期往后增加一天，整数往后推，负数往前移动
        date=calendar.getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("MM月dd日");
        String dateString = formatter.format(date);
        Loger.e(TAG, "getDateAfterTomorrow-dateString = " + dateString);
        return dateString;
    }

    /**
     * 获取年
     * @return
     */
    public static int getYear(){
        Calendar cd = Calendar.getInstance();
        return  cd.get(Calendar.YEAR);
    }
    /**
     * 获取月
     * @return
     */
    public static int getMonth(){
        Calendar cd = Calendar.getInstance();
        int month = cd.get(Calendar.MONTH)+1;
        Loger.e(TAG,"getMonth-month = " + month);
        return  month;
    }
    /**
     * 获取日
     * @return
     */
    public static int getDay(){
        Calendar cd = Calendar.getInstance();
        int day = cd.get(Calendar.DATE);
        Loger.e(TAG,"getDay-day = " + day);
        return  day;
    }

    /**
     * 获取时
     * @return
     */
    public static int getHour(){
        Calendar cd = Calendar.getInstance();
        return  cd.get(Calendar.HOUR_OF_DAY);
    }
    /**
     * 获取分
     * @return
     */
    public static int getMinute(){
        Calendar cd = Calendar.getInstance();
        return  cd.get(Calendar.MINUTE);
    }

    /**
     * 根据当前日期获得是星期几
     * time=yyyy-MM-dd
     * @return
     */
    public static String getWeek(String time) {
        String Week = "";
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(format.parse(time));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        int wek=c.get(Calendar.DAY_OF_WEEK);

        if (wek == 1) {
            Week = "星期日";
        }
        if (wek == 2) {
            Week = "星期一";
        }
        if (wek == 3) {
            Week = "星期二";
        }
        if (wek == 4) {
            Week = "星期三";
        }
        if (wek == 5) {
            Week = "星期四";
        }
        if (wek == 6) {
            Week = "星期五";
        }
        if (wek == 7) {
            Week = "星期六";
        }
        return Week;
    }
    /**
     * 根据当前日期获得是星期几
     * time=yyyy-MM-dd
     * @return
     */
    public static int getWeekIndexByDate(String time) {
        Loger.e(TAG,"time = " + time);
        int week;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(format.parse(time));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        week = c.get(Calendar.DAY_OF_WEEK);
        Loger.e(TAG,"week = " + week);
        int weekIndex = transeWeek2Index(week);
        Loger.e(TAG,"weekIndex = " + weekIndex);
        return weekIndex;
    }

    /**
     * 根据星期获取index
     * @param week
     * @return
     */
    public static int transeWeek2Index (int week) {
        return week < 2 ? 6: (week - 2);
    }

    public static String transDate (String inputDate,String inputFormat,String outFormat) {
        String date = "";
        SimpleDateFormat format = new SimpleDateFormat(inputFormat);
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(format.parse(inputDate));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Loger.e(TAG,"inputDate = " + inputDate);
        SimpleDateFormat formatter = new SimpleDateFormat(outFormat);
        date = formatter.format(c.getTime());
        Loger.e(TAG,"date = " + date);
        return date;
    }

    /**
     * 比较两个时间大小
     * @param date1
     * @param date2
     * @return
     */
    public static int compareDate(String date1, String date2) {
        Loger.e(TAG,"compareDate-date1 = " + date1);
        Loger.e(TAG,"compareDate-date2 = " + date2);
        DateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
        try {
            Date dt1 = df.parse(date1);
            Date dt2 = df.parse(date2);
            if (dt1.getTime() > dt2.getTime()) {
                System.out.println("dt1 在dt2前");
                return 1;
            } else if (dt1.getTime() < dt2.getTime()) {
                System.out.println("dt1在dt2后");
                return -1;
            } else {
                return 0;
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return 0;
    }

}
