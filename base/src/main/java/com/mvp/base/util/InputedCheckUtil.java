package com.mvp.base.util;

import android.text.TextUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/3/6)
 */
public class InputedCheckUtil {

    public static boolean checkMobilePhone(String mobilePhone) {

        if (TextUtils.isEmpty(mobilePhone)){
            return false;
        }

        if (mobilePhone.length() < 11) {
            return false;
        }

        if (mobilePhone.startsWith("0")) {
            return false;
        }

        return true;
    }

    /***
     * 校验是否为合法的身份证
     *
     * @param cid
     * @return
     * @throw
     * @return boolean
     */
    public static boolean checkIdentity(String cid) {
        if (checkCid(cid) == 0) {
            return true;
        }
        return false;
    }

    public static int checkCid(String cid) {
        /**
         * 0：合法 1：非法格式 2：非法地区 3：非法生日 4：非法校验
         */

        String[] areas = new String[] { null, null, null, null, null, null,
                null, null, null, null, null, "北京", "天津", "河北", "山西", "内蒙古",
                null, null, null, null, null, "辽宁", "吉林", "黑龙江", null, null,
                null, null, null, null, null, "上海", "江苏", "浙江", "安微", "福建",
                "江西", "山东", null, null, null, "河南", "湖北", "湖南", "广东", "广西",
                "海南", null, null, null, "重庆", "四川", "贵州", "云南", "西藏", null,
                null, null, null, null, null, "陕西", "甘肃", "青海", "宁夏", "新疆",
                null, null, null, null, null, "台湾", null, null, null, null,
                null, null, null, null, null, "香港", "澳门", null, null, null,
                null, null, null, null, null, "国外", null, null, null, null,
                null, null, null, null };

        String regexCid = "^(^\\d{15}$|^\\d{18}$|^\\d{17}(\\d|X|x))$";

        if (Pattern.matches(regexCid, cid)) {
            // 地区
            int areacode = Integer.parseInt(cid.substring(0, 2));
            if (areas[areacode] == null)
                return 2;
            System.out.println("area = " + areas[areacode]);
            // 生日
            String dateStrSrc = null;
            if (cid.length() == 18) {
                dateStrSrc = cid.substring(6, 6 + 8);
            } else {
                dateStrSrc = 19 + cid.substring(6, 6 + 6);
            }
            String dateStr = dateStrSrc.substring(0, 4) + "-"
                    + dateStrSrc.substring(4, 6) + "-"
                    + dateStrSrc.substring(6, 8);

            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
            format.setLenient(false);
            try {
                Date date = format.parse(dateStr);
                if (date == null)
                    return 3;
                System.out.println("birthday = " + date.toString());
            } catch (ParseException e) {
                e.printStackTrace();
                return 3;
            }

            // DateFormat dateFormat = DateFormat.getDateInstance();
            // dateFormat.setLenient(false);
            // try {
            // Date date = dateFormat.parse(dateStr);
            // System.out.println("---------------------3");
            // if (date == null)
            // return 3;
            // System.out.println("birthday = " + date.toString());
            // } catch (ParseException e) {
            // return 3;
            // }
            // 校验位比对
            if (cid.length() == 18) {
                byte[] wi = new byte[17];
                for (int i = 0; i < wi.length; i++) {
                    int k = (int) Math.pow(2, (wi.length - i));
                    wi[i] = (byte) (k % 11);
                }

                int sum = 0;
                // 进行加权求和
                for (int i = 0; i < 17; i++) {
                    sum += Integer.parseInt(cid.substring(i, i + 1)) * wi[i];
                }
                // 取模运算，得到模值
                byte code = (byte) (sum % 11);
                String checkCode = "10X98765432";
                String check = checkCode.substring(code, code + 1);
                System.out.println("check = " + check);
                if (!cid.substring(17, 18).equalsIgnoreCase(check)) {
                    return 4;
                }
            }
            // 男女
            if (cid.length() == 18) {
                System.out.println(cid.substring(16, 17));
                if (Integer.parseInt(cid.substring(16, 17)) % 2 == 1) {
                    System.out.println("sex = " + "男");
                } else {
                    System.out.println("sex = " + "女");
                }
            } else {
                System.out.println(cid.substring(13, 14));
                if (Integer.parseInt(cid.substring(13, 14)) % 2 == 1) {
                    System.out.println("sex = " + "男");
                } else {
                    System.out.println("sex = " + "女");
                }
            }
        } else {
            return 1;
        }

        return 0;
    }
}
