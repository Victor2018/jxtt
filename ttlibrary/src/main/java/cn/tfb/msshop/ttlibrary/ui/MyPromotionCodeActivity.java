package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.lang.reflect.InvocationTargetException;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

public class MyPromotionCodeActivity extends BaseActivity<BasePresenter> implements View.OnClickListener {
    private String TAG = "MyPromotionCodeActivity";

    private LinearLayout mLlBack;
    private TextView mTvShare;
//    private TabIndicator tabIndicator;
//    private ViewPager mViewPager;
    private ProgressWebView mWebView;
//    private MyPromotionCodeViewPagerAdapter mMyPromotionCodeViewPagerAdapter;
//    private List<Fragment> fragmentList = new ArrayList<>();

    private TopicShareDialog mTopicShareDialog;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_promotion_code;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, MyPromotionCodeActivity.class);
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
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mTopicShareDialog = new TopicShareDialog();

        mLlBack = findViewById(R.id.ll_back);
        mTvShare = findViewById(R.id.tv_share);
//        tabIndicator = findViewById(R.id.tabIndicator);
//        mViewPager = findViewById(R.id.view_pager);
        mWebView = findViewById(R.id.webview);

//        fragmentList.add(DownloadAppFragment.newInstance(0));
//        fragmentList.add(RecruitmentVillageRepresentativeFragment.newInstance(1));
//        mMyPromotionCodeViewPagerAdapter = new MyPromotionCodeViewPagerAdapter(getSupportFragmentManager());
//        mMyPromotionCodeViewPagerAdapter.setFragTitles(getResources().getStringArray(R.array.my_promotion_code_titles));
//        mMyPromotionCodeViewPagerAdapter.setFrags(fragmentList);
//        mViewPager.setAdapter(mMyPromotionCodeViewPagerAdapter);
//        tabIndicator.setupWithViewPager(mViewPager);

        mLlBack.setOnClickListener(this);
        mTvShare.setOnClickListener(this);
        findViewById(R.id.iv_close).setOnClickListener(this);
    }

    private void initDatas () {
        mWebView.setWebViewBackgroundColor(true);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);

        String url = String.format(WebConfig.getH5Url(WebConfig.H5_SIGN_UP_URL), TTConfig.getUserId(),TTConfig.getUserLoginToken(),TTConfig.userAccount.getMbPhn());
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
        if (id == R.id.ll_back) {
            if (mWebView!=null && mWebView.canGoBack()){
                mWebView.goBack();
                return;
            }
            finish();
        } else if (id == R.id.tv_share) {
            mTopicShareDialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_SIGN_UP, "",R.mipmap.tt_img_share_logo);
        }else if (id == R.id.iv_close){
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (mWebView!=null && mWebView.canGoBack()){
            mWebView.goBack();
            return;
        }
        super.onBackPressed();
    }
}
