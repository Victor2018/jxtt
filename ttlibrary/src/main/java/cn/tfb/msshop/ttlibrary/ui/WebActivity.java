package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.lang.reflect.InvocationTargetException;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;

public class WebActivity extends BaseActivity<BasePresenter> implements View.OnClickListener {
    private String TAG = "WebActivity";
    private static final String WEB_TITLE_KEY = "WEB_TITLE_KEY";
    private static final String WEB_URL_KEY = "WEB_URL_KEY";
    private static final String WEB_VIEW_BLACK_KEY = "WEB_VIEW_BLACK_KEY";

    private RelativeLayout mRlTitle;
    private TextView mTvTitle;
    private ProgressWebView mWebView;
    private LinearLayout mLlBack;
    private ImageView mIvBack;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_web;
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

    public static void newInstance (Context activity, String title, String url) {
        Intent intent = new Intent(activity,WebActivity.class);
        intent.putExtra(WEB_TITLE_KEY,title);
        intent.putExtra(WEB_URL_KEY,url);
        activity.startActivity(intent);
    }
    public static void newInstance (Context activity, String title, String url,boolean isBlackBackground) {
        Intent intent = new Intent(activity,WebActivity.class);
        intent.putExtra(WEB_TITLE_KEY,title);
        intent.putExtra(WEB_URL_KEY,url);
        intent.putExtra(WEB_VIEW_BLACK_KEY,isBlackBackground);
        activity.startActivity(intent);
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

        mRlTitle = findViewById(R.id.rl_title);
        mTvTitle = findViewById(R.id.tv_title);
        mWebView = findViewById(R.id.webview);
        mLlBack = findViewById(R.id.ll_back);
        mIvBack = findViewById(R.id.iv_back);

        mLlBack.setOnClickListener(this);
    }

    private void initDatas () {
        Intent intent = getIntent();
        String title = intent.getStringExtra(WEB_TITLE_KEY);
        String url = intent.getStringExtra(WEB_URL_KEY);
        boolean isBlack = intent.getBooleanExtra(WEB_VIEW_BLACK_KEY,false);

        StatusBarUtil.translucentStatusBar(this,true,!isBlack);

        mRlTitle.setBackgroundColor(getResources().getColor(isBlack ? R.color.black : R.color.white));
        mTvTitle.setTextColor(getResources().getColor(isBlack ? R.color.white : R.color.black));
        mIvBack.setImageResource(isBlack ? R.mipmap.back_icon_white : R.mipmap.back_icon_gray);
        mWebView.setWebViewBackgroundColor(isBlack);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);
        Log.e(TAG,"url = " + url);
        mTvTitle.setText(title);
        mWebView.loadUrl(url);
        if (TextUtils.isEmpty(title)) {
            mWebView.getSettings().setPluginState(WebSettings.PluginState.ON);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);//去掉信息栏
            mRlTitle.setVisibility(View.GONE);
        }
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
    public void onBackPressed() {
        if (mWebView.canGoBack()){
            mWebView.goBack();
            return;
        }
        super.onBackPressed();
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
        if (id == R.id.ll_back) {
            if (mWebView.canGoBack()){
                mWebView.goBack();
                return;
            }
            finish();
        }
    }
}
