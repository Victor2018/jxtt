package cn.tfb.msshop.ttlibrary;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Environment;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.text.TextUtils;

import com.amap.api.location.AMapLocation;
import com.danikula.videocache.HttpProxyCacheServer;
import com.iflytek.cloud.SpeechUtility;
import com.mvp.base.activity.ActivityManager;
import com.sensorsdata.analytics.android.sdk.SAConfigOptions;
import com.sensorsdata.analytics.android.sdk.SensorsDataAPI;
import com.tencent.rtmp.TXLiveBase;
import com.tencent.rtmp.TXLiveConstants;
import com.tencent.ugc.TXUGCBase;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.jzvd.Jzvd;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.fragment.VideoLibFragment;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.JZMediaIjkplayer;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.VideoFileNameGenerator;
import cn.tfb.msshop.ttlibrary.widget.DownLoadVideoDialog;

public class TTConfig {

    private static Application mApp;

    private static final String SAVE_BASE_FOLDER = Environment.getExternalStorageDirectory() + File.separator + "JXTT";

    public static String getWaterMarkFolder() {
        return TTConfig.getApplication().getExternalFilesDir(null) + File.separator + "animWaterMark" + File.separator;
    }

    public static String getPasterFolder() {
        return TTConfig.getApplication().getExternalFilesDir(null) + File.separator + "paster" + File.separator;
    }


    public static final String RECORD_DIR = SAVE_BASE_FOLDER + File.separator + "PART";

    public static final String RECORD_OVER_DIR = SAVE_BASE_FOLDER + File.separator + "RECORD";

    public static final String GENERATE_VIDEO_DIR = SAVE_BASE_FOLDER + File.separator + "GENERATE";

    public static final String SAVE_VIDEO_FOLDER = SAVE_BASE_FOLDER + File.separator + "VIDEO";

    public static final String SAVE_COVER_FOLDER = SAVE_BASE_FOLDER + File.separator + "COVER";

    public static final String LOG_SAVE_FILE = SAVE_BASE_FOLDER + File.separator + "log";

    public static final String DOWNLOAD_VIDEO_FOLDER = SAVE_BASE_FOLDER + File.separator + "download";

    public static final String SHARE_PIC_SAVE_FOLDER = SAVE_BASE_FOLDER + File.separator + "share";

    public static final String USER_LOGO_CROP_FOLDER = SAVE_BASE_FOLDER + File.separator + "logoCrop";

    public static boolean useJenkinsConfig = true;


    public static List<TTVideoInfo> playList;

    public static TTUserAccount userAccount; //用户信息

    private static AddressInfo userHomeTown;//家乡地址

    private static String homeNumber; //家乡号

    private static boolean isBack = false;  //是否加入了黑名单

    public static boolean TTPublishing = false;

    private static UserDataHelper helper;

    public static String selectedTag;//选中拍同款的标签

    public static int selectedTagId;//选中拍同款的标签ID

    private static boolean isRealcheck;

    public static boolean switchVideoDownload;//全局控制视频下载按钮是否显示

    public static boolean switchConvenienceService;//控制便民服务tab是否显示

    public static String convenienceUrl;//便民服务H5链接

    public static boolean switchBuyTakeGoods;       //是否跳转购买带货权限

    /**
     * 请求类型
     */
    public static TTConstant.NetType netType = TTConstant.NetType.UAT;

    public static String refreshLocationVideoListTime;

    /**
     * 上传中的视频Id
     */
    public static List<Integer> publishIdList = new ArrayList<>();

    /**
     * 保存中的视频Id
     */
    public static List<Integer> saveId = new ArrayList<>();


    public static List<TXUGCPublishTypeDef.TXPublishParam> hasUpdataList = new ArrayList<>();

    /**
     * 弹幕功能开关
     */
    public static boolean danmakuFunctionOpen;


    public static int publishId = -1;
    public static boolean taskHasGuided;

    public static String appid = "5db8e9d2";
    public static String user = "13632556089";
    public static String userPass = "Dgmallcom175";


