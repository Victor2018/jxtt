package com.mvp.base.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;

import java.math.BigInteger;
import java.net.NetworkInterface;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

/**
 * Author : zhouyx
 * Date   : 2015/9/6
 */
public class DeviceUtil {

    /**
     * 唯一的设备ID：
     * GSM手机的 IMEI 和 CDMA手机的 MEID.
     * Return null if device ID is not available.
     */
    public static String getDeviceId(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context
                .TELEPHONY_SERVICE);
        return tm.getDeviceId();
    }

    /**
     * 设备的软件版本号：
     * 例如：the IMEI/SV(software version) for GSM phones.
     * Return null if the software version is not available.
     */
    public static String getDeviceSoftwareVersion(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context
                .TELEPHONY_SERVICE);
        return tm.getDeviceSoftwareVersion();
    }

    /**
     * 获取手机名称
     * @return
     */
    public static String getDeviceName(){
        return android.os.Build.MANUFACTURER;
    }

    /**
     * Nexus
     */
    public static boolean hasNavigationBar() {
        return getDeviceName().equals("LGE");
    }


    public static String getDeviceIMEI(Context context) {
        SharedPreferences sp = context.getSharedPreferences("Statistics", 0);
        String imei = sp.getString("IMEI", "");
        if(TextUtils.isEmpty(imei)) {
            try {
                TelephonyManager editor = (TelephonyManager)context.getSystemService("phone");
                imei = editor.getDeviceId();
            } catch (SecurityException var4) {
                Log.e("DeviceUtils", "SecurityException!!!");
            }

            if(TextUtils.isEmpty(imei) || imei.equals("000000000000000") || imei.equals("000000000000")) {
                SecureRandom editor1 = new SecureRandom();
                imei = (new BigInteger(64, editor1)).toString(16);
            }

            SharedPreferences.Editor editor2 = sp.edit();
            editor2.putString("IMEI", imei);
            editor2.apply();
        }

        return imei;
    }

    public static String getDeviceIMSI(Context context) {
        SharedPreferences sp = context.getSharedPreferences("Statistics", 0);
        String imsi = sp.getString("IMSI", "");
        if(TextUtils.isEmpty(imsi)) {
            try {
                TelephonyManager editor = (TelephonyManager)context.getSystemService("phone");
                imsi = editor.getSubscriberId();
            } catch (SecurityException var4) {
                Log.e("DeviceUtils", "SecurityException!!!");
            }

            Log.i("DeviceUtils", "IMSI is: " + imsi);
            if(!TextUtils.isEmpty(imsi)) {
                SharedPreferences.Editor editor1 = sp.edit();
                editor1.putString("IMSI", imsi);
                editor1.apply();
            }
        }

        return imsi;
    }

    public static String getWifiMacAddress(Context context) {
        try {
            ArrayList all = Collections.list(NetworkInterface.getNetworkInterfaces());
            Iterator var2 = all.iterator();

            while(var2.hasNext()) {
                NetworkInterface nif = (NetworkInterface)var2.next();
                if(nif.getName().equalsIgnoreCase("wlan0")) {
                    byte[] macBytes = nif.getHardwareAddress();
                    if(macBytes == null) {
                        return "";
                    }

                    StringBuilder res1 = new StringBuilder();
                    byte[] var6 = macBytes;
                    int var7 = macBytes.length;

                    for(int var8 = 0; var8 < var7; ++var8) {
                        byte b = var6[var8];
                        res1.append(String.format("%02X:", new Object[]{Byte.valueOf(b)}));
                    }

                    if(res1.length() > 0) {
                        res1.deleteCharAt(res1.length() - 1);
                    }

                    return res1.toString();
                }
            }
        } catch (Exception var10) {
            ;
        }

        return "02:00:00:00:00:00";
    }


    //key为渠道名的key，对应友盟的 UMENG_CHANNEL
    public static String getChannel(Context context,String key) {
        try {
            PackageManager pm = context.getPackageManager();
            ApplicationInfo appInfo = pm.getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            return appInfo.metaData.getString(key);
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return "";
    }

    public static String getChannelName(Activity ctx) {
        if (ctx == null) {
            return null;
        }
        String channelName = null;
        try {
            PackageManager packageManager = ctx.getPackageManager();
            if (packageManager != null) {
                //注意此处为ApplicationInfo 而不是 ActivityInfo,因为友盟设置的meta-data是在application标签中，而不是某activity标签中，所以用ApplicationInfo
                ApplicationInfo applicationInfo = packageManager.getApplicationInfo(ctx.getPackageName(), PackageManager.GET_META_DATA);
                if (applicationInfo != null) {
                    if (applicationInfo.metaData != null) {
                        channelName = applicationInfo.metaData.get("UMENG_CHANNEL")+"";
                    }
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        if (channelName.isEmpty()){
            channelName="未获取到";
        }
        return channelName;
    }

}
