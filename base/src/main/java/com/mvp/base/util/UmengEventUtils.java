package com.mvp.base.util;

import android.content.Context;
import android.net.NetworkRequest;

import com.umeng.analytics.MobclickAgent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (18/1/9)
 */
public class UmengEventUtils {

    private static final String DEVICEID = "deviceid";
    private static final String IMSI = "imsi";
    private static final String MAC = "mac";
    private static final String PHONEMODEL = "phone_model";
    private static final String USERID = "userid";
    private static final String PHONE = "phone";
    private static final String GOODSID = "goodsid";
    private static final String GOODSNAME = "goodsname";
    private static final String SHOPID = "shopid";
    private static final String SHOPNAME = "shopname";
    private static final String PRICE = "price";
    private static final String PAYWAY = "payway";

    private static List<String> needUploadKey = new ArrayList();

    static {
      needUploadKey.add( "home_banner_1");
      needUploadKey.add( "home_banner_2");
      needUploadKey.add( "home_banner_3");
      needUploadKey.add( "home_banner_4");
      needUploadKey.add( "home_banner_5");
      needUploadKey.add( "home_banner_6");
      needUploadKey.add( "home_banner_7");
      needUploadKey.add( "home_banner_8");
      needUploadKey.add( "home_icon_1");
      needUploadKey.add( "home_icon_2");
      needUploadKey.add( "home_icon_3");
      needUploadKey.add( "home_icon_4");
      needUploadKey.add( "home_icon_5");
      needUploadKey.add( "home_icon_6");
      needUploadKey.add( "home_icon_7");
      needUploadKey.add( "home_icon_8");
      needUploadKey.add( "home_icon_9");
      needUploadKey.add( "home_icon_10");
      needUploadKey.add( "Convenient_Pay_icon_1");
      needUploadKey.add( "Convenient_Pay_icon_2");
      needUploadKey.add( "Convenient_Pay_icon_3");
      needUploadKey.add( "Convenient_Pay_icon_4");
      needUploadKey.add( "Convenient_Pay_icon_5");
      needUploadKey.add( "Convenient_Pay_icon_6");
      needUploadKey.add( "Convenient_Pay_icon_7");
      needUploadKey.add( "Convenient_Pay_icon_8");
      needUploadKey.add( "Travel_service_icon_1");
      needUploadKey.add( "Travel_service_icon_2");
      needUploadKey.add( "Travel_service_icon_3");
      needUploadKey.add( "Travel_service_icon_4");
      needUploadKey.add( "Travel_service_icon_5");
      needUploadKey.add( "Travel_service_icon_6");
      needUploadKey.add( "Travel_service_icon_7");
      needUploadKey.add( "Travel_service_icon_8");
      needUploadKey.add( "promotion_up_ad");
      needUploadKey.add( "promotion_up_ad_commodity_1");
      needUploadKey.add( "promotion_up_ad_commodity_2");
      needUploadKey.add( "promotion_up_ad_commodity_3");
      needUploadKey.add( "promotion_up_ad_commodity_4");
      needUploadKey.add( "promotion_up_ad_commodity_5");
      needUploadKey.add( "promotion_up_ad_commodity_6");
      needUploadKey.add( "promotion_up_ad_commodity_7");
      needUploadKey.add( "promotion_up_ad_commodity_8");
      needUploadKey.add( "promotion_up_ad_commodity_9");
      needUploadKey.add( "promotion_up_ad_commodity_10");
      needUploadKey.add( "promotion_entrance");
      needUploadKey.add( "home_promotion_commodity_1");
      needUploadKey.add( "home_promotion_commodity_2");
      needUploadKey.add( "home_promotion_commodity_3");
      needUploadKey.add( "home_promotion_commodity_4");
      needUploadKey.add( "home_promotion_commodity_5");
      needUploadKey.add( "home_promotion_commodity_6");
      needUploadKey.add( "home_promotion_commodity_7");
      needUploadKey.add( "home_promotion_commodity_8");
      needUploadKey.add( "home_promotion_commodity_9");
      needUploadKey.add( "home_promotion_commodity_10");
      needUploadKey.add( "Six_big_plates_1");
      needUploadKey.add( "Six_big_plates_2");
      needUploadKey.add( "Six_big_plates_3");
      needUploadKey.add( "Six_big_plates_4");
      needUploadKey.add( "Six_big_plates_5");
      needUploadKey.add( "Six_big_plates_6");
      needUploadKey.add( "Specialties_up_ad");
      needUploadKey.add( "Specialties_1");
      needUploadKey.add( "Specialties_2");
      needUploadKey.add( "Specialties_3");
      needUploadKey.add( "Specialties_down_information_1");
      needUploadKey.add( "Specialties_down_information_2");
      needUploadKey.add( "Good_daily_shop_1");
      needUploadKey.add( "Good_daily_shop_2");
      needUploadKey.add( "Good_daily_shop_3");
      needUploadKey.add( "Good_daily_shop_4");
      needUploadKey.add( "Good_daily_shop_down_ad");

    }

