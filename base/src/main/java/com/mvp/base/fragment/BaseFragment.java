package com.mvp.base.fragment;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.hjq.toast.ToastUtils;
import com.mvp.base.R;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.ui.BaseView;
import com.mvp.base.util.DialogUtil;
import com.mvp.base.util.Logger;
import com.mvp.base.util.UmengEventUtils;
import com.mvp.base.widget.ToolBarView;

import java.util.List;

import me.drakeet.materialdialog.MaterialDialog;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (16/8/17)
 */
public abstract class BaseFragment<T extends BasePresenter> extends Fragment implements BaseView {

    protected T mBasePresenter;
    protected ToolBarView mToolBar;
    private Dialog mLoadingDialog;
    protected View mView;
    private FragmentBackListener backListener;
    protected Context mContext;
    protected Activity mActivity;
//    protected Subscription subscription;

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

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if(mView == null) {
            mView = inflater.inflate(getLayoutId(), container, false);
            mView.setFocusable(true);//这个和下面的这个命令必须要设置了，才能监听back事件。
            mView.setFocusableInTouchMode(true);
            mView.setOnKeyListener(backlistener);
            mContext = getActivity();
            mActivity = getActivity();
            mBasePresenter = createPresenter();
            initView();
            initToolBar();
            registerListener();
            initData();
        } else {
            ((BasePresenterImpl)mBasePresenter).setView(this);
        }

        return mView;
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
        getActivity().registerReceiver(mBroadcastReceiver, intentFilter);
    }

    /**
     * 设置广播回调监听
     */
    public void setReceiverListener(OnReceiverCallbackListener receiverListener) {
        this.mReceiverListener=receiverListener;
    }

    /**
     * 实现一个广播回调监听，只有只类才能实现，用于activity之间刷新界面数据的时候用
     * @author ZH-SW-Mengyf
     * @version 1.0.0
     */
    public interface OnReceiverCallbackListener{

        /**
         * 广播刷新数据的时候使用
         * @param intent
         */
        void receiverUpdate(Intent intent);
    }

    /**
     * fragment物理返回键回调事件
     */
    public interface FragmentBackListener {
        void  onbackForward();
    }

    /**
     * 监听物理返回键
     */
    private View.OnKeyListener backlistener = new View.OnKeyListener() {
        @Override
        public boolean onKey(View view, int i, KeyEvent keyEvent) {
            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                if (i == KeyEvent.KEYCODE_BACK) {  //表示按返回键 时的操作
                    if (backListener != null) {
                        backListener.onbackForward();
                        return true;
                    }
                }
            }
            return false;
        }
    };

    /**
     * 设置物理返回键监听事件
     * @param backListener
     */
    public void setBackListener(FragmentBackListener backListener) {
        this.backListener = backListener;
    }

    protected abstract void initView();

    /**
     *
     * @return
     */
    protected abstract int getLayoutId();

    protected abstract T createPresenter();

    @Override
    public void onResume() {
        super.onResume();
        Logger.getInstance().Logi("onResume");
        UmengEventUtils.onResume(getContext());
        if (mBasePresenter != null) {
            mBasePresenter.onResume();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Logger.getInstance().Logi("onPause");
        UmengEventUtils.onPause(getContext());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logger.getInstance().Logi("onDestroy");
        if (mBasePresenter != null) {
            mBasePresenter.onDestroy();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Logger.getInstance().Logi("onDestroyView");
        unsubscribe();
        //销毁监听
        if (mBroadcastReceiver != null) {
            getActivity().unregisterReceiver(mBroadcastReceiver);
        }
    }

    protected void unsubscribe() {
//        if (subscription != null && !subscription.isUnsubscribed()) {
//            subscription.unsubscribe();
//        }
    }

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

    public void showToast(final String msg) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
//                Toast.makeText(BaseActivity.this, msg, Toast.LENGTH_LONG).show();
                final MaterialDialog dialog = new MaterialDialog(getActivity());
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
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ToastUtils.show(msg);
//                ToastBlack.showText(getActivity(), msg, false);
            }
        });
    }

    @Override
    public void showProgress(final String msg) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String m = msg;
                if (TextUtils.isEmpty(m)) {
                    m = "正在加载";
                }
                mLoadingDialog = DialogUtil.createLoadingDialog(getActivity(), m);
                mLoadingDialog.setCanceledOnTouchOutside(false);
                mLoadingDialog.show();
            }
        });
    }

    @Override
    public void hideProgress() {
        getActivity().runOnUiThread(new Runnable() {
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
        toast(getString(R.string.reqeust_fail));
    }


    public void startActivity(Context packageContext, Class cls){
        Intent intent = new Intent(packageContext, cls);
        startActivity(intent);
    }

    @Override
    public void alert(String msg) {
        showToast(msg);
    }

    @Override
    public void alertRequestSuccess() {

    }

    protected void sendBroadcast(String action) {
        getActivity().sendBroadcast(new Intent(action));
    }

    @Override
    public Context getContext() {
        return getActivity();
    }

    public boolean onBackPressed() {
        boolean isIntercept = false;
        List<Fragment> fragments = getChildFragmentManager().getFragments();
        if (fragments != null && fragments.size()>0){
            for (Fragment fragment : fragments) {
                if (fragment instanceof BaseFragment){
                    isIntercept = isIntercept || ((BaseFragment) fragment).onBackPressed();
                }
            }
        }
        return isIntercept;
    }
}
