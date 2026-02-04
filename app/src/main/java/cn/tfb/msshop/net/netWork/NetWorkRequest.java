package cn.tfb.msshop.net.netWork;

import android.content.Context;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.module.login.entity.LoginEntity;
import cn.tfb.msshop.net.listener.IResponseListener;
import cn.tfb.msshop.net.listener.IResponseListenerNew;
import cn.tfb.msshop.net.subscriber.JavaRequestSubscriber;
import cn.tfb.msshop.net.subscriber.RequestSubscriber;
import cn.tfb.msshop.net.subscriber.RequestSubscriberNew;
import cn.tfb.msshop.util.LoginHelper;
import cn.tfb.msshop.widget.entity.CodeAreaEntity;
import cn.tfb.msshop.widget.entity.FourLevelEntity;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.RequestBody;

/**
 * by y on 2016/5/6.
 */
public class NetWorkRequest {

    public static void login(Context context, String userName, String textPasswd, boolean isShowDialog, IResponseListenerNew<LoginEntity> listener) {
        Map<String, Object> params = new HashMap<>();
        params.put("userName", userName);
        params.put("textPasswd", textPasswd);
        params.put("systemName", "dgmall");
        params.put("systemType", "APP");
        Network.getTngouApi().login(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriberNew<>(context, isShowDialog, listener));
    }

    public static void smsLogin(Context context, String phone, String code, IResponseListenerNew<LoginEntity> listener) {
        Map<String, Object> params = new HashMap<>();
        params.put("phone", phone);
        params.put("code", code);
        params.put("channel", "dgmall");
        params.put("systemName", "dgmall");
        params.put("systemType", "APP");
        Network.getTngouApi().smsLogin(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriberNew<>(context, listener));
    }

    public static void getLoginSmsCode(Context context, String phone, IResponseListenerNew listener) {
        Map<String, Object> params = new HashMap<>();
        params.put("phone", phone);
        params.put("channel", "dgmall");
        Network.getTngouApi().getLoginSmsCode(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriberNew(context, listener));
    }

    public static void logout(Context context, IResponseListener listener) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", LoginHelper.getLoginEntity().getUserId());
        params.put("systemName", "dgmall");
        params.put("systemType", "APP");
        Network.getTngouApi().logout(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriber(context, true, listener));
    }


    public static void register(Context context, Map params, IResponseListener listener) {
        Network.getTngouApi().register(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriber(context, true, listener));
    }

    /**
     * 2.12.2用户选择其他配送地址
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getProvince(Context context, Map params, IResponseListener<LinkedList<FourLevelEntity>> listener) {
        OrderNetwork.getTngouApi().getProvince(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 2.12.1获取下级地址
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getCodeArea(Context context, Map params, IResponseListener<LinkedList<CodeAreaEntity>> listener) {
        OrderNetwork.getTngouApi().getCodeArea(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }

    /**
     * V4.8.0 添加设置家乡地址
     *
     * @param context
     * @param listener
     */
    public static void setHomeAddress(Context context, double lng, double lat, String prov, String provId, String city, String cityId, String area, String areaId, String town, String townId, String address
            , IResponseListener listener) {
        Map params = new HashMap();
        params.put("userId", LoginHelper.getLoginEntity().getUserId());
        params.put("longitude", lng);
        params.put("latitude", lat);
        params.put("province", prov);
        params.put("provinceId", provId);
        params.put("city", city);
        params.put("cityId", cityId);
        params.put("town", town);
        params.put("townId", townId);
        params.put("area", area);
        params.put("areaId", areaId);
        params.put("address", address);
        OrderNetwork.getTngouApi().setHomeAddress(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * V4.8.0 事件日志统计
     *
     * @param context
     */
    public static void statisticsEventUrl(Context context, String eventId, String label, String counter, IResponseListener listener) {
        Map params = new HashMap();
        params.put("eventId", eventId);
        params.put("label", label);
        params.put("counter", counter);
        params.put("authorId", LoginHelper.getLoginEntity().getUserId());
        OrderNetwork.getTngouApi().statisticsEventUrl(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * V4.8.0 事件日志统计
     *
     * @param context
     */
    public static void setDetailTimeUrl(Context context, String mproId, String mskuId, String time, IResponseListener listener) {
        Map params = new HashMap();
        params.put("mproId", mproId);
        params.put("mskuId", mskuId);
        params.put("userName", LoginHelper.getLoginEntity().getUserName());
        params.put("time", time);
        OrderNetwork.getTngouApi().setDetailTimeUrl(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * V4.8.0 事件日志统计
     *
     * @param context
     */
    public static void setShareLogUrl(Context context, String mproId, String mskuId, int channels, IResponseListener listener) {
        Map params = new HashMap();
        params.put("mproId", mproId);
        params.put("mskuId", mskuId);
        params.put("userName", LoginHelper.getLoginEntity().getUserName());
        params.put("channels", channels);
        OrderNetwork.getTngouApi().setShareLogUrl(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }



    /**
     * 视频管理——发布视频(yjk)
     *
     * @param context
     */
    public static void videoPublish(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().videoPublish(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }


    /**
     * 视频管理——判断是不是黑名单和是否设置了家乡地址(yjk)
     *
     * @param context
     */
    public static void addVideoLike(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().addVideoLike(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 腾讯云签名生成(wjq)
     *
     * @param context
     */
    public static void createSignature(Context context, Map params, IResponseListener<String> listener) {
        OrderNetwork.getTngouApi().createSignature(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }


    /**
     * 评论管理——添加评论(yjk)
     *
     * @param context
     */
    public static void addVideoComment(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().addVideoComment(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 评论管理——评论点赞(yjk)
     *
     * @param context
     */
    public static void videoCommentLike(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().videoCommentLike(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 视频——搜索提示(xjl)
     *
     * @param context
     */
    public static void getCompletionSuggest(Context context, Map params, IResponseListener<List<String>> listener) {
        OrderNetwork.getTngouApi().getCompletionSuggest(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }


    /**
     * 视频——删除(xjl)
     *
     * @param context
     */
    public static void videoDelete(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().videoDelete(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }


    /**
     * 视频管理——分享后调用(yjk)
     *
     * @param context
     */
    public static void videoShareStatistics(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().videoShareStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频管理——点击视频详情调用(yjk)
     *
     * @param context
     */
    public static void videoDetailStatistics(Context context, Map params, IResponseListener listener) {
        OrderNetwork.getTngouApi().videoDetailStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    public static RequestBody getRequestBody(Map<String, Object> map) {
        Gson gson = new Gson();
        String strEnitity = gson.toJson(map);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8"), strEnitity);
        return body;
    }

}
