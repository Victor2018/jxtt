package cn.tfb.msshop.ttlibrary.net.subscriber;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.TextUtils;
import android.util.Log;

import com.hjq.toast.ToastUtils;
import com.mvp.base.bean.RequestEntity;

import cn.tfb.msshop.ttlibrary.net.listener.IResponseListenerNew;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

/**
 * 作者：mogo on 2017/12/5 17:39
 * 邮箱：578491743@qq.com
 */

public class RequestSubscriberNew<T> implements Observer<RequestEntity<T>> {

    IResponseListenerNew mListener;
    Context mContext;
    boolean isShowDialog = true;

    public RequestSubscriberNew(Context context, boolean isShowDialog, IResponseListenerNew<T> listener) {
        this.mContext = context;
        this.mListener = listener;
        this.isShowDialog = isShowDialog;
        if (isShowDialog) {
            PromptHelper.showLoadingDialog(mContext, "玩命加载中...");
        }
    }

    public RequestSubscriberNew(Context context, IResponseListenerNew<T> listener) {
        this.mContext = context;
        this.mListener = listener;
        PromptHelper.showLoadingDialog(mContext, "玩命加载中...");
    }

    @Override
    public void onError(Throwable e) {
        if (isShowDialog) {
            PromptHelper.dismissLoadingDialog();
        }
        Log.e("tag", "request error:" + e.getMessage());
        if (!isNetWorkConnected(mContext)) {
            mListener.onFail("当前网络不可用,请检查您的网络设置","");
            return;
        }

        mListener.onFail("服务器繁忙，请稍后再试！","");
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
    public void onNext(RequestEntity<T> t) {
        if (isShowDialog) {
            PromptHelper.dismissLoadingDialog();
        }
        if (!isNetWorkConnected(mContext)) {
            mListener.onFail("当前网络不可用,请检查您的网络设置","");
            return;
        }

        if ("4444".equals(t.getRetCode())) { // 登录失效
            ToastUtils.show("登录失效，请重新登录");
            return;
        }

        if ("0000".equals(t.getRetCode())) {
            if (!TextUtils.isEmpty(t.getSmId())) {
                mListener.onSuccess(t.getSmId(),t.getRetCode());
                return;
            }
            mListener.onSuccess(t.getData(),t.getRetCode());
            return;
        }

        if ("4013".equals(t.getRetCode())) {
            mListener.onSuccess(t.getData(),t.getRetCode());
            return;
        }

        if ("4015".equals(t.getRetCode())) { // 登录失效
            mListener.onSuccess(t.getData(),t.getRetCode());
            return;
        }

        mListener.onFail(t.getRetMsg(),t.getRetCode());
    }
}