package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.math.BigDecimal;

/**
 * @author AJY
 * @date 2019/3/7
 * @description SharedPreferences 工具类
 */
public class SPUtils {

    private SharedPreferences sp;

    private static Context context;

    private static String name;


    private static class Hodler {
        public final static SPUtils INSTANCE = new SPUtils();
    }

    public static SPUtils getInstance() {
        return Hodler.INSTANCE;
    }

    private SPUtils() {
        sp = context.getSharedPreferences(name, Context.MODE_PRIVATE);
    }

    public static void init(Context context, String name) {
        SPUtils.context = context;
        SPUtils.name = name;
    }


    public void put(String key, Object value) {
        SharedPreferences.Editor editor = sp.edit();
        String type = value.getClass().getSimpleName();
        try {
            switch (type) {
                case "Boolean":
                    editor.putBoolean(key, (Boolean) value);
                    break;
                case "Long":
                    editor.putLong(key, (Long) value);
                    break;
                case "Float":
                    editor.putFloat(key, (Float) value);
                    break;
                case "String":
                    editor.putString(key, (String) value);
                    break;
                case "Integer":
                    editor.putInt(key, (Integer) value);
                    break;
                default:
                    Gson gson = new Gson();
                    String json = gson.toJson(value);
                    editor.putString(key, json);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        editor.apply();
    }

    public <T> T get(String key, Object defValue) {
        Object result;
        String type = defValue.getClass().getSimpleName();
        try {
            switch (type) {
                case "Boolean":
                    result = sp.getBoolean(key, (Boolean) defValue);
                    break;
                case "Long":
                    result = sp.getLong(key, (Long) defValue);
                    break;
                case "Float":
                    result = sp.getFloat(key, (Float) defValue);
                    break;
                case "String":
                    result = sp.getString(key, (String) defValue);
                    break;
                case "Integer":
                    result = sp.getInt(key, (Integer) defValue);
                    break;
                default:
                    Gson gson = new Gson();
                    String json = sp.getString(key, "");
                    if (!json.equals("") && json.length() > 0) {
                        result = gson.fromJson(json, defValue.getClass());
                    } else {
                        result = defValue;
                    }
                    break;
            }
        } catch (Exception e) {
            result = null;
            e.printStackTrace();
        }
        return (T) result;
    }

    public static String toNumber(int number) {
        String str = "";
        if (number <= 0) {
            str = "0";
        } else if (number < 10000) {
            str = number + "";
        } else {
            double d = (double) number;
            //将数字转换成万
            double num = d / 10000;
            BigDecimal b = new BigDecimal(num);
            //四舍五入保留小数点后一位
            double f1 = b.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            str = f1 + "w";
        }
        return str;
    }

    public static String toNumber2(int number) {
        String str = "";
        if (number <= 0) {
            str = "0";
        } else if (number < 100000000) {
            str = number + "";
        } else {
            double d = (double) number;
            //将数字转换成万
            double num = d / 10000;
            BigDecimal b = new BigDecimal(num);
            //四舍五入保留小数点后一位
            double f1 = b.setScale(1, BigDecimal.ROUND_HALF_UP).doubleValue();
            str = f1 + "万";
        }
        return str;
    }
}
