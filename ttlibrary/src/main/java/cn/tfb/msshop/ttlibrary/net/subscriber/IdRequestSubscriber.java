package cn.tfb.msshop.ttlibrary.net.subscriber;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.hjq.toast.ToastUtils;

import java.lang.ref.SoftReference;

import cn.tfb.msshop.ttlibrary.net.entity.JavaRequestEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

public class IdRequestSubscriber<T> implements Observer<JavaRequestEntity<T>> {
    SoftReference<IdResponseListener<T>> mListener;
    SoftReference<Context> mContext;
    boolean isShowDialog = true;
    private int position=-1;


    public IdRequestSubscriber(Context context, boolean isShowDialog,int position, IdResponseListener<T> listener) {
        this.mContext = new SoftReference<>(context);
        this.mListener = new SoftReference<>(listener);
        this.isShowDialog = isShowDialog;
        this.position = position;
        if (isShowDialog) {
            PromptHelper.showLoadingDialog(mContext.get(), "玩命加载中...");
        }
    }

    public IdRequestSubscriber(Context context, boolean isShowDialog, IdResponseListener<T> listener) {
        this.mContext = new SoftReference<>(context);
        this.mListener = new SoftReference<>(listener);
        this.isShowDialog = isShowDialog;
        if (isShowDialog) {
            PromptHelper.showLoadingDialog(mContext.get(), "玩命加载中...");
        }
    }

    public IdRequestSubscriber(Context context, IdResponseListener<T> listener) {
        this.mContext = new SoftReference<>(context);
        this.mListener = new SoftReference<>(listener);
        PromptHelper.showLoadingDialog(mContext.get(), "玩命加载中...");
    }

    @Override
    public void onError(Throwable e) {
        if (isShowDialog) {
            PromptHelper.dismissLoadingDialog();
        }
        if(mContext.get() != null) {
            Log.e("tag", "request error:" + e.getMessage());
            if (!isNetWorkConnected(mContext.get())) {
                if(mListener.get() != null) {
                    mListener.get().onFail("当前网络不可用,请检查您的网络设置", "",position);
                }
                return;
            }
            if(mListener.get() != null) {
                mListener.get().onFail("服务器繁忙，请稍后再试！", "",position);
            }
        }
    }

    /**
     * 检测网络是否可用
     *
     * @param context
     * @return
     */
    public boolean isNetWorkConnected(Context context) {
        if (context != null) {
            ConnectivityManager mConnectivityManager = (ConnectivityManager) context
                    .getSystemService(Context.CONNECTIVITY_SERVICE);
            @SuppressLint("MissingPermission") NetworkInfo mNetworkInfo = mConnectivityManager
                    .getActiveNetworkInfo();
            if (mNetworkInfo != null) {
                return mNetworkInfo.isAvailable();
            }
        }

        return false;
    }

    @Override
    public void onComplete() {

    }

    @Override
    public void onSubscribe(Disposable d) {

    }

    @Override
    public void onNext(JavaRequestEntity<T> t) {
        if (isShowDialog) {
            PromptHelper.dismissLoadingDialog();
        }
        if(mContext.get() != null && mListener != null) {
            if (!isNetWorkConnected(mContext.get())) {
                if(mListener.get() != null) {
                    mListener.get().onFail("当前网络不可用,请检查您的网络设置", "",position);
                }
                return;
            }

            if ("4444".equals(t.getResultCode())) { // 登录失效
                ToastUtils.show("登录失效，请重新登录");
                return;
            }

            if ("0000".equals(t.getResultCode())) {
                if(mListener.get() != null) {
                    mListener.get().onSuccess(t.getResult(),position);
                }
                return;
            }
        }
        if(mListener.get() != null) {
            mListener.get().onFail(t.getResultMessage(), t.getResultCode(),position);
        }
    }
}