    /**
     * 初始化
     *
     * @param application
     * @param type           请求类型
     * @param userDataHelper
     */
    public static void init(Application application, TTConstant.NetType type, UserDataHelper userDataHelper) {
        mApp = application;
        netType = type;
        helper = userDataHelper;
        TXLiveBase.setConsoleEnabled(true);
        TXLiveBase.setLogLevel(TXLiveConstants.LOG_LEVEL_DEBUG);
        TXLiveBase.setAppID("1258058953");
        SpeechUtility.createUtility(mApp, "appid=" + appid);
        TXUGCBase.getInstance().setLicence(mApp, TTConstant.ugcLicenceUrl, TTConstant.ugcKey);
        LogUtils.getConfig().setLogSwitch(type.type != TTConstant.NetType.RELEASE.type)
                .setLog2FileSwitch(false)
                .setLogHeadSwitch(false)
                .setBorderSwitch(false)
                .setSingleTagSwitch(false)
                .setDir(Environment.getExternalStorageDirectory() + File.separator + LOG_SAVE_FILE);
        Jzvd.setMediaInterface(new JZMediaIjkplayer());
        Jzvd.SAVE_PROGRESS = false;
        SPUtils.init(application, "jxtt_sp_file");

        //需要在主线程初始化 SDK
        SensorsDataAPI.sharedInstance(mApp,
                new SAConfigOptions(type == TTConstant.NetType.RELEASE ?
                        TTConstant.POINT_SERVER_RELEASE_URL
                        : TTConstant.POINT_SERVER_DEBUG_URL)
                        .enableLog(false));
    }


    public static void setNetType(TTConstant.NetType type) {
        netType = type;
    }

    public static boolean isIsRealcheck() {
        return isRealcheck;
    }

    public static void setIsRealcheck(boolean isRealcheck) {
        TTConfig.isRealcheck = isRealcheck;
    }

    public static String getUserId() {
        if (helper != null) return helper.getUserId();
        return "";
    }

    public static int getUserIdInt() {
        String id = getUserId();
        if (TextUtils.isEmpty(id)) {
            return 0;
        }
        try {
            return Integer.valueOf(id);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static String getUserName() {
        if (helper != null) return helper.getUserName();
        return "";
    }

    public static boolean hasLogin() {
        if (helper != null) return helper.isLogin();
        return false;
    }

    public static String getUserPhone() {
        if (helper != null) return helper.getUserPhone();
        return "";
    }

    public static void isBindPhone(Context context, TTBindPhoneStatusListener listener) {
        if (helper != null) helper.isBindPhone(context, listener);
    }

    public static String getUserHeadPic() {
        if (helper != null) return helper.getUserHeadPic();
        return "";
    }

    public static String getUserLoginToken() {
        if (helper != null) return helper.getUserLoginToken();
        return "";
    }

    public static String getUserCacheLocation() {
        if (helper != null) return helper.getLocation();
        return "";
    }

    public static void noUserLoginDo(Context context) {
        if (helper != null) helper.noUserLoginDo(context);
    }

    public static String getAgentId() {
        if (helper != null) return helper.getAgentId();
        return "";
    }

    public static String getAgentLevel() {
        if (helper != null) return helper.getAgentLevel();
        return "";
    }

    public static boolean getUserReal() {
        if (helper != null) return helper.getUserReal();
        return false;
    }

    public static String encryptUserInfoIntoURL(Context context, String url) {
        if (helper != null) return helper.encryptUserInfoIntoURL(context, url);
        return "";
    }

    public static void judgeFriend(int userId, String phone, TTIMListener listener) {
        if (helper != null) helper.judgeFriend(userId, phone, listener);
    }

    public static void addFriends(int userId, String phone, TTIMListener listener) {
        if (helper != null) helper.addFriends(userId, phone, listener);
    }

    public static void updateUserHead(String sdCardPath, TTUpdateHeadListener listener) {
        if (helper != null) helper.updateUserHead(sdCardPath, listener);
    }

    public static Application getApplication() {
        return mApp;
    }

    public static void setIsBack(boolean userIsBack) {
        isBack = userIsBack;
    }

    public static void setUserHomeTown(AddressInfo address) {
        userHomeTown = address;
    }

    public static AddressInfo getUserHomeTown() {
        return userHomeTown;
    }

    public static boolean isBack() {
        return isBack;
    }

    private static HttpProxyCacheServer proxy;

    public static HttpProxyCacheServer getProxy() {
        return proxy == null ? (proxy = newProxy()) : proxy;
    }

    private static HttpProxyCacheServer newProxy() {
        return new HttpProxyCacheServer.Builder(mApp)
                .maxCacheSize(1024 * 1024 * 1024)       // 1 GB for cache
                .fileNameGenerator(new VideoFileNameGenerator())
                .build();
    }

    public static void saveLocation(AMapLocation aMapLocation) {
        if (helper != null) helper.saveLocation(aMapLocation);
    }


    /**
     * 进店跳转
     *
     * @param context
     * @param shopId
     */
    public static void goShop(Context context, String shopId) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.module.specialty.ui.ShopIntroductionActivity");
            Intent intent = new Intent(context, shopActivity);
            intent.putExtra("data_1", shopId);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
            PromptHelper.showDebugToast("进店");
        }
    }

