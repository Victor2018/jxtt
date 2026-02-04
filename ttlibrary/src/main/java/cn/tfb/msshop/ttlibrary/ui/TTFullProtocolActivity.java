package cn.tfb.msshop.ttlibrary.ui;

import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.widget.ToolBarView;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.R;

public class TTFullProtocolActivity extends BaseActivity {

    private WebView webView;

    private static final String URL1 = "http://h5.diangoumall.com/userAgreement/index.html";
    private static final String URL2 = "http://h5.diangoumall.com/userAgreement/index.html";
    private ToolBarView mToolBarView;
    private WebView mWebView;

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
        webView = findViewById(R.id.web_view);
        mToolBarView = findViewById(R.id.toolBarView);

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mToolBarView.setTitle("《家乡头条用户隐私协议》");
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setSupportZoom(false);
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.setWebViewClient(new WebViewClient(){
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }
        });
        webView.loadUrl(BuildConfig.DEBUG?URL2:URL1);
    }

    @Override
    protected void registerListener() {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView!=null) {
            webView.destroy();
            webView = null;
        }
    }
}
