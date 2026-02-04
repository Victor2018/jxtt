package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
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
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.fragment.DownloadAppFragment;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

public class HometownRedListActivity extends BaseActivity<BasePresenter> implements View.OnClickListener {
    private String TAG = "HometownRedListActivity";

    private ProgressWebView mWebView;
    private ImageView mIvBack,mIvShare;
    private TopicShareDialog mTopicShareDialog;

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, HometownRedListActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_hometown_red_list;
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
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mTopicShareDialog = new TopicShareDialog();

        mWebView = findViewById(R.id.webview);
        mIvBack = findViewById(R.id.iv_back);
        mIvShare = findViewById(R.id.iv_share);

        mIvBack.setOnClickListener(this);
        mIvShare.setOnClickListener(this);
    }

    private void initDatas () {
        mWebView.setWebViewBackgroundColor(false);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);

        String url = WebConfig.getH5Url(String.format(WebConfig.H5_HOMETOWN_RED_LIST_URL,TTConfig.getUserId(),TTConfig.getUserName()));
        Log.e(TAG,"url = " + url);
        mWebView.loadUrl(url);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mWebView != null) {
            try {
                mWebView.resumeTimers();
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
            finish();
        } else if (id == R.id.iv_share) {
            mTopicShareDialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_HOMETOWN_RED_LIST, "",R.mipmap.icon_map_video_share);
        }
    }
}