    private static OnClickEvent onClickEvent;

    public static void setOnClickEvent(OnClickEvent onClickEvent) {
        UmengEventUtils.onClickEvent = onClickEvent;
    }

    public interface OnClickEvent {
        void onClick(Event event);
    }

    /**
     * 点击事件
     *
     * @param ctx
     */
    public static void onClick(Context ctx, String event) {
        HashMap<String, String> map = getInstallMap(ctx);
        MobclickAgent.onEvent(ctx, event, map);
        Event events = (Event) SpUtils.getData(ctx,event, new Event(event,null, 0));
        events.count++;
//        SpUtils.putData(ctx, event, events);
        if(needUploadKey.contains(event)) {
            if(onClickEvent != null) {
                onClickEvent.onClick(events);
            }
        }
    }

    public static class Event {
        public String event;
        public String phone;
        public int count;

        public Event(String event, String phone, int count) {
            this.event = event;
            this.phone = phone;
            this.count = count;
        }
    }

    /**
     * 首次安装
     *
     * @param ctx
     */
    public static void toInstallClick(Context ctx) {
        onClick(ctx,"install");
        Event events = (Event) SpUtils.getData(ctx,"install", new Event("install",null, 0));
        events.count++;
//        SpUtils.putData(ctx, "install", events);
        if(needUploadKey.contains("install")) {
            if(onClickEvent != null) {
                onClickEvent.onClick(events);
            }
        }
    }

    /**
     * 登录
     *
     * @param ctx
     * @param phone
     */
    public static void toLoginClick(Context ctx, String phone) {
        HashMap<String, String> map = getInstallMap(ctx);
        map.put(PHONE, phone);
        MobclickAgent.onEvent(ctx, "login_click", map);
        Event events = (Event) SpUtils.getData(ctx,"login_click", new Event("login_click",phone, 0));
        events.count++;
//        SpUtils.putData(ctx, "login_click", events);
        if(needUploadKey.contains("login_click")) {
            if(onClickEvent != null) {
                onClickEvent.onClick(events);
            }
        }
    }

    /**
     * 登录
     *
     * @param ctx
     */
    public static void toRegisterClick(Context ctx) {
        onClick(ctx,"register_click");
    }

    /**
     * 退出
     *
     * @param ctx
     * @param userId
     */
    public static void toLogoutClick(Context ctx, String userId) {
//        HashMap<String, String> map = getInstallMap(ctx);
//        map.put(USERID, userId);
//        MobclickAgent.onEvent(ctx, "logout", map);
    }

    /**
     * 充值
     *
     * @param ctx
     * @param userId
     * @param goodsId
     * @param goodsName
     * @param price
     * @param payway
     */
    public static void toRechargeClick(Context ctx, String userId, String phone,
                                       String goodsId, String goodsName, int price, String payway) {
//        HashMap<String, String> map = new HashMap<String, String>();
//        map.put(USERID, userId);
//        map.put(PHONE, phone);
//        map.put(GOODSID, goodsId);
//        map.put(GOODSNAME, goodsName);
//        map.put(PRICE, String.valueOf(price));
//        map.put(PAYWAY, payway);
//        MobclickAgent.onEvent(ctx, "recharge", map);
    }

    /**
     * 扫码app支付
     *
     * @param ctx
     * @param userId
     * @param phone
     * @param shopId
     * @param shopName
     * @param price
     * @param payway
     */
    public static void toSweepPaymentClick(Context ctx, String userId, String phone,
                                           String shopId, String shopName, int price, String payway) {
//        HashMap<String, String> map = new HashMap<String, String>();
//        map.put(USERID, userId);
//        map.put(PHONE, phone);
//        map.put(SHOPID, shopId);
//        map.put(SHOPNAME, shopName);
//        map.put(PRICE, String.valueOf(price));
//        map.put(PAYWAY, payway);
//        MobclickAgent.onEvent(ctx, "sweeppayment", map);
    }

    public static HashMap<String, String> getInstallMap(Context ctx) {
        HashMap<String, String> map = new HashMap<>();
        map.put(PHONEMODEL, DeviceUtil.getDeviceName());
        map.put(DEVICEID, DeviceUtil.getDeviceId(ctx));
        map.put(IMSI, DeviceUtil.getDeviceIMSI(ctx));
        map.put(MAC, DeviceUtil.getWifiMacAddress(ctx));
        return map;
    }

    /**
     * App使用时长
     * @param context
     */
    public static void onResume(Context context){
        MobclickAgent.onResume(context);
    }

    /**
     * App使用时长
     * @param context
     */
    public static void onPause(Context context){
        MobclickAgent.onPause(context);
    }
}
