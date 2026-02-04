package cn.tfb.msshop.ttlibrary.util;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class FormatUtils {

    public static String number(int num) {
        if (num > 10000) {
            double a = (double) num / 10000;
            DecimalFormat df = new DecimalFormat("0.0");
            return df.format(a) + "万";
        }
        return String.valueOf(num);
    }

    public static void copyStr(Context context, String copyStr, String toastStr) {
        //获取剪贴板管理器：
        ClipboardManager cm = (ClipboardManager) context.getApplicationContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            // 创建普通字符型ClipData
            ClipData mClipData = ClipData.newPlainText("", copyStr);
            // 将ClipData内容放到系统剪贴板里。
            cm.setPrimaryClip(mClipData);
            ToastUtils.showShort(context.getApplicationContext(), toastStr);
        }
    }

    public static List<Integer> getIndex(String strings, String str) {
        List<Integer> list = new ArrayList<>();
        int flag = 0;
        while (strings.indexOf(str) != -1) {
            //截取包含自身在内的前边部分
            String aa = strings.substring(0, strings.indexOf(str) + str.length());
            flag = flag + aa.length();
            list.add(flag - str.length());
            strings = strings.substring(strings.indexOf(str) + str.length());
        }
        return list;
    }
}
