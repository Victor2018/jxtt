package cn.tfb.msshop.ttlibrary.net.netWork;

import android.content.Context;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.util.Log;

import com.amap.api.location.AMapLocation;
import com.google.gson.Gson;

import java.io.File;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.ScorerInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.TTPerfectUserResultBean;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTRankImageBean;
import cn.tfb.msshop.ttlibrary.entity.TTReceiveCouponBean;
import cn.tfb.msshop.ttlibrary.entity.TTScorerData;
import cn.tfb.msshop.ttlibrary.entity.TTShopLabelInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.entity.TTSystemConfig;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.TTMyData;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserSmartCardInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVoiceListEntity;
import cn.tfb.msshop.ttlibrary.entity.TXUGCKeyInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.UserPersonalInfoData;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.CheckResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IBeanResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.subscriber.BeanRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.CheckRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.net.subscriber.IdRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.JavaRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.MyRequestSubscriber;
import cn.tfb.msshop.ttlibrary.net.subscriber.RequestSubscriber;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressBean;
import cn.tfb.msshop.ttlibrary.widget.entity.CodeAreaEntity;
import cn.tfb.msshop.ttlibrary.widget.entity.FourLevelEntity;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * by y on 2016/5/6.
 */
public class NetWorkRequest {


