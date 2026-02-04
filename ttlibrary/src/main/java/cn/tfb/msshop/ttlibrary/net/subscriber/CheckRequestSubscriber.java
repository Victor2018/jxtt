package cn.tfb.msshop.ttlibrary.net.subscriber;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.hjq.toast.ToastUtils;

import java.lang.ref.SoftReference;

import cn.tfb.msshop.ttlibrary.net.entity.BaseEntity;
import cn.tfb.msshop.ttlibrary.net.entity.JavaRequestEntity;
import cn.tfb.msshop.ttlibrary.net.listener.CheckResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

/**
 * @author AJY
 * @date 2019/8/30
 * @description
 */
public class CheckRequestSubscriber<T> implements Observer<BaseEntity<T>> {
    SoftReference<CheckResponseListener<T>> mListener;
    SoftReference<Context> mContext;
    boolean isShowDialog = true;

    public CheckRequestSubscriber(Context context, boolean isShowDialog, CheckResponseListener<T> listener) {
        this.mContext = new SoftReference<>(context);
        this.mListener = new SoftReference<>(listener);
        this.isShowDialog = isShowDialog;
        if (isShowDialog) {
            PromptHelper.showLoadingDialog(mContext.get(), "玩命加载中...");
        }
    }

    public CheckRequestSubscriber(Context context, CheckResponseListener<T> listener) {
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
                    mListener.get().onFail("当前网络不可用,请检查您的网络设置", "");
                }
                return;
            }
            if(mListener.get() != null) {
                mListener.get().onFail("服务器繁忙，请稍后再试！", "");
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
    public void onNext(BaseEntity<T> t) {
        if (isShowDialog) {
            PromptHelper.dismissLoadingDialog();
        }
        if(mContext.get() != null && mListener != null) {
            if (!isNetWorkConnected(mContext.get())) {
                if(mListener.get() != null) {
                    mListener.get().onFail("当前网络不可用,请检查您的网络设置", "");
                }
                return;
            }

                if(mListener.get() != null) {
                    mListener.get().onSuccess(t);
                }
        }
    }
}
