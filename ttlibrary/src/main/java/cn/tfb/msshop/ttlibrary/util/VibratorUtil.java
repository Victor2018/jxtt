package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.os.Vibrator;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VibratorUtil.java
 * Author: Victor
 * Date: 2019/6/20 15:24
 * Description: 震动工具
 * -----------------------------------------------------------------
 */
public class VibratorUtil {
    public static void Vibrate(Context context, long milliseconds) {
        if (context == null) return;
        Vibrator vib = (Vibrator) context.getSystemService(Service.VIBRATOR_SERVICE);
        if (vib == null) return;
        vib.vibrate(milliseconds);
    }

    public static void Vibrate(Context context, long[] pattern, boolean isRepeat) {
        if (context == null) return;
        Vibrator vib = (Vibrator) context.getSystemService(Service.VIBRATOR_SERVICE);
        if (vib == null) return;
        vib.vibrate(pattern, isRepeat ? 1 : -1);
    }
}