    public static void findAccountInfo(Context context, boolean isShowDialog, IResponseListener<UserPersonalInfoData> listener) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", TTConfig.getUserId());
        params.put("userType", "damall");
        Network.getTngouApi().findAccountInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new RequestSubscriber<>(context, isShowDialog, listener));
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
     * 获取省市县
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getAddressList(Context context, Map params, IResponseListener<List<AddressBean>> listener) {
        TTNetWork.getTngouApi().getAddressList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }


    /**
     * V4.8.0 添加设置家乡地址
     *
     * @param context
     * @param listener
     */
    public static void setHomeAddress(Context context, double lng, double lat, String prov, String provId, String city, String cityId, String area, String areaId, String town, String townId, String address,
                                      String gps_longtude, String gps_latitude, IResponseListener listener) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("loginToken", TTConfig.getUserLoginToken());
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
        if (gps_longtude != null && !TextUtils.isEmpty(gps_longtude)) {
            params.put("gps_longitude", gps_longtude);
        }
        if (gps_latitude != null && !TextUtils.isEmpty(gps_latitude)) {
            params.put("gps_latitude", gps_latitude);
        }
        TTNetWork.getTngouApi().setHomeAddress(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * V4.8.0 获取家乡地址
     *
     * @param context
     */
    public static void getHomeAddress(Context context, boolean isShow, IResponseListener<AddressInfo> listener) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        TTNetWork.getTngouApi().getHomeAddress(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, isShow, listener));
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
        params.put("authorId", TTConfig.getUserId());
        OrderNetwork.getTngouApi().statisticsEventUrl(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }


    /**
     * 附近头条视频列表
     *
     * @param context
     */
    public static void getNearbyHeadlineVideoList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getNearbyHeadlineVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 家乡头条视频列表
     *
     * @param context
     */
    public static void getHeadlineVideoList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getHeadlineVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 获取本镇或本县视频列表
     *
     * @param context
     * @param params
     * @param type
     * @param listener
     */
    public static void getTownVideoList(Context context, Map params, int type, IdResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getHeadlineVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, type, listener));
    }

    /**
     * 我的头条视频
     *
     * @param context
     */
    public static void getMySearchList(Context context, Map params, boolean showDialog, boolean isMore, IMyResponseListener<MineVideoEntity> listener) {
        TTNetWork.getTngouApi().getMySearchList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, showDialog, isMore, listener));
    }

    /**
     * 我的头条数据
     */
    public static void getMyTTData(Context context, Map params, IMyResponseListener<TTMyData> listener) {
        TTNetWork.getTngouApi().getMyTTData(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, listener));
    }


    /**
     * 视频管理——发布视频(yjk)
     *
     * @param context
     */
    public static void videoPublish(Context context, Map params, TXUGCPublishTypeDef.TXPublishParam param, IBeanResponseListener<Integer, TXUGCPublishTypeDef.TXPublishParam> listener) {
        TTNetWork.getTngouApi().videoPublish(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new BeanRequestSubscriber<Integer, TXUGCPublishTypeDef.TXPublishParam>(context, param, listener));
    }

    /**
     * 送礼说 发布
     *
     * @param context
     */
    public static void rmsPublish(Context context, Map params, TXUGCPublishTypeDef.TXPublishParam param, IBeanResponseListener<Integer, TXUGCPublishTypeDef.TXPublishParam> listener) {
        TTNetWork.getTngouApi().rmsPublish(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new BeanRequestSubscriber<Integer, TXUGCPublishTypeDef.TXPublishParam>(context, param, listener));
    }


    /**
     * 视频管理——判断是不是黑名单和是否设置了家乡地址(yjk)
     *
     * @param context
     */
    public static void checkBlacklist(Context context, Map params, boolean isShow, IResponseListener<TTUserAccount> listener) {
        if (LocationUtil.getInstance().getLocation() != null) {
            params.put("latitude", LocationUtil.getInstance().getLocation().getLatitude());
            params.put("longitude", LocationUtil.getInstance().getLocation().getLongitude());
            params.put("city", LocationUtil.getInstance().getLocation().getCity());
        }
        TTNetWork.getTngouApi().checkBlacklist(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, isShow, listener));
    }

    /**
     * 检查是否有发布权限
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void checkSubmitPermission(Context context, Map params, IResponseListener<Integer> listener) {
        TTNetWork.getTngouApi().checkSubmitPermission(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, listener));
    }


    /**
     * 视频管理——点赞
     *
     * @param context
     */
    public static void addVideoLike(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().addVideoLike(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 视频管理——点赞(yjk)
     *
     * @param context
     */
    public static void setVideoLike(Context context, Map params, int position, IdResponseListener listener) {
        TTNetWork.getTngouApi().addVideoLike(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, position, listener));
    }


    /**
     * 腾讯云签名生成(wjq)
     *
     * @param context
     */
    public static void createSignature(Context context, Map params, IResponseListener<String> listener) {
        TTNetWork.getTngouApi().createSignature(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 评论管理——评论列表(yjk)
     */
    public static void getVideoCommentList(Map params, MyRequestSubscriber<ListEntity<VideoCommentEntity>> listener) {
        TTNetWork.getTngouApi().getVideoCommentList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(listener);
    }

    /**
     * 评论管理——添加评论(yjk)
     *
     * @param context
     */
    public static void addVideoComment(Context context, Map params, IResponseListener<VideoCommentEntity> listener) {
        TTNetWork.getTngouApi().addVideoComment(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, listener));
    }

    /**
     * 评论管理——回复评论
     */
    public static void addVideoCommentReply(Context context, Map params, IResponseListener<VideoReplyEntity> listener) {
        TTNetWork.getTngouApi().addReply(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, listener));
    }

    /**
     * 评论管理——评论点赞(yjk)
     *
     * @param context
     */
    public static void videoCommentLike(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().videoCommentLike(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 评论管理——回复评论
     */
    public static void addVideoCommentReplyLike(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().likeReply(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 评论管理——获取某条评论下更多回复
     */
    public static void getMoreReplyList(Context context, Map params, IResponseListener<ListEntity<VideoReplyEntity>> listener) {
        TTNetWork.getTngouApi().getMoreReplyList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 视频管理——视频分享信息(yjk)
     *
     * @param context
     */
    public static void getVideoShareInfo(Context context, Map params, IResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getVideoShareInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }


    /**
     * 视频管理——视频分享信息(yjk)
     *
     * @param context
     */
    public static void getShareInfo(Context context, Map params, int postion, IdResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getVideoShareInfo(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, postion, listener));
    }

    /**
     * 视频管理——视频分享信息——微信(yjk)
     *
     * @param context
     */
    public static void getShareInfoWx(Context context, Map params, int postion, IdResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getVideoShareInfoWX(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, postion, listener));
    }


    /**
     * 视频——搜索提示(xjl)
     *
     * @param context
     */
    public static void getCompletionSuggest(Context context, Map params, IResponseListener<List<String>> listener) {
        TTNetWork.getTngouApi().getCompletionSuggest(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频——搜索头条(xjl)
     *
     * @param context
     */
    public static void getSearchList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getSearchList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 视频——删除(xjl)
     *
     * @param context
     */
    public static void videoDelete(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().videoDelete(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, listener));
    }

    /**
     * 音乐管理——音乐列表(yjk)
     *
     * @param context
     */
    public static void getMusicList(Context context, Map params, boolean isMore, IMyResponseListener<List<MusicEntity>> listener) {
        TTNetWork.getTngouApi().getMusicList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 视频管理——分享后调用(yjk)
     *
     * @param context
     */
    public static void videoShareStatistics(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().videoShareStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频管理——分享后调用(yjk)
     *
     * @param context
     */
    public static void videoShare(Context context, Map params, int position, IdResponseListener listener) {
        TTNetWork.getTngouApi().videoShareStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, position, listener));
    }


    /**
     * 视频管理——点击视频详情调用(yjk)
     *
     * @param context
     */
    public static void videoDetailStatistics(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().videoDetailStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频管理——点击视频详情调用(yjk)
     *
     * @param context
     */
    public static void getVideoDetail(Context context, Map params, int position, IdResponseListener<TTVideoInfo> listener) {
        TTNetWork.getTngouApi().videoDetailStatistics(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, position, listener));
    }

    /**
     * 获取记录员列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getStationList(Context context, Map params, boolean isShow, IResponseListener<List<ScorerInfo>> listener) {
        TTNetWork.getTngouApi().getRegisterList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, isShow, listener));
    }

    /**
     * 同意协议
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void readAgreement(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().readAgreement(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 记录员管理-根据手机号码获取信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getUserForPhone(Context context, Map params, IResponseListener<TTScorerData> listener) {
        TTNetWork.getTngouApi().getUserForMobile(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }


    /**
     * 站长管理-添加站长
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void setStation(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().setStation(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 站长管理-添加记录员
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void setRegistrar(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().setRegister(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 获取是否存在站长
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHasStation(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().getHasStation(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 使用背景音乐
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void useMusic(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().useMusice(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 删除纪录员
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void delRegistrar(Context context, Map params, int id, IdResponseListener listener) {
        TTNetWork.getTngouApi().delRegistrar(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, id, listener));
    }

    /**
     * 视频举报
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void videoReport(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().videoReport(getPointRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 视频保存到本地
     *
     * @param context
     * @param map
     * @param listener
     */
    public static void videoSave(Context context, Map map, IResponseListener listener) {
        TTNetWork.getTngouApi().videoSave(getPointRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频不感兴趣
     *
     * @param context
     * @param map
     * @param listener
     */
    public static void videoNoInterest(Context context, Map map, IResponseListener listener) {
        TTNetWork.getTngouApi().videoNoInterest(getPointRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 视频观看时长
     *
     * @param context
     * @param map
     * @param listener
     */
    public static void videoLookTime(Context context, Map map, IResponseListener listener) {
        TTNetWork.getTngouApi().videoLookLongTime(getPointRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 进店
     *
     * @param context
     * @param map
     * @param listener
     */
    public static void goShop(Context context, Map map, IResponseListener listener) {
        TTNetWork.getTngouApi().intoTheShop(getPointRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }


    public static RequestBody getMRequestBody(Map<String, Object> map, Map<String, Object> mMap) {
        if (mMap == null) mMap = new HashMap<>();
        map.put("BuriedPointParamter", getPoint(mMap));
        Gson gson = new Gson();
        String strEnitity = gson.toJson(map);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8"), strEnitity);
        return body;
    }

    public static RequestBody getRequestBody(Map<String, Object> map) {
        Gson gson = new Gson();
        String strEnitity = gson.toJson(map);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8"), strEnitity);
        return body;
    }

    public static String getPoint(Map<String, Object> map) {
        if (map == null) return "";
        map.put("UUID", SharePreferenceManager.getInstance().getUUID());
        map.put("Brand", DeviceUtils.getPhoneBrand() + " " + DeviceUtils.getPhoneModel());
        map.put("OS", "Android");
        map.put("OS_version", DeviceUtils.getSysVersion());
        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();
        if (aMapLocation != null) {
            map.put("longitude_mac", aMapLocation != null ? aMapLocation.getLongitude() + "" : "");
            map.put("latitude_mac", aMapLocation != null ? aMapLocation.getLatitude() + "" : "");
            if (!TextUtils.isEmpty(aMapLocation.getAdCode()) && aMapLocation.getAdCode().length() >= 6) {
                map.put("GPS_province", aMapLocation.getAdCode().substring(0, 2));
                map.put("GPS_city", aMapLocation.getAdCode().substring(0, 4));
                map.put("GPS_area", aMapLocation.getAdCode().length() > 6 ? aMapLocation.getAdCode().substring(0, 6) : aMapLocation.getAdCode());
            }
        }
        Gson gson = new Gson();
        return gson.toJson(map);
    }


    public static RequestBody getPointRequestBody(Map<String, Object> map) {
//        map.put("")
        AMapLocation location = (AMapLocation) map.get("location");
        if (location != null) {
            if (!TextUtils.isEmpty(location.getAdCode()) && location.getAdCode().length() >= 6) {
                map.put("province_mac_id", location.getAdCode().substring(0, 2));
                map.put("city_mac_id", location.getAdCode().substring(0, 4));
                map.put("area_mac_id", location.getAdCode().length() > 6 ? location.getAdCode().substring(0, 6) : location.getAdCode());
            }
            map.put("province_mac", location.getProvince());
            map.put("city_mac", location.getCity());
            map.put("area_mac", location.getDistrict());
            map.put("longitude_mac", location.getLongitude());
            map.put("latitude_mac", location.getLatitude());
        }
        map.remove("location");
        map.put("imei_meid_uuid", DeviceUtils.getUDID(TTConfig.getApplication()));
        map.put("user_number", TTConfig.getUserName());
        map.put("user_type", TTConfig.hasLogin() ? 1 : 0);
        map.put("user_head_portrait", TTConfig.getUserHeadPic());

        Gson gson = new Gson();
        String strEnitity = gson.toJson(map);
        RequestBody body = RequestBody.create(okhttp3.MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8"), strEnitity);
        return body;
    }


    /**
     * 创建话题
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void addTopic(Context context, Map params, IResponseListener<Integer> listener) {
        TTNetWork.getTngouApi().addTopic(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }

    /**
     * 搜索话题列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchTopicList(Context context, Map params, boolean isMore, IMyResponseListener<List<TopicInfo>> listener) {
        TTNetWork.getTngouApi().searchTopicList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }


    /**
     * 全部话题列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void topicAllList(Context context, Map params, boolean isMore, IMyResponseListener<List<TopicInfo>> listener) {
        TTNetWork.getTngouApi().topicAllList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 单个话题视频列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void topicList(Context context, Map params, boolean isMore, IMyResponseListener<TopicInfo> listener) {
        TTNetWork.getTngouApi().topicList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 获取首页头部县镇视频集合页信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHomeTownCount(Context context, Map params, IResponseListener<List<HomeTownCountBean>> listener) {
        TTNetWork.getTngouApi().homeTownCount(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }


    /**
     * 家乡话题排行榜列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void rankingList(Context context, Map params, boolean isMore, IMyResponseListener<RankingInfo> listener) {
        TTNetWork.getTngouApi().rankingList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, isMore, listener));
    }

    /**
     * 家乡我的话题排行榜列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void rankingListMy(Context context, Map params, boolean isMore, IMyResponseListener<RankingInfo> listener) {
        TTNetWork.getTngouApi().rankingListMy(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, isMore, listener));
    }

    /**
     * 话题分享——微信(yjk)
     *
     * @param context
     */
    public static void getTopicShareInfoWX(Context context, Map params, IdResponseListener<TopicShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getTopicShareInfoWX(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, listener));
    }

    /**
     * 话题分享——其他(yjk)
     *
     * @param context
     */
    public static void getTopicShareInfoOther(Context context, Map params, IdResponseListener<TopicShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getTopicShareInfoOther(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, listener));
    }

    /**
     * 视频播放——复制视频地址
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void copyVideoUrl(Context context, Map params, IResponseListener<CopyVideoInfo> listener) {
        TTNetWork.getTngouApi().copyVideoUrl(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }

    /**
     * 关注用户
     */
    public static void attentionUser(Context context, Map params, int id, IdResponseListener<Integer> listener) {
        TTNetWork.getTngouApi().attentionUser(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, id, listener));
    }

    /**
     * 取消关注用户
     */
    public static void attentionCancelUser(Context context, Map params, int id, IdResponseListener listener) {
        TTNetWork.getTngouApi().attentionCancelUser(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, id, listener));
    }

    /**
     * 搜索列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchList(Context context, Map params, boolean isMore, IMyResponseListener<SearchInfo> listener) {
        TTNetWork.getTngouApi().searchList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 搜索列表2.3.0
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchList2(Context context, Map params, boolean isMore, IMyResponseListener<SearchInfo> listener) {
        TTNetWork.getTngouApi().searchList2(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, isMore, listener));
    }

    /**
     * 搜索列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchHotList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<SearchHotInfo>> listener) {
        TTNetWork.getTngouApi().searchHotList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 搜索結果返回列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchReulstList(Context context, Map params, boolean isMore, IMyResponseListener<SearchReusltInfo> listener) {
        TTNetWork.getTngouApi().searchReusltList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 搜索結果返回列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void searchReulstList2(Context context, Map params, boolean isMore, boolean isShowLoading, IMyResponseListener<SearchInfo> listener) {
        TTNetWork.getTngouApi().searchReusltList2(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, isShowLoading, isMore, listener));
    }

    /**
     * 榜单详情页----榜单视频列表
     *
     * @param context
     * @param params
     * @param isMore
     * @param listener
     */
    public static void getLeaderBoardList(Context context, Map params, boolean isMore, IMyResponseListener<TopicVideoInfo> listener) {
        TTNetWork.getTngouApi().getLeaderboardList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }


    /**
     * 榜单详情页----我的视频列表
     *
     * @param context
     * @param params
     * @param isMore
     * @param listener
     */
    public static void getMLeaderBoardList(Context context, Map params, boolean isMore, IMyResponseListener<TopicVideoInfo> listener) {
        TTNetWork.getTngouApi().getMyLeaderboardList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 获取广播图
     */
    public static void getAdv(Context context, Map params, int position, IdResponseListener<List<AdvInfo>> listener) {
        TTNetWork.getTngouApi().getAdv(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, false, position, listener));
    }

    /**
     * 根据地址获取视频
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void mapVideoList(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getMapVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, isLoading, isMore, listener));
    }

    /**
     * 根据地址获取圖文
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void mapImgList(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<MyImagesData> listener) {
        TTNetWork.getTngouApi().getMapImgList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, isLoading, isMore, listener));
    }


    /**
     * 最新家乡人加入展示头部轮播滚动展示最近3天最新注册用户
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void nearestRegister(Context context, Map params, IMyResponseListener<List<RegisterUserInfo>> listener) {
        TTNetWork.getTngouApi().getNearestRegisterList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, false, listener));
    }

    /**
     * 核对通信录手机号码是否已注册状态返回
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void checkPhoneState(Context context, RequestBody params, IMyResponseListener<List<TTContactsInfo>> listener) {
        TTNetWork.getTngouApi().getCheckPhoneState(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, false, listener));
    }

    /**
     * 微信分享邀约
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void shareWechatInvite(Context context, Map params, int shareType, IdResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().postShareWechatInvite(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, shareType, listener));
    }

    /**
     * 微信分享地区视频
     *
     * @param context
     */
    public static void mapVideoShareWechat(Context context, Map params, IdResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getMapShareVideoWeachat(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, listener));
    }

    /**
     * 其他分享地区视频
     *
     * @param context
     */
    public static void mapVideoShareOther(Context context, Map params, IdResponseListener<VideoShareInfoEntity> listener) {
        TTNetWork.getTngouApi().getMapShareVideoOther(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, listener));
    }

    /**
     * 获取家乡最近登陆的三个用户信息/获取家乡圈总人数
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHomeTownLatelyUserList(Context context, Map params, IResponseListener<HometownCircleData> listener) {
        TTNetWork.getTngouApi().getHomeTownLatelyUserList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 获取用户邀请函信息
     *
     * @param context
     * @param listener
     */
    public static void getUserInviteInfo(Context context, IResponseListener<InvitationInfo> listener) {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        TTNetWork.getTngouApi().getUserInviteInfo(getRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }

    /**
     * 获取通讯录邀请文案
     *
     * @param context
     * @param listener
     */
    public static void getUserSmsInviteData(Context context, String phone, String giftIdKey, boolean isShow, boolean doNext, IMyResponseListener<SmsInviteInfo> listener) {
        Map map = new HashMap();
        if (!TextUtils.isEmpty(giftIdKey)) {
            map.put("giftIdKey", giftIdKey);
        }
        map.put("userId", TTConfig.getUserId());
        map.put("phone", phone);
        TTNetWork.getTngouApi().getUserInviteSmsData(getRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, isShow, doNext, listener));
    }

    /**
     * 视频去水印
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void postVideoDeleteWatermark(Context context, Map params, IMyResponseListener<VideoLibInfo> listener) {
        TTNetWork.getTngouApi().postDeleteVideoWatermark(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, false, listener));
    }

    /**
     * 视频库tab列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void postVideoLibList(Context context, Map params, IMyResponseListener<VideoLibListInfo> listener) {
        TTNetWork.getTngouApi().postVideoLibList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, false, listener));
    }

    /**
     * 视频库根据tab查列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void postVideoLibTabList(Context context, Map params, boolean isMore, IMyResponseListener<VideoLibListInfo> listener) {
        TTNetWork.getTngouApi().postVideoLibTagList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, isMore, listener));
    }

    /**
     * 添加语音评论
     *
     * @param context
     * @param params
     * @param position
     * @param listener
     */
    public static void addVoiceComment(Context context, Map params, int position, IdResponseListener listener) {
        TTNetWork.getTngouApi().addVoiceComment(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, position, listener));
    }

    /**
     * 获取语音评论列表
     *
     * @param context
     * @param params
     * @param position
     * @param listener
     */
    public static void getVoiceList(Context context, Map params, int position, IdResponseListener<TTVoiceListEntity> listener) {
        TTNetWork.getTngouApi().getVoiceList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, false, position, listener));
    }

    /**
     * 获取推荐视频列表  V1.8
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHotVideoList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getHotVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 获取推荐视频播放列表 V1.8
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHotVideoListPlay(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getHotVideoListPlay(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, listener));
    }

    /**
     * 获取同样分享数据
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getCommonShare(Context context, Map params, IResponseListener<TopicShareInfoEntity> listener) {

        TTNetWork.getTngouApi().getCommonShareApi(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 获取用户升级信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getUserLevelUpdateInfo(Context context, Map params, IResponseListener<TTUserLevelUpdateInfo> listener) {
        TTNetWork.getTngouApi().getUserLevelUpdateInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 上报用户通过等级引导
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void pushUserLevelGuide(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().pushUserLevelGuide(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 获取腾讯短视频SDK Key
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getTXUGCKey(Context context, Map params, boolean isStart, IMyResponseListener<TXUGCKeyInfo> listener) {
        TTNetWork.getTngouApi().getTxUGCKey(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isStart, listener));
    }

    /**
     * 音乐库 推荐
     *
     * @param context
     */
    public static void getBgmRecommendList(Context context, Map params, boolean isMore, IMyResponseListener<List<MusicEntity>> listener) {
        TTNetWork.getTngouApi().getBgmRecommendList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 音乐库 推荐
     *
     * @param context
     */
    public static void getBgmList(Context context, Map params, boolean isMore, IMyResponseListener<MusicRootEntity> listener) {
        TTNetWork.getTngouApi().getBgmList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, isMore, listener));
    }

    /**
     * 音乐库 stSts:榜单状态：-1：不属于榜单1：热歌榜2：飙升榜，3：新歌榜 4，收藏
     *
     * @param context
     */
    public static void getBgmTabList(Context context, Map params, boolean isMore, boolean isLoading,IMyResponseListener<List<MusicEntity>> listener) {
        TTNetWork.getTngouApi().getBgmTabList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, isLoading, isMore, listener));
    }

    /**
     * 音乐库 搜索
     *
     * @param context
     */
    public static void getBgmSearchList(Context context, Map params, boolean isMore, IMyResponseListener<List<MusicEntity>> listener) {
        TTNetWork.getTngouApi().getBgmSearchList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, isMore, listener));
    }

    /**
     * 音乐库 收藏
     *
     * @param context
     */
    public static void getSearchFavorites(Context context, Map params, boolean isMore, IMyResponseListener<MusicEntity> listener) {
        TTNetWork.getTngouApi().getSearchFavorites(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, isMore, listener));
    }


    /**
     * 获取首页推荐视频列表  V1.8++
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getRecommendVideoList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTVideoInfo>> listener) {
        TTNetWork.getTngouApi().getRecommendVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 获取系统配置  V1.8.2
     *
     * @param context
     * @param listener
     */
    public static void getTTSystemConfig(Context context, IResponseListener<TTSystemConfig> listener) {
        TTNetWork.getTngouApi().getTTSystemConfig()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 获取錄音時图片列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getVoiceImageList(Context context, Map params, IMyResponseListener<List<RecordingImgeEntity>> listener) {
        TTNetWork.getTngouApi().getVoiceImageList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, false, listener));
    }

    /**
     * 获取送禮說 語音和視頻數量
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getGiftGivingTabCount(Context context, Map params, IMyResponseListener<GiftGivingTabCountEntity> listener) {
        TTNetWork.getTngouApi().getGiftGivingTabCount(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, false, listener));
    }

    /**
     * 获取送禮說 語音和視頻列表
     *
     * @param context
     */
    public static void getGiftGivingTabList(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<List<GiftGivingTabListEntity>> listener) {
        TTNetWork.getTngouApi().getGiftGivingTabList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, isLoading, isMore, listener));
    }

    /**
     * 获取錄音時图片列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getGiftGivingDelete(Context context, Map params, int position, IdResponseListener listener) {
        TTNetWork.getTngouApi().getGiftGivingDelete(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, position, listener));
    }


    /**
     * 用户打开、退出广场
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void userLoginSquare(Context context, Map params, Map<String, Object> pointMap, IResponseListener listener) {
        TTNetWork.getTngouApi().userLoginSquare(getMRequestBody(params, pointMap))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 获取未领取礼包集合
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getUnclaimedGiftList(Context context, Map params, JavaRequestSubscriber<List<UnclaimedGiftInfo>> listener) {
        TTNetWork.getTngouApi().getUnclaimedGiftList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(listener);
    }

    /**
     * 检查敏感词
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void checkVideoStringForbidWords(Context context, Map params, CheckResponseListener listener) {
        TTNetWork.getTngouApi().checkVideoStringForbidWords(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new CheckRequestSubscriber(context, true, listener));
    }

    /**
     * 获取系统配置信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void configData(Context context, Map params, boolean isShow, IResponseListener<List<SquareConfigInfo>> listener) {
        TTNetWork.getTngouApi().configData(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, isShow, listener));
    }

    /**
     * 修改用戶昵称
     *
     * @param context
     */
    public static void modifyUserNickname(Context context, Map params, IdResponseListener listener) {
        TTNetWork.getTngouApi().modifyUserNickname(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, true, listener));
    }

    /**
     * 修改用戶頭像
     *
     * @param context
     */
    public static void modifyUserHead(Context context, Map params, IdResponseListener listener) {
        TTNetWork.getTngouApi().modifyUserHead(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, listener));
    }

    /**
     * 上傳錄音
     *
     * @param context
     */
    public static void addVoice(Context context, Map params, IdResponseListener listener) {
        TTNetWork.getTngouApi().addVoice(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, listener));
    }

    /**
     * 修改錄音
     *
     * @param context
     */
    public static void updateVoice(Context context, Map params, IdResponseListener listener) {
        TTNetWork.getTngouApi().updateVoice(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, listener));
    }

    /**
     * 获取视频带货
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getVideoGoodsData(Context context, Map params, IMyResponseListener<VideoGoodsInfo> listener) {
        TTNetWork.getTngouApi().getVideoData(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, false, listener));
    }

    /**
     * 提交视频带货
     *
     * @param context
     */
    public static void getVideoGoodsDataApply(Context context, Map params, IdResponseListener listener) {
        TTNetWork.getTngouApi().getVideoDataApply(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, listener));
    }

    public static void updateUserLocation(Context context, String userId, double latitude, double longitude) {
        Map map = new HashMap();
        map.put("userId", userId);
        map.put("longitude", longitude);
        map.put("latitude", latitude);
        TTNetWork.getTngouApi().updateUserLocation(getRequestBody(map))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, new IResponseListener() {
                    @Override
                    public void onSuccess(Object o) {
                        Log.e("updateUserLocation", "更新用户地址成功");
                    }

                    @Override
                    public void onFail(String retMsg, String retCode) {
                        Log.e("updateUserLocation", "更新用户地址失败," + retMsg);
                    }
                }));
    }


    /**
     * 获取我的礼包
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getPackageProduct(Context context, Map params, boolean isMore, boolean isLoading,
                                         IMyResponseListener<GiftPackageInfo> listener) {
        TTNetWork.getTngouApi().getPackageProduct(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, isLoading, isMore, listener));
    }

    /**
     * 发布图文
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void publishPhoto(Context context, Map params, IResponseListener<Integer> listener) {
        TTNetWork.getTngouApi().publishPhoto(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 删除图文
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void delPhoto(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().delPhoto(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 图文详情
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void photoDetails(Context context, Map params, IResponseListener<TTPhotoInfo> listener) {
        TTNetWork.getTngouApi().photoDetails(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }


    /**
     * 带货---获取推荐列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getProductHotList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<ProductInfo>> listener) {
        TTNetWork.getTngouApi().getProductHotList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 带货---获取收藏列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getProductCollectList(Context context, Map params, boolean isMore, IMyResponseListener<List<ProductInfo>> listener) {
        TTNetWork.getTngouApi().getProductCollectList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 带货---获取服務列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getProductServiceist(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<ServiceInfo>> listener) {
        TTNetWork.getTngouApi().getProductServiceList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 添加视频到收藏
     */
    public static void addCollect(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().addCollect(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 从收藏中删除视频
     */
    public static void delCollect(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().delCollect(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 赚钱带货视频收藏列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getBringGoodsVideoCollect(Context context, Map params, boolean isMore, IMyResponseListener<BringGoodsVideoCollectInfo> listener) {
        TTNetWork.getTngouApi().getBringGoodsVideoCollect(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 赚钱带货视频精選視頻列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getBringGoodsVideoChoice(Context context, Map params, boolean isMore, IMyResponseListener<BringGoodsVideoCollectInfo> listener) {
        TTNetWork.getTngouApi().getBringGoodsVideoChoice(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, true, isMore, listener));
    }

    /**
     * 获取店铺标签列表
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getShopLabelList(Context context, Map params, IResponseListener<List<TTShopLabelInfo>> listener) {
        TTNetWork.getTngouApi().getShopLabelList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 保存店铺标签
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void saveShopLabel(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().saveShopLabel(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 我的視頻
     */
    public static void getMyVideoList(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<MyVideoBean> listener) {
        TTNetWork.getTngouApi().getMyVideoList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, isLoading, isMore, listener));
    }

    /**
     * 帶貨賺錢發佈
     */
    public static void goodsPublish(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().goodsPublish(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }


    /**
     * 门店赚钱页面
     */
    public static void getGoodsInfo(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<GoodsMoneyInfo> listener) {
        TTNetWork.getTngouApi().getGoodsInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, isLoading, isMore, listener));
    }

    /**
     * 廣場開獎list
     */
    public static void getShopWinningList(Context context, Map params, boolean isMore, boolean isLoading, IMyResponseListener<List<GiftPackageInfo.GiftPackageInfoItem>> listener) {
        TTNetWork.getTngouApi().getShopWinningList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, isLoading, isMore, listener));
    }

    /**
     * 获取用户名片
     */
    public static void getUserCardInfo(Context context, Map params, IResponseListener<TTUserSmartCardInfo> listener) {
        TTNetWork.getTngouApi().getUserCardInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 获取用户橱窗信息
     */
    public static void getUserShopWindowInfo(Context context, Map params, boolean isShowDialog, IResponseListener<TTShopWindowInfo> listener) {
        TTNetWork.getTngouApi().getShopWindowInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, isShowDialog, listener));
    }

    /**
     * 获取橱窗商品列表
     */
    public static void getUserShopWindowProductList(Context context, Map params, boolean isMore, IMyResponseListener<ListEntity<TTShopWindowProductInfo>> listener) {
        TTNetWork.getTngouApi().getShopWindowProductList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 修改橱窗名
     */
    public static void modifyShopWindowName(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().modifyShopWindowName(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 橱窗添加商品
     */
    public static void shopWindowAddProduct(Context context, Map params, IResponseListener<Integer> listener) {
        TTNetWork.getTngouApi().shopWindowAddProduct(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }


    /**
     * 橱窗删除商品
     */
    public static void shopWindowDelProduct(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().shopWindowDelProduct(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }

    /**
     * 家乡圈动态
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getHomeTownDynamicList(Context context, Map params, boolean isMore, IMyResponseListener<List<TTTownDynamicInfo>> listener) {
        TTNetWork.getTngouApi().getHomeTownDynamicList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber<>(context, false, isMore, listener));
    }

    /**
     * 获取指定用户是否可展示在广场中，有值：可展示在广场，无值不可展示 在广场（点击用户搜索结果时调用
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void findUserInSquare(Context context, Map params, IMyResponseListener<List<SearchUserResultInfo>> listener) {
        TTNetWork.getTngouApi().findUserInSquare(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, listener));
    }


    /**
     * 个人主页渠道点设置
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void updateChannelShopSetting(Context context, Map params, IResponseListener listener) {
        TTNetWork.getTngouApi().updateChannelShopSetting(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, true, listener));
    }


    /**
     * 获取镇信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getTownData(Context context, Map params, IResponseListener<TTTownInfo> listener) {
        TTNetWork.getTngouApi().getTownData(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 随机显示平台未领取完、未过期的三个拼团礼包
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getPinTuanGiftList(Context context, Map params, IMyResponseListener<List<GiftInfo>> listener) {
        TTNetWork.getTngouApi().getPinTuanGiftList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, false, listener));
    }

    /**
     * 發送禮包
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void sendGift(Context context, Map params, IMyResponseListener<SendGiftInfo> listener) {
        TTNetWork.getTngouApi().sendGift(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, true, false, listener));
    }

    /**
     * 带货次数控制（本次是否可带货  是否需要发布更多视频）
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void isNeedMoreVideo(Context context, Map params, IResponseListener<TTTakeGoodEntity> listener) {
        TTNetWork.getTngouApi().isNeedMoreVideo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, true, listener));
    }

    /**
     * 下载文件回调
     * @param url
     * @param saveFolder
     * @param observer
     */
    public static void downloadFile(final String url, final String saveFolder, final FileDownloadObserver<File> observer){
        Retrofit retrofit = new Retrofit.Builder()
                .client(new OkHttpClient())
                .baseUrl(TTNetWork.getBaseUrl())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        retrofit
                .create(TngouApi.class)
                .downloadFile(url)
                .subscribeOn(Schedulers.io())//subscribeOn和ObserOn必须在io线程，如果在主线程会出错
                .observeOn(Schedulers.io())
                .observeOn(Schedulers.computation())//需要
                .map(new Function<ResponseBody, File>() {
                    @Override
                    public File apply(@NonNull ResponseBody responseBody) throws Exception {
                        String fileName = System.currentTimeMillis()+"";
                        try {
                            String[] ss = url.split("/");
                            if (ss.length > 0) {
                                fileName = ss[ss.length - 1];
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return observer.saveFile(responseBody, saveFolder, fileName);
                    }
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

    /**
     * 获取贴纸列表
     * @param context
     * @param params
     * @param listener
     */
    public static void getPasterList(Context context,Map params,IResponseListener<ListEntity<TTVideoPasterInfo>> listener){
        TTNetWork.getTngouApi().getPasterList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 获取弹幕列表
     * @param context
     * @param params
     * @param listener
     */
    public static void getDanmakuList(Context context,Map params,IResponseListener<List<TTDanmakuInfo>> listener){
        TTNetWork.getTngouApi().getSquareDanmakuList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 发送弹幕
     * @param context
     * @param params
     * @param listener
     */
    public static void sendDanmaku(Context context,Map params,IResponseListener listener){
        TTNetWork.getTngouApi().sendSquareDanmaku(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 领取店铺优惠卷
     *
     * @param context
     * @param params
     * @param position
     * @param listener
     */
    public static void getShopReceiveCoupon(Context context, Map params, int position, IdResponseListener<TTReceiveCouponBean> listener) {
        TTNetWork.getTngouApi().getShopReceiveCoupon(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber<>(context, true, position, listener));
    }


    /**
     * 获取新用户礼包信息
     */
    public static void getNewUserGiftInfo(Context context,Map params,IResponseListener<List<ProductInfo>> listener){
        TTNetWork.getTngouApi().getNewUserGiftInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 广场弹窗修改用户信息--有礼包
     * @param context
     * @param params
     * @param listener
     */
    public static void perfectUserInfo(Context context,Map params,IResponseListener<TTPerfectUserResultBean> listener){
        TTNetWork.getTngouApi().perfectUserInfo(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }



    /**
     * 头条页榜单入口图片
     * @param context
     * @param params
     * @param listener
     */
    public static void getTTRankImage(Context context,Map params,IResponseListener<TTRankImageBean> listener){
        TTNetWork.getTngouApi().getTTRankImage(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 广场图片配置
     * @param context
     * @param params
     * @param listener
     */
    public static void getSquareImageConfig(Context context,Map params,IResponseListener<SquareConfigEntity> listener){
        TTNetWork.getTngouApi().getSquareImageConfig(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 渠道点打卡
     * @param context
     * @param params
     * @param listener
     */
    public static void channelShopSign(Context context,Map params,IResponseListener listener){
        TTNetWork.getTngouApi().channelShopSign(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber(context, false, listener));
    }

    /**
     * 渠道点打卡
     * @param context
     * @param params
     * @param listener
     */
    public static void setPrivacy(Context context,Map params,int id,IdResponseListener listener){
        TTNetWork.getTngouApi().setPrivacy(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new IdRequestSubscriber(context, false, id,listener));
    }

    /**
     * 查询我的打卡记录
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getMyClockHistoryList(Context context, Map params, boolean isMore, IMyResponseListener<List<ShopDetailData>> listener) {
        TTNetWork.getTngouApi().getMyClockHistoryList(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 到店打卡人数
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getClockUsersByShopId(Context context, Map params, boolean isMore, IMyResponseListener<List<TTShopUser>> listener) {
        TTNetWork.getTngouApi().getClockUsersByShopId(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

    /**
     * 获取店铺详细信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getStoreDetail(Context context, Map params,IResponseListener<ShopDetailData> listener) {
        TTNetWork.getTngouApi().getStoreDetail(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new JavaRequestSubscriber<>(context, false, listener));
    }

    /**
     * 查询当天已经送出新用户礼包数量信息
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void getSendOutGiftCount(Context context, Map params, IMyResponseListener<TTGiftCount> listener) {
        TTNetWork.getTngouApi().getSendOutGiftCount(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, false, listener));
    }

    /**
     * 店铺业务类型相似度查询
     *
     * @param context
     * @param params
     * @param listener
     */
    public static void matchShopBusinessTypeDesc(Context context, Map params, boolean isMore, IMyResponseListener<SearchShopOpenInfo> listener) {
        TTNetWork.getTngouApi().matchShopBusinessTypeDesc(getRequestBody(params))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new MyRequestSubscriber(context, false, isMore, listener));
    }

}

