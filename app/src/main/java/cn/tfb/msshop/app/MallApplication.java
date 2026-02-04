package cn.tfb.msshop.app;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.support.multidex.MultiDex;
import android.support.multidex.MultiDexApplication;
import android.text.TextUtils;

import com.amap.api.location.AMapLocation;
import com.bumptech.glide.Glide;
import com.danikula.videocache.HttpProxyCacheServer;
import com.didichuxing.doraemonkit.DoraemonKit;
import com.didichuxing.doraemonkit.kit.IKit;
import com.hjq.toast.ToastUtils;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.util.UmengUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.DefaultRefreshFooterCreator;
import com.scwang.smartrefresh.layout.api.DefaultRefreshHeaderCreator;
import com.scwang.smartrefresh.layout.api.RefreshFooter;
import com.scwang.smartrefresh.layout.api.RefreshHeader;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.footer.ClassicsFooter;
import com.scwang.smartrefresh.layout.header.ClassicsHeader;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.BuildConfig;
import cn.tfb.msshop.R;
import cn.tfb.msshop.module.login.ui.LoginActivity;
import cn.tfb.msshop.ttlibrary.TTBindPhoneStatusListener;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.TTUpdateHeadListener;
import cn.tfb.msshop.ttlibrary.UserDataHelper;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.util.LoginHelper;
import cn.tfb.msshop.util.VideoFileNameGenerator;
import cn.tfb.msshop.util.cache.AppDataCache;
import cn.tfb.msshop.util.dokit.ApiKit;
import cn.tfb.msshop.util.dokit.WebKit;

public class MallApplication extends MultiDexApplication {


    private static MallApplication sMsApplication;

    public static MallApplication getInstance() {
        return sMsApplication;
    }