    /**
     * 进入头像设置 无返回
     *
     * @param context
     */
    public static void goSettingAvatar(Context context) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.module.account.ui.AccountActivity");
            Intent intent = new Intent(context, shopActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
            PromptHelper.showDebugToast("进入头像设置");
        }
    }

    /**
     * 进入头像设置  有返回值
     *
     * @param fragment
     */
    public static void goSettingAvatar(Fragment fragment, int requestCode) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.module.account.ui.AccountActivity");
            Intent intent = new Intent(fragment.getActivity(), shopActivity);
            fragment.startActivityForResult(intent, requestCode);
        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
            PromptHelper.showDebugToast("进入头像设置");
        }
    }


    /**
     * 跳转实名认证
     *
     * @param context
     */
    public static void goRealName(Context context) {
        try {
            Class realNameActivity = Class.forName("cn.tfb.msshop.module.realnameauth.ui.RealNameAuthStatusActivity");
            Intent intent = new Intent(context, realNameActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
            PromptHelper.showDebugToast("跳转实名认证");
        }
    }

    /**
     * 跳转礼品库
     *
     * @param activity
     * @param launchType  启动类型：1视频送礼 2广场送礼 3邀请函送礼
     * @param videoId     视频ID 启动类型为 1视频送礼 时有值
     * @param giftTime    送礼时间 yyyy-MM-dd HH:mm:ss
     * @param requestCode 返回code
     */
    public static void goGiftLibrary(Activity activity, int launchType, int videoId, String giftTime, int requestCode) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.module.cloudRepository.ui.CloudRepositoryActivity");
            Intent intent = new Intent(activity, shopActivity);
            intent.putExtra("data", 1);
            intent.putExtra("selectMode", launchType == 3 ? 3 : 2);
            intent.putExtra("launchType", launchType);//启动类型 int 1视频送礼  2广场送礼
            intent.putExtra("videoId", videoId);//视频ID  int   启动类型为 1视频送礼 时有值
            intent.putExtra("giftFlavor", launchType - 1);//0->视频送礼 1->空投送礼 2->邀请函送礼
            intent.putExtra("giftTime", giftTime);

            activity.startActivityForResult(intent, requestCode);
        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
            PromptHelper.showDebugToast("跳转礼品库");
        }
    }

    /**
     * 打开商城BaseWebView
     *
     * @param context
     * @param url
     */
    public static void openWebView(Context context, String url) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.ui.main.MainTfbWebViewActivity");
            Intent intent = new Intent(context, shopActivity);
            intent.putExtra("url", url);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
