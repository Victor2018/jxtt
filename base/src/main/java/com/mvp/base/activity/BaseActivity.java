package com.mvp.base.activity;/**
 * Created by fengyin on 7/11/16.
 */

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import com.hjq.toast.ToastUtils;
import com.mvp.base.R;
import com.mvp.base.fragment.BaseFragment;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.ui.BaseView;
import com.mvp.base.util.ActivityAnimation;
import com.mvp.base.util.DialogUtil;
import com.mvp.base.util.Logger;
import com.mvp.base.util.StatusBarUtil;
import com.mvp.base.util.StatusBarUtils;
import com.mvp.base.util.SystemBarTintManager;
import com.mvp.base.util.UmengUtils;
import com.mvp.base.widget.ToolBarView;

import java.util.List;

import me.drakeet.materialdialog.MaterialDialog;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 10:40
 * @package com.mvp.base.activity
 * @description BaseActivity
 * @params
 */

public abstract class BaseActivity<T extends BasePresenter> extends AppCompatActivity implements BaseView, View.OnClickListener {
    public static final String RESULT_FLAG = "flag";

    protected T mBasePresenter;
    protected ToolBarView mToolBar;
    protected FragmentManager mFragmentManager;
    private boolean mCreate = false;
    private Dialog mLoadingDialog;
    protected Context mContext;
    protected Activity mActivity;
//    protected Subscription subscription;
    protected boolean isSetStatusBar = true;

    private OnReceiverCallbackListener mReceiverListener;

    /**
     * 定义一个数据更新广播接收类
     */
    private BroadcastReceiver mBroadcastReceiver;
    class BaseBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mReceiverListener!=null) {
                mReceiverListener.receiverUpdate(intent);
            }
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        mActivity = this;
        mFragmentManager = getSupportFragmentManager();
        int layoutId = getLayoutId();
        setContentView(layoutId);
//        ViewUtils.MIUISetStatusBarLightMode(this,true);
//        ViewUtils.FlymeSetStatusBarLightMode(getWindow(),true);
        initView();
        initToolBar();
        mBasePresenter = createPresenter();
        mCreate = true;
        ActivityManager.getActivityManager().pushActivity(this);
        UmengUtils.initUmeng();
    }

    /**
     * 注册数据更新广播
     */
    protected void registerBoradcastReceiver(String... action) {
        IntentFilter intentFilter = new IntentFilter();
        for (String a : action) {
            intentFilter.addAction(a);
        }

        mBroadcastReceiver = new BaseBroadcastReceiver();
        // 注册广播
        registerReceiver(mBroadcastReceiver, intentFilter);
    }

    /**
     * 设置广播回调监听
     */
    protected void setReceiverListener(OnReceiverCallbackListener receiverListener) {
        this.mReceiverListener=receiverListener;
    }

//    @Override
//    public void setContentView(int layoutResID) {
//        super.setContentView(layoutResID);
//        setStatusBar();
//    }
//
//    protected void setStatusBar() {
//        StatusBarUtil.setColor(this, getResources().getColor(R.color.white), 255);
//    }

    /**
     * 实现一个广播回调监听，只有只类才能实现，用于activity之间刷新界面数据的时候用
     */
    public interface OnReceiverCallbackListener{

        /**
         * 广播刷新数据的时候使用
         * @param intent
         */
        void receiverUpdate(Intent intent);
    }