    //static 代码段可以防止内存泄露
    static {
        //设置全局的Header构建器
        SmartRefreshLayout.setDefaultRefreshHeaderCreator(new DefaultRefreshHeaderCreator() {
            @Override
            public RefreshHeader createRefreshHeader(Context context, RefreshLayout layout) {
                layout.setPrimaryColorsId(R.color.white, R.color.color_232426);//全局设置主题颜色
                return new ClassicsHeader(context);//.setTimeFormat(new DynamicTimeFormat("更新于 %s"));//指定为经典Header，默认是 贝塞尔雷达Header
            }
        });
        //设置全局的Footer构建器
        SmartRefreshLayout.setDefaultRefreshFooterCreator(new DefaultRefreshFooterCreator() {
            @Override
            public RefreshFooter createRefreshFooter(Context context, RefreshLayout layout) {
                layout.setPrimaryColorsId(R.color.white, R.color.color_232426);
                //指定为经典Footer，默认是 BallPulseFooter
                return new ClassicsFooter(context).setDrawableSize(20);
            }
        });
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sMsApplication = this;
        // 初始化activity管理
        ActivityManager.initActivityManager();
        UmengUtils.initUmeng();

        TTConfig.init(this,TTConstant.NetType.DEV, new UserDataHelper() {
            //用户ID
            @Override
            public String getUserId() {
                return LoginHelper.getLoginEntity().getUserId();
            }
            //是否登陆
            @Override
            public boolean isLogin() {
                return LoginHelper.isLogin();
            }
            //用户昵称
            @Override
            public String getUserName() {
                return LoginHelper.getLoginEntity().getUserName();
            }
            //用户Token
            @Override
            public String getUserLoginToken() {
                return LoginHelper.getLoginEntity().getLoginToken();
            }
            //用户头像
            @Override
            public String getUserHeadPic() {
                return AppDataCache.getInstance().getLogo();
            }

            @Override
            public String getAgentId() {
                return LoginHelper.getLoginEntity().getAgentId();
            }

            @Override
            public String getAgentLevel() {
                return LoginHelper.getLoginEntity().getAgentLevel();
            }

            //用户缓存地址
            @Override
            public String getLocation() {
                return AppDataCache.getInstance().getString(Constants.LocationConstants.LOCATION);
            }
            //缓存地址
            @Override
            public void saveLocation(AMapLocation location) {
                AppDataCache.getInstance().putString(Constants.LocationConstants.LATITUDE, location.getLatitude() + "");
                AppDataCache.getInstance().putString(Constants.LocationConstants.LONGITUDE, location.getLongitude() + "");
                AppDataCache.getInstance().putString(Constants.LocationConstants.LOCATION, location.getProvince()+location.getCity()+location.getDistrict()+location.getAoiName());
                AppDataCache.getInstance().putString(Constants.LocationConstants.CITY, location.getCity());
            }

            @Override
            public void noUserLoginDo(Context context) {
                //todo 如果未登录，跳转到登陆界面
                context.startActivity(new Intent(context,LoginActivity.class));
            }
            //用户手机号码
            @Override
            public String getUserPhone() {
                return LoginHelper.getLoginEntity().getUserName();
            }

            //是否绑定手机号码
            @Override
            public void isBindPhone(Context context,TTBindPhoneStatusListener listener) {
                listener.onResult(!TextUtils.isEmpty(getUserPhone()));
            }

            //用户是否实名认证
            @Override
            public boolean getUserReal() {
                return true;
            }

            @Override
            public void intentImAct(Context context, String phone, String userName, String logo) {
                ToastUtils.show("跳转聊天");
            }

            @Override
            public void intentImListAct(Context context) {
                ToastUtils.show("跳转会话列表");
            }

            @Override
            public void getMsgCount() {

            }

            @Override
            public String encryptUserInfoIntoURL(Context context, String url) {
                return url;
            }

            @Override
            public void judgeFriend(int userId, String phone, TTIMListener listener) {
            }

            @Override
            public void addFriends(int userId, String phone ,TTIMListener listener){
                listener.onImResult(true,0,"");
            }

            @Override
            public void updateUserHead(String sdCardPath, TTUpdateHeadListener listener) {

            }
        });
        ToastUtils.init(this);

        List<IKit> list = new ArrayList<>();
        list.add(new ApiKit(TTConstant.NetType.DEV));
        list.add(new ApiKit(TTConstant.NetType.TEST));
        list.add(new ApiKit(TTConstant.NetType.TEST_NET));
        list.add(new ApiKit(TTConstant.NetType.UAT));
        list.add(new ApiKit(null));
//        list.add(new WebKit());
        DoraemonKit.install(this,list);


//        LeakCanary.install(this);

//        if (LeakCanary.isInAnalyzerProcess(this)) {
//            // This process is dedicated to LeakCanary for heap analysis.
//            // You should not init your app in this process.
//            return;
//        }
//        LeakCanary.install(this);
        // Normal app init code...
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level == TRIM_MEMORY_UI_HIDDEN) {
            Glide.get(this).clearMemory();
        }
        Glide.get(this).trimMemory(level);
    }

    /**
     * @return void
     * @Title: exit
     * @Description: TODO(推出程序)
     */
    public void exit() {
        ActivityManager.getActivityManager().finishAllActivity();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        Glide.get(this).clearMemory();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        if (newConfig.fontScale != 1)//非默认值
            getResources();
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public Resources getResources() {
        Resources res = super.getResources();
        if (res.getConfiguration().fontScale != 1) {//非默认值
            Configuration newConfig = new Configuration();
            newConfig.setToDefaults();//设置默认
            res.updateConfiguration(newConfig, res.getDisplayMetrics());
        }
        return res;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    private HttpProxyCacheServer proxy;

    public static HttpProxyCacheServer getProxy() {
        return getInstance().proxy == null ? (getInstance().proxy = getInstance().newProxy()) : getInstance().proxy;
    }

    private HttpProxyCacheServer newProxy() {
        return new HttpProxyCacheServer.Builder(this)
                .maxCacheSize(1024 * 1024 * 1024)       // 1 GB for cache
                .fileNameGenerator(new VideoFileNameGenerator())
                .build();
    }
}