//            PromptHelper.showDebugToast("打开商城WebView");
            WebActivity2.newInstance(context, "商品详情页", url);
        }
    }

    public static void openWebView(Context context, String url, String title) {
        try {
            Class shopActivity = Class.forName("cn.tfb.msshop.ui.main.MainTfbWebViewActivity");
            Intent intent = new Intent(context, shopActivity);
            intent.putExtra("url", url);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
//            PromptHelper.showDebugToast("打开商城WebView");
            WebActivity2.newInstance(context, title, url);
        }
    }

    /**
     * 打开商城首页
     */
    public static void openMallMain(Context context) {
        context.sendBroadcast(new Intent(BroadcastAction.ACTION_SWITCH_MIAN));
        try {
            Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
            ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            TTVideoActUtils.exitAll();
        }
    }


    public static String getHomeNumber() {
        if (userAccount == null) {
            return "";
        }
        return userAccount.getHometownNum();
    }

    public static void setHomeNumber(String homeNumber) {
        if (userAccount != null) {
            userAccount.setHometownNum(homeNumber);
        }
    }

    public static void getMsgCount() {
        if (helper != null) helper.getMsgCount();
    }

    /**
     * 跳转单聊页
     *
     * @param context
     * @param phone
     * @param userName
     * @param logo
     */
    public static void intentImAct(Context context, String phone, String userName, String logo) {
        if (helper != null)
            helper.intentImAct(context.getApplicationContext(), phone, userName, logo);
    }

    /**
     * 跳转IM会话列表
     *
     * @param context
     */
    public static void intentImListAct(Context context) {
        if (helper != null) helper.intentImListAct(context.getApplicationContext());
    }

    /**
     * 打开商品详情页
     * @param context
     * @param productId
     * @param skuId
     * @param source
     */
    public static void openProductDetailPage(Context context, int productId, int skuId, String source) {
        try {
            Intent intent = new Intent();
            intent.putExtra("data", productId + "");
            if (skuId != 0) {
                intent.putExtra("data_1", skuId + "");
            }
            if (!TextUtils.isEmpty(source)) {
                intent.putExtra("channelSor", source);
            }
            Class productActivity = Class.forName("cn.tfb.msshop.module.productdetail.ui.ProductDetailActivity");
            intent.setClass(context, productActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
            PromptHelper.showDebugToast("打开商城商品详情页");
        }
    }

    /**
     * 打开商品类目页面
     * @param context
     * @param categoryId
     */
    public static void openProductTable(Context context, String categoryId) {
        try {
            Intent intent = new Intent();
            intent.putExtra("categoryId", categoryId + "");
            Class productActivity = Class.forName("cn.tfb.msshop.ui.cateloge.CategoryChildActivity");
            intent.setClass(context, productActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
            PromptHelper.showDebugToast("打开商城商品目錄");
        }
    }

    /**
     * 打开商城领取的优惠券页面
     * @param context
     * @param couponNo
     */
    public static void openCouponProductList(Context context, String couponNo) {
        try {
            Intent intent = new Intent();
            intent.putExtra("couponNo", couponNo + "");
            Class productActivity = Class.forName("cn.tfb.msshop.module.coupon.ui.CouponProductListActivity");
            intent.setClass(context, productActivity);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
            PromptHelper.showDebugToast("打开商城领取优惠券页面");
        }
    }

    /**
     * 用户退出登录
     */
    public static void logout() {
        TTConfig.userAccount = null;
        TTConfig.setHomeNumber(null);
        TTConfig.setUserHomeTown(null);
    }


    /**
     * 打开拨号页面进行拨号 需要申请权限
     * @param context
     * @param phone
     */
    @SuppressLint("WrongConstant")
    public static void openCallPhone(final Context context, String phone) {
        final Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phone));
        PermissionUtils.permission(Manifest.permission.CALL_PHONE)
                .callback(new PermissionUtils.SimpleCallback() {
                    @SuppressLint("MissingPermission")
                    @Override
                    public void onGranted() {
                        context.startActivity(intent);
                    }

                    @Override
                    public void onDenied() {
                        ToastUtils.show(context,"拨号需要授权，请在系统设置页面中进行设置");
                    }
                }).request();
    }

    /**
     * 打开拨号页面不进行拨号 不需要申请权限
     * @param context
     * @param phone
     */
    public static void openCallPhoneUi(Context context,String phone) {
        Intent intent = new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+phone));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }


    /**
     * 更新用户当前位置
     *
     * @param userId
     * @param latitude
     * @param longitude
     */
    public static void updateUserLocation(String userId, double latitude, double longitude) {
        NetWorkRequest.updateUserLocation(TTConfig.getApplication(), userId, latitude, longitude);
    }

    public static String getEndWaterFolder(boolean isPortrait) {
        return TTConfig.getApplication().getExternalFilesDir(null) + File.separator + "endWater" + File.separator + (isPortrait ? TTConstant.PORTRAIT_VIDEO : TTConstant.LANDSCAPE_VIDEO);
    }

    public static void gotoUserInfoAct(Context context, String userId, int setPrivacy) {
        if (userId == null || TextUtils.isEmpty(userId)) {
            return;
        }
        if (TTConfig.hasLogin() && userId.equals(TTConfig.getUserId())) {
            MyPageActivity.intentStart(context);
        } else {
            if (setPrivacy == 0) {
                OtherPageActivity.intentStart(context, Integer.valueOf(userId), OtherPageActivity.SOURCE_SEARCH);
            } else {
                ToastUtils.show(context, R.string.user_turned_on_privacy_settings);
            }
        }
    }

    /**
     * 打开领券中心
     * @param context
     */
    public static void openGetCoupon(Context context){
        try {
            Intent intent = new Intent();
            Class productActivity = Class.forName("cn.tfb.msshop.module.coupon.ui.CouponCenterActivity");
            intent.setClass(context, productActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
            PromptHelper.showDebugToast("打开领券中心");
        }
    }

    /**
     * 打开好货必推
     * @param context
     */
    public static void openRecommendGoods(Context context){
        try {
            Intent intent = new Intent();
            Class productActivity = Class.forName("cn.tfb.msshop.module.bring_goods.ui.BringGoodsListActivity");
            intent.setClass(context, productActivity);
            context.startActivity(intent);
        } catch (ClassNotFoundException e) {
            PromptHelper.showDebugToast("打开好货必推");
        }
    }
}