//    @Override
//    public void onPostCreate(Bundle savedInstanceState, PersistableBundle persistentState) {
//        super.onPostCreate(savedInstanceState, persistentState);
//        if (isSetStatusBar) {
////            setStatusBar();
//        }
//    }

    protected void setStatusBar() {
        StatusBarUtils.StatusBarLightMode(this);
    }

    protected void setTranslucentForImageViewInFragment() {
        StatusBarUtil.setTranslucentForImageViewInFragment(this, null);
    }

    protected void setTransparent() {
        StatusBarUtil.setTransparent(this);
    }

    public void setStatusBar(ViewGroup view, int color) {
        View mstatusBarView = new View(this);
        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                StatusBarUtils.getStatusBarHeight(this));
        mstatusBarView.setBackgroundColor(this.getResources().getColor(color));
        mstatusBarView.setLayoutParams(lp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            //透明状态栏
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            //透明导航栏
            //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            getWindow().setStatusBarColor(getResources().getColor(R.color.transparent));
            //ViewGroup contentView = (ViewGroup) activity.findViewById(android.R.id.content);
            view.addView(mstatusBarView, 0);
        }else  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            //getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);

            SystemBarTintManager tintManager = new SystemBarTintManager(this);
            tintManager.setStatusBarTintColor(getResources().getColor(R.color.transparent));
            tintManager.setStatusBarTintEnabled(true);
            view.addView(mstatusBarView, 0);
        }
    }

    protected abstract T createPresenter();

    @Override
    protected void onResume() {
        super.onResume();
        if (mCreate) {
            initData();
            registerListener();
            mCreate = false;
        }
        if (mBasePresenter != null) {
            mBasePresenter.onResume();
        }
        UmengUtils.onResumeToActivity(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        UmengUtils.onPauseToActivity(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mBasePresenter != null) {
            mBasePresenter.onDestroy();
        }

        //销毁监听
        if (mBroadcastReceiver != null) {
            unregisterReceiver(mBroadcastReceiver);
        }

        unsubscribe();
        ActivityManager.getActivityManager().popActivity(this);
    }

    protected void unsubscribe() {
//        if (subscription != null && !subscription.isUnsubscribed()) {
//            subscription.unsubscribe();
//        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent intent = new Intent();
                intent.putExtra(RESULT_FLAG, false);
                setResult(RESULT_OK, intent);
                finish();
                ActivityAnimation.PullLeftPushRight(BaseActivity.this);
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     *
     * @return
     */
    protected abstract int getLayoutId();

    /**
     *
     */
    protected abstract void initView();

    /**
     *
     */
    protected abstract void initToolBar();

    /**
     *
     */
    protected abstract void initData();

    /**
     *
     */
    protected abstract void registerListener();

    /**
     * Show message in logcat in info level.
     *
     * @param msg
     */
    public void Logi(String msg) {
        Logger.getInstance().Logi(msg);
    }

    public void Logi(String tag, String msg) {
        Logger.getInstance().Logi(tag, msg);
    }

    /**
     * Show message in logcat.
     *
     * @param msg   The showing message.
     * @param level @Constants.DEBUG_LEVEL_INFO,
     * @Constants.DEBUG_LEVEL_ERROR,
     * @Constants.DEBUG_LEVEL_WARNING,
     * @Constants.DEBUG_LEVEL_VERBOSE,
     * @Constants.DEBUG_LEVEL_DEBUG,
     */
    public void Log(String msg, int level) {
        Logger.getInstance().Log(msg, level);
    }


    public void Log(String tag, String msg, int level) {
        Logger.getInstance().Log(tag, msg, level);
    }

    public void showAlert(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
//                Toast.makeText(BaseActivity.this, msg, Toast.LENGTH_LONG).show();
                final MaterialDialog dialog = new MaterialDialog(BaseActivity.this);
                dialog.setMessage(msg);
                dialog.setPositiveButton(getString(R.string.ok), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                dialog.show();
            }
        });
    }

    @Override
    public void toast(final String msg) {
        runOnUiThread(new Runnable() {
                          @Override
                          public void run() {
                              ToastUtils.show(msg);
//                              ToastBlack.showText(BaseActivity.this, msg, false);
                          }
                      });
    }

    @Override
    public void alert(String msg) {
        showAlert(msg);
    }

    @Override
    public void showProgress(final String msg) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String m = msg;
                if (TextUtils.isEmpty(m)) {
                    m = "正在加载";
                }
                mLoadingDialog = DialogUtil.createLoadingDialog(BaseActivity.this, m);
                mLoadingDialog.setCanceledOnTouchOutside(false);
                mLoadingDialog.show();
            }
        });
    }

    @Override
    public void hideProgress() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(mLoadingDialog != null){
                    mLoadingDialog.dismiss();
                    mLoadingDialog = null;
                }
            }
        });
    }

    @Override
    public void showRequestFail() {
        alert(getString(R.string.reqeust_fail));
    }

    @Override
    public void onClick(View v) {

    }

    public void startActivity(Context packageContext, Class cls){
        Intent intent = new Intent(packageContext, cls);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        List<Fragment> fragments = getSupportFragmentManager().getFragments();
        if (fragments != null && fragments.size()>0){
            boolean isIntercept = false;
            for (Fragment fragment : fragments) {
                if (fragment instanceof BaseFragment){
                    isIntercept = isIntercept || ((BaseFragment) fragment).onBackPressed();
                }
            }
            if (isIntercept)
            return;
        }
        super.onBackPressed();
        finish();
        ActivityAnimation.PullLeftPushRight(this);
    }

    @Override
    public void alertRequestSuccess() {
        alert(getString(R.string.request_success));
    }

    /**
     * @Title: setStatusBarTint
     * @Description: TODO(设置状态栏)
     * @param activity
     * @return void
     */
    protected void setStatusBarTint(Activity activity) {
        setStatusBarTint(activity,
                activity.getResources().getColor(R.color.toolbar_bg));
    }

    /**
     * @Title: setStatusBarTint
     * @Description: TODO(设置一体化状态栏颜色)
     * @param activity
     * @param color
     * @return void 返回类型
     * @throws
     */
    protected void setStatusBarTint(Activity activity, int color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            setTranslucentStatus(activity, true);
            SystemBarTintManager mTintManager = new SystemBarTintManager(
                    activity);
            mTintManager.setStatusBarTintEnabled(true);
            mTintManager.setStatusBarTintColor(color);
        }
    }

    @TargetApi(19)
    private void setTranslucentStatus(Activity activity, boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParams = win.getAttributes();
        final int bits = WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS;
        if (on) {
            winParams.flags |= bits;
        } else {
            winParams.flags &= ~bits;
        }
        win.setAttributes(winParams);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (isShouldHideInput(v, ev)) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
            return super.dispatchTouchEvent(ev);
        }
        // 必不可少，否则所有的组件都不会有TouchEvent了
        if (getWindow().superDispatchTouchEvent(ev)) {
            return true;
        }
        return onTouchEvent(ev);
    }

    public  boolean isShouldHideInput(View v, MotionEvent event) {
        if (v != null && (v instanceof EditText)) {
            int[] leftTop = { 0, 0 };
            //获取输入框当前的location位置
            v.getLocationInWindow(leftTop);
            int left = leftTop[0];
            int top = leftTop[1];
            int bottom = top + v.getHeight();
            int right = left + v.getWidth();
            if (event.getX() > left && event.getX() < right
                    && event.getY() > top && event.getY() < bottom) {
                // 点击的是输入框区域，保留点击EditText的事件
                return false;
            } else {
                return true;
            }
        }
        return false;
    }

    protected void sendBroadcast(String action) {
        sendBroadcast(new Intent(action));
    }

    @Override
    public Context getContext() {
        return this;
    }
}
