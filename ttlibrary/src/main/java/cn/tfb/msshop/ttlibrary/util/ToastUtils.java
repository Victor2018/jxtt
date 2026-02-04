package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.support.annotation.IntegerRes;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by longtv, All rights reserved.
 * -----------------------------------------------------------------
 * File: ToastUtils.java
 * Author: Victor
 * Date: 2018/8/13 15:26
 * Description: 吐司工具类
 * -----------------------------------------------------------------
 */

public class ToastUtils {

    /**
     * 调试模式下可显示
     *
     * @param msg
     */
    public static void showDebug(Context context,String msg) {
        if (AppConfig.MODEL_DEBUG) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 调试模式下可显示
     *
     * @param resId
     */
    public static void showDebug(Context context,@IntegerRes int resId) {
        if (AppConfig.MODEL_DEBUG) {
            final String text = ResUtils.getStringRes(context,resId);
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 短暂显示
     *
     * @param msg
     */
    public static void showShort(Context context,CharSequence msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    public static void show(Context context,CharSequence msg) {
        if (msg == null) return;
        if (TextUtils.isEmpty(msg.toString())) return;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        //自定义布局
        View view = inflater.inflate(R.layout.toast_layout, null);
        TextView mTvMessage = (TextView) view.findViewById(R.id.tv_message);
        mTvMessage.setText(msg);
        Toast mToast = new Toast(context);
        mToast.setGravity(Gravity.CENTER, 0, 0);
        mToast.setDuration(Toast.LENGTH_SHORT);
        mToast.setView(view);
        mToast.show();
    }
    public static void show(Context context,int resId) {
        String msg = ResUtils.getStringRes(context,resId);
        if (msg == null) return;
        if (TextUtils.isEmpty(msg.toString())) return;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        //自定义布局
        View view = inflater.inflate(R.layout.toast_layout, null);
        TextView mTvMessage = (TextView) view.findViewById(R.id.tv_message);
        mTvMessage.setText(msg);
        Toast mToast = new Toast(context);
        mToast.setGravity(Gravity.CENTER, 0, 0);
        mToast.setDuration(Toast.LENGTH_SHORT);
        mToast.setView(view);
        mToast.show();
    }

    /**
     * 短暂显示
     *
     * @param resId
     */
    public static void showShort(Context context,int resId) {
        final String text = ResUtils.getStringRes(context,resId);
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
    }

    /**
     * 长时间显示
     *
     * @param msg
     */
    public static void showLong(Context context,CharSequence msg) {
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
    }

    /**
     * 短暂显示
     *
     * @param resId
     */
    public static void showLong(Context context,int resId) {
        final String text = ResUtils.getStringRes(context,resId);
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }

    private final static int SPACE_TIME = 500;//2次点击的间隔时间，单位ms
    private static long lastClickTime;

    public synchronized static boolean isDoubleClick() {
        long currentTime = System.currentTimeMillis();
        boolean isClick;
        if (currentTime - lastClickTime > SPACE_TIME) {
            isClick = false;
        } else {
            isClick = true;
        }
        lastClickTime = currentTime;
        return isClick;
    }


}
