package com.mvp.base.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * <p>时间格式化，显示为今天、昨天、星期（5天内）、日期</p>
 *
 * @author chenqingguang
 * @version 1.0 (16/7/22)
 */
public class DateFormat {

    public static final String DATA_FORMAT_DEFAULT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATA_FORMAT_HOUR_AND_MINUTE = "HH:mm";
    public static final String DATA_FORMAT_YEAR_HOUR_MINUTE = "yyyy/MM/dd";
    public static final String DATA_FORMAT_Y_M_D = "yyyy-MM-dd";
    public static final String DATA_FORMAT_YMD = "yyyyMMdd";
    public static final String TODAY = "今天";
    public static final String YESTERDAY = "昨天";
    public static final int DAY_0 = 0;
    public static final int DAY_1 = 1;
    public static final int DAY_2 = 2;
    public static final int DAY_3 = 3;
    public static final int DAY_4 = 4;
    public static final int DAY_5 = 5;
    public static final int DAY_6 = 6;


    /**
     * 将日期信息转换成今天、昨天、星期
     * @param date
     * @return
     */
    public static String getDateDetail(String date){
        java.text.DateFormat df = new SimpleDateFormat(DATA_FORMAT_DEFAULT);
        Date today;
        Date target;
        try {
            today = df.parse(currentTime());
            target = df.parse(date);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        }
        long intervalMilli = today.getTime() - target.getTime();
        int diff = (int) (intervalMilli / (24 * 60 * 60 * 1000));
        return showDateDetail(diff, target);
    }

    /**
     * 将日期差显示为日期或者星期
     * @param diff
     * @param target
     * @return
     */
    private static String showDateDetail(int diff, final Date target){
        java.text.DateFormat df = new SimpleDateFormat(DATA_FORMAT_HOUR_AND_MINUTE);
        switch(diff){
            case DAY_0:
                if (IsYesterday(target)) {
                    return YESTERDAY;
                }

                return TODAY + " " + df.format(target);
            case DAY_1:
                return YESTERDAY;
            case DAY_2:
                return DayOfWeek(target);
            case DAY_3:
                return DayOfWeek(target);
            case DAY_4:
                return DayOfWeek(target);
            case DAY_5:
                return DayOfWeek(target);
            case DAY_6:
                return DayOfWeek(target);
            default:
                java.text.DateFormat dateFormat = new SimpleDateFormat(DATA_FORMAT_YEAR_HOUR_MINUTE);
                return dateFormat.format(target);
        }
    }

    /**
     * 将日期差显示为星期
     * @param target
     * @return
     */
    private static String DayOfWeek(Date target){
        java.text.DateFormat df = new SimpleDateFormat("EEEE");
        return df.format(target);
    }

    /**
     * 判断是否为昨天
     * @param day 传入的 时间
     * @return true今天 false不是
     * @throws ParseException
     */
    public static boolean IsYesterday(Date day) {
        Calendar pre = Calendar.getInstance();
        Date predate = new Date(System.currentTimeMillis());
        pre.setTime(predate);
        Calendar cal = Calendar.getInstance();
        cal.setTime(day);
        if (cal.get(Calendar.YEAR) == (pre.get(Calendar.YEAR))) {
            int diffDay = cal.get(Calendar.DAY_OF_YEAR)
                    - pre.get(Calendar.DAY_OF_YEAR);
            if (diffDay == -1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get current time and format as yyyy-MM-dd hh:mm:ss
     * @return
     */
    public static String currentTime(){
        SimpleDateFormat sdf = new SimpleDateFormat(DATA_FORMAT_DEFAULT);
        return sdf.format(new Date());
    }

    /**
     * Get current time and format as yyyy-MM-dd hh:mm:ss
     * @return
     */
    public static String currentDate(){
        SimpleDateFormat sdf = new SimpleDateFormat(DATA_FORMAT_YMD);
        return sdf.format(new Date());
    }

    public static String getTime(Date date) {//可根据需要自行截取数据显示
        SimpleDateFormat format = new SimpleDateFormat(DATA_FORMAT_Y_M_D);
        return format.format(date);
    }

    public static String formatNum(int time) {
        return time < 10 ? "0" + time : String.valueOf(time);
    }

    public static String formatMillisecond(int millisecond) {
        String retMillisecondStr;

        if (millisecond > 99) {
            retMillisecondStr = String.valueOf(millisecond / 10);
        } else if (millisecond <= 9) {
            retMillisecondStr = "0" + millisecond;
        } else {
            retMillisecondStr = String.valueOf(millisecond);
        }

        return retMillisecondStr;
    }
}
