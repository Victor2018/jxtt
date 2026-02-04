package cn.tfb.msshop.util;

import android.content.Context;
import android.util.DisplayMetrics;

import cn.tfb.msshop.app.MallApplication;

import java.lang.reflect.Field;

public class ScreenUtil {

    /**
     * @param dpValue
     * @return int
     * @Title: dip2px
     * @Description: TODO(根据手机的分辨率从 dp 的单位 转成为 px ( 像素))
     */
    public static int dip2px(float dpValue) {
        final float scale = MallApplication.getInstance().getResources()
                .getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    public static int dp2px(Context context, double dpValue) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dpValue * density + 0.5);
    }

    /**
     * @param pxValue
     * @return int
     * @Title: px2dip
     * @Description: TODO(根据手机的分辨率从 px ( 像素) 的单位 转成为 dp)
     */
    public static int px2dip(float pxValue) {
        final float scale = MallApplication.getInstance().getResources()
                .getDisplayMetrics().density;
        return (int) (pxValue / scale + 0.5f);
    }

    /**
     * @return int[] 返回类型
     * @Title: getScreenSize
     * @Description: TODO(屏幕宽高)
     */
    private static int[] getScreenSize() {
        DisplayMetrics dm = new DisplayMetrics();
        dm = MallApplication.getInstance().getResources().getDisplayMetrics();
        int screenWidth = dm.widthPixels;
        int screenHeight = dm.heightPixels;

        return new int[]{screenWidth, screenHeight};
    }

    /**
     * @param context
     * @return int
     * @Title: getStatusBarHeight
     * @Description: 获取状态栏高度
     */
    public static int getStatusBarHeight(Context context) {
        Class<?> c = null;
        Object obj = null;
        Field field = null;
        int x = 0, statusBarHeight = 0;
        try {
            c = Class.forName("com.android.internal.R$dimen");
            obj = c.newInstance();
            field = c.getField("status_bar_height");
            x = Integer.parseInt(field.get(obj).toString());
            statusBarHeight = context.getResources().getDimensionPixelSize(x);
        } catch (Exception e1) {
            e1.printStackTrace();
        }
        return statusBarHeight;
    }

    /**
     * @return int 返回类型
     * @Title: getScreenWidth
     * @Description: 获取手机屏幕的宽度
     */
    public static int getScreenWidth() {
        int screen[] = getScreenSize();
        return screen[0];
    }

    /**
     * @return int 返回类型
     * @Title: getScreenHeight
     * @Description: 获取手机屏幕的高度
     */
    public static int getScreenHeight() {
        int screen[] = getScreenSize();
        return screen[1];
    }

}