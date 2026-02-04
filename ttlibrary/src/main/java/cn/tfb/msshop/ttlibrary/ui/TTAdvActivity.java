package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.http.SslError;
import android.text.TextUtils;
import android.webkit.SslErrorHandler;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.widget.ToolBarView;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/4/11
 * @description
 */
public class TTAdvActivity  extends BaseActivity {

    private ToolBarView mToolBarView;
    private WebView mWebView;

    private String url;

    public static void start(Context context,String url) {
        Intent starter = new Intent(context, TTAdvActivity.class);
        starter.putExtra("url",url);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_full_protocol_layout;
    }

    @Override
    protected void initView() {
        mToolBarView = findViewById(R.id.toolBarView);
        mWebView = findViewById(R.id.web_view);
        url = getIntent().getStringExtra("url");
//        if (TextUtils.isEmpty(url))
//        else{
//            mToolBarView.setTitle(url);
//        }
    }

    @Override
    protected void initToolBar() {

    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void initData() {
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);
        mWebView.getSettings().setDomStorageEnabled(true);
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedSslError(WebView view,
                                           SslErrorHandler handler, SslError error) {
                // TODO Auto-generated method stub
                // handler.cancel();// Android默认的处理方式
                handler.proceed();// 接受所有网站的证书
                // handleMessage(Message msg);// 进行其他处理
            }
        });
        if (!TextUtils.isEmpty(url)) {
            mWebView.loadUrl(url);
        }
    }

    @Override
    protected void registerListener() {
    }

    @Override
    public void onBackPressed() {
        if (mWebView.canGoBack()){
            mWebView.goBack();
            return;
        }
        super.onBackPressed();
    }
}
