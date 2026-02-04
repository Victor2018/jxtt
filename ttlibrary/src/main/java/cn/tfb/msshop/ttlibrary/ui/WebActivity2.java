package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.annotation.RequiresApi;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.tencent.cos.xml.transfer.UploadService;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTMGoodsBean;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

import static android.view.View.GONE;

public class WebActivity2 extends BaseActivity<BasePresenter> implements View.OnClickListener {
    private String TAG = "WebActivity";
    private static final String WEB_TITLE_KEY = "WEB_TITLE_KEY";
    private static final String WEB_URL_KEY = "WEB_URL_KEY";
    private static final String WEB_VIEW_BLACK_KEY = "WEB_VIEW_BLACK_KEY";
    private static final String WEB_TITLE_STYLE = "WEB_TITLE_STYLE";

    private static final int REQUEST_CODE_PICK_FILE = 0x65;

    private RelativeLayout mRlTitle;
    private TextView mTvTitle;
    private ProgressWebView mWebView;
    private LinearLayout mLlBack;
    private ImageView ivClose;
    private boolean isPublishSuccess;

    private FrameLayout fullVideo;
    private View customView;

    private WebChromeClient chromeClient;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_web2;
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        Intent intent = getIntent();
        String title = intent.getStringExtra(WEB_TITLE_KEY);
        String url = intent.getStringExtra(WEB_URL_KEY);
        boolean isBlack = intent.getBooleanExtra(WEB_VIEW_BLACK_KEY, false);
//        boolean titleBlack = intent.getBooleanExtra(WEB_TITLE_KEY, false);
        mWebView.setWebViewBackgroundColor(isBlack);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);
        mWebView.getSettings().setDomStorageEnabled(true);
        mWebView.getSettings().setAllowFileAccess(true);
        mWebView.getSettings().setAllowFileAccessFromFileURLs(true);
        mWebView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        Log.e(TAG, "url = " + url);
        mTvTitle.setText(title);
        mWebView.loadUrl(url);
        if (TextUtils.isEmpty(title)) {
            mWebView.getSettings().setPluginState(WebSettings.PluginState.ON);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);//去掉信息栏
            mRlTitle.setVisibility(GONE);
        }
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Log.e(TAG, "shouldOverrideUrlLoading()-url = " + url);
                if (TextUtils.isEmpty(url)) return false;
                try {
                    if (url.startsWith("app://shareAction")) {
                        showShareDialog();
                        return true;
                    } else if (url.startsWith("app://toUserGrade")) {
                        MyLevelActivity.intentStart(WebActivity2.this);
                        finish();
                        return true;
                    } else if (url.startsWith("app://toAppSZDGgoods")) {
                        Uri uri = Uri.parse(url);
                        String json = uri.getQueryParameter("goods");
                        TTTMGoodsBean bean = JSON.parseObject(json,TTTMGoodsBean.class);
                        if (bean == null) {
                            BringGoodsMoneyActivity.start(WebActivity2.this);
                        }else if ("1".equals(bean.type)){
                            ProductInfo info = new ProductInfo(bean);
                            BringGoodsMoneyActivity.start(WebActivity2.this,null,info,null);
                        }else if ("2".equals(bean.type)){
                            ServiceInfo info = new ServiceInfo(bean);
                            BringGoodsMoneyActivity.start(WebActivity2.this,null,null,info);
                        }
                        return true;
                    } else if (url.startsWith("app://toAppSZDGSuccess")) {
                        isPublishSuccess = true;
                        return true;
                    }else if (url.startsWith("app://toAppSZDGmall")){
                        TTConfig.openMallMain(getContext());
                        return true;
                    }else if (url.startsWith("app://toHotCargo")){
                        TTConfig.openRecommendGoods(getContext());
                        return true;
                    }
                } catch (Exception e) {//防止crash (如果手机上没有安装处理某个scheme开头的url的APP, 会导致crash)
                    return true;//没有安装该app时，返回true，表示拦截自定义链接，但不跳转，避免弹出上面的错误页面
                }
                // TODO Auto-generated method stub
                //返回值是true的时候控制去WebView打开，为false调用系统浏览器或第三方浏览器
                view.loadUrl(url);
                return true;
            }
        });
        mWebView.setWebChromeClient(chromeClient = new WebChromeClient());
    }

    private void showShareDialog() {
        new TopicShareDialog().show(getSupportFragmentManager(), TopicShareDialog.SHARE_MY_LEVEL_UP, "", R.mipmap.tt_img_share_logo);
    }

    @Override
    protected void registerListener() {

    }

    public static void newInstanceResult(Activity activity, String title, String url) {
        Intent intent = new Intent(activity, WebActivity2.class);
        intent.putExtra(WEB_TITLE_KEY, title);
        intent.putExtra(WEB_URL_KEY, url);
        activity.startActivityForResult(intent, 20);
    }

    public static void newInstance(Context activity, String title, String url) {
        Intent intent = new Intent(activity, WebActivity2.class);
        intent.putExtra(WEB_TITLE_KEY, title);
        intent.putExtra(WEB_URL_KEY, url);
        activity.startActivity(intent);
    }

    public static void newInstance(Context activity, String title, String url, boolean isBlackBackground) {
        Intent intent = new Intent(activity, WebActivity2.class);
        intent.putExtra(WEB_TITLE_KEY, title);
        intent.putExtra(WEB_URL_KEY, url);
        intent.putExtra(WEB_VIEW_BLACK_KEY, isBlackBackground);
        activity.startActivity(intent);
    }

    public static void newInstance(Context activity, String title, String url, boolean isBlackBackground, boolean titleBlack) {
        Intent intent = new Intent(activity, WebActivity2.class);
        intent.putExtra(WEB_TITLE_KEY, title);
        intent.putExtra(WEB_URL_KEY, url);
        intent.putExtra(WEB_VIEW_BLACK_KEY, isBlackBackground);
        intent.putExtra(WEB_TITLE_STYLE, titleBlack);
        activity.startActivity(intent);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_web);
        initialize();
        initData();
    }

    private void initialize() {
        TTVideoActUtils.addTTActivity(this);
//        StatusBarUtil.translucentStatusBar(this, true, false);
        //重新计算view留出虚拟按键显示区域
//        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mRlTitle = findViewById(R.id.rl_title);
        mTvTitle = findViewById(R.id.tv_title);
        mWebView = findViewById(R.id.webview);
        mLlBack = findViewById(R.id.ll_back);
        ivClose = findViewById(R.id.iv_close);
        fullVideo = findViewById(R.id.full_video);
        mLlBack.setOnClickListener(this);
        ivClose.setOnClickListener(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mWebView != null) {
            try {
                mWebView.getClass().getMethod("onPause").invoke(mWebView, (Object[]) null);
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
                mWebView.getClass().getMethod("onResume").invoke(mWebView, (Object[]) null);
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
        Log.e("goods", "关闭");
        TTVideoActUtils.removeActivity(this);
        if (mWebView != null) {
            mWebView.setWebChromeClient(null);
            mWebView.setWebViewClient(null);
            mWebView.getSettings().setJavaScriptEnabled(false);
            mWebView.clearHistory();
            mWebView.clearCache(true);
            mWebView.removeAllViews(); // clearView() should be changed to loadUrl("about:blank"), since clearView() is deprecated now
//            mWebView.freeMemory();
            mWebView.destroy();
//            mWebView.pauseTimers();
            mWebView = null; // Note that mWebView.destroy() and mWebView = null do the exact same thing
        }
    }

    @Override
    public void onBackPressed() {
        if (onBack()){
            return;
        }
        if (isPublishSuccess) {
            setResult(RESULT_OK);
        }
        super.onBackPressed();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ll_back) {
            if (!onBack()){
                finish();
            }
        }else if (id == R.id.iv_close){
            finish();
        }
    }

    private boolean onBack(){
        if (mWebView!=null && mWebView.canGoBack()) {
            mWebView.goBack();
            return true;
        }
        return false;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_FILE && chromeClient!=null){
            Uri result = data == null || resultCode != RESULT_OK ? null : data.getData();
            if (chromeClient.filePathCallback2 != null) {
                onActivityResultAboveL(requestCode, resultCode, data);
            } else if (chromeClient.filePathCallback != null) {
                chromeClient.filePathCallback.onReceiveValue(result);
                chromeClient.filePathCallback = null;
            }
        }
    }

    private void onActivityResultAboveL(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_CODE_PICK_FILE) {
            return;
        }
        Uri[] results = null;
        if (resultCode == Activity.RESULT_OK) {
            if (data == null) {
            } else {
                String dataString = data.getDataString();
                ClipData clipData = data.getClipData();
                if (clipData != null) {
                    results = new Uri[clipData.getItemCount()];
                    for (int i = 0; i < clipData.getItemCount(); i++) {
                        ClipData.Item item = clipData.getItemAt(i);
                        results[i] = item.getUri();
                        Log.e(TAG, "onActivityResultAboveL: " + results[i].getPath());
                    }
                }
                if (dataString != null)
                    results = new Uri[]{Uri.parse(dataString)};
                Log.e(TAG, "onActivityResultAboveL: " + results.length);
            }
        }
        chromeClient.filePathCallback2.onReceiveValue(results);
        chromeClient.filePathCallback2 = null;
        return;
    }

    public class WebChromeClient extends android.webkit.WebChromeClient {

        ValueCallback<Uri> filePathCallback;
        ValueCallback<Uri[]> filePathCallback2;


        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (mWebView.progressbarVisible) {
                if (newProgress == 100) {
                    mWebView.progressbar.setVisibility(View.GONE);
                } else {
                    if (mWebView.progressbar.getVisibility() == View.GONE)
                        mWebView. progressbar.setVisibility(View.VISIBLE);
                    mWebView.progressbar.setProgress(newProgress);
                }
            }
            super.onProgressChanged(view, newProgress);
        }

        @Override
        public void onHideCustomView() {
            //退出全屏
            //移除全屏视图并隐藏
            fullVideo.removeAllViews();
            fullVideo.setVisibility(View.GONE);
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);//设置竖屏
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);//清除全屏
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            //进入全屏
            fullVideo.setVisibility(View.VISIBLE);
            fullVideo.addView(view);
//            fullVideo.bringToFront();
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);//设置横屏
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);//设置全屏
        }

        public void openFilerChooser(ValueCallback<Uri> uploadMsg) {
            filePathCallback = uploadMsg;
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
        }

        public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType) {
            filePathCallback = uploadMsg;
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_PICK);
            intent.setType(acceptType);
            startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
        }

        public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType, String capture) {
            filePathCallback = uploadMsg;
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_PICK);
            intent.setType(acceptType);
            startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @Override
        public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
            this.filePathCallback2 = filePathCallback;
            if (fileChooserParams.getAcceptTypes()!=null && fileChooserParams.getAcceptTypes().length>0){
                Intent intent = new Intent();
                intent.setAction(Intent.ACTION_PICK);
                intent.setType(fileChooserParams.getAcceptTypes()[0]);
                startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
            }
            return true;
        }
    }
}
