package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.MyPromotionCodeViewPagerAdapter;
import cn.tfb.msshop.ttlibrary.fragment.DownloadAppFragment;
import cn.tfb.msshop.ttlibrary.fragment.RecruitmentVillageRepresentativeFragment;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import retrofit2.http.Url;

public class MyLevelActivity extends BaseActivity<BasePresenter> implements View.OnClickListener {
    private String TAG = "MyLevelActivity";

    private ImageView mIvBack,mIvClose;
    private ImageView mIvShare;
    private ProgressWebView mWebView;

    private TopicShareDialog mTopicShareDialog;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_level;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, MyLevelActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_web);
        initialize();
        initDatas();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mTopicShareDialog = new TopicShareDialog();

        mIvBack = findViewById(R.id.iv_back);
        mIvClose = findViewById(R.id.iv_close);
        mIvShare = findViewById(R.id.iv_share);
        mWebView = findViewById(R.id.webview);

        mIvBack.setOnClickListener(this);
        mIvClose.setOnClickListener(this);
        mIvShare.setOnClickListener(this);
    }

    private void initDatas () {
        mWebView.setWebViewBackgroundColor(true);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);

        final String loadUrl = WebConfig.getH5Url(String.format(WebConfig.H5_MY_LEVEL_URL, TTConfig.getUserId(),TTConfig.getUserName()));
        Log.e(TAG,"url = " + loadUrl);

        mWebView.setWebViewClient(new WebViewClient(){
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (TextUtils.isEmpty(url)) return false;
//                Log.e("url",url);
                try{
                    if(url.startsWith("app://toAppIndex")){
                        TTVideoActUtils.exitAll();
                        return true;
                    }else if(url.startsWith("app://toUserGrade")){
                        mWebView.loadUrl(loadUrl);
                        return true;
                    }else if(url.startsWith("app://shareAction")){
                        mTopicShareDialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_MY_LEVEL_LIST, "",R.mipmap.icon_map_video_share);
                        return true;
                    }else if (url.startsWith("app://toUserIM")){
                        Uri uri = Uri.parse(url);
                        String phone = uri.getQueryParameter("toUserPhone");
                        if (!TextUtils.isEmpty(phone))
                            TTConfig.intentImAct(MyLevelActivity.this,phone,"客服",null);
                        return true;
                    }else if (url.startsWith("app://toApplyCargo")){
                        VideoGoodsActivity.start(MyLevelActivity.this);
                        return true;
                    }else if (url.startsWith("app://toMakeMoney")){
                        BringGoodsMoneyActivity.start(MyLevelActivity.this);
                        return true;
                    }
                }catch (Exception e){//防止crash (如果手机上没有安装处理某个scheme开头的url的APP, 会导致crash)
                    return true;//没有安装该app时，返回true，表示拦截自定义链接，但不跳转，避免弹出上面的错误页面
                }
                // TODO Auto-generated method stub
                //返回值是true的时候控制去WebView打开，为false调用系统浏览器或第三方浏览器
                view.loadUrl(url);
                return true;
            }
        });


        mWebView.loadUrl(loadUrl);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mWebView != null) {
            try {
                mWebView.getClass().getMethod("onPause").invoke(mWebView,  (Object[])null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mWebView != null) {
            try {
                mWebView.resumeTimers();
                mWebView.getClass().getMethod("onResume").invoke(mWebView,  (Object[])null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (mWebView != null) {
            mWebView.clearHistory();
            mWebView.clearCache(true);
            mWebView.loadUrl("about:blank"); // clearView() should be changed to loadUrl("about:blank"), since clearView() is deprecated now
            mWebView.freeMemory();
            mWebView.pauseTimers();
            mWebView = null; // Note that mWebView.destroy() and mWebView = null do the exact same thing
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_back) {
            if (mWebView.canGoBack()){
                mWebView.goBack();
                return;
            }
            finish();
        } else if (id == R.id.iv_close) {
            finish();
        } else if (id == R.id.iv_share) {
            mTopicShareDialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_MY_LEVEL_LIST, "",R.mipmap.icon_map_video_share);
        }
    }

    @Override
    public void onBackPressed() {
        if (mWebView.canGoBack()){
            mWebView.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String url = WebConfig.getH5Url(String.format(WebConfig.H5_MY_LEVEL_URL, TTConfig.getUserId(),TTConfig.getUserName()));
        mWebView.loadUrl(url);
    }
}
