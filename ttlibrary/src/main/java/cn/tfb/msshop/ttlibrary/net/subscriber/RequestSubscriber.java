package cn.tfb.msshop.ttlibrary.net.subscriber;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.TextUtils;
import android.util.Log;

import com.hjq.toast.ToastUtils;
import com.mvp.base.bean.RequestEntity;

import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/6/6)
 */
public class RequestSubscriber<T>  implements Observer<RequestEntity<T>> {

    IResponseListener mListener;
    Context mContext;
    boolean isShowDialog = true;
    private LoadingDialog mLoadingDialog;

    public RequestSubscriber(Context context, boolean isShowDialog, IResponseListener<T> listener) {
        this.mContext = context;
        this.mListener = listener;
        this.isShowDialog = isShowDialog;
        mLoadingDialog = PromptHelper.getLoadingDialog(mContext, "加载中...");
        if (isShowDialog) {
            mLoadingDialog.show();
        }
    }

    public RequestSubscriber(Context context, IResponseListener<T> listener) {
        this.mContext = context;
        this.mListener = listener;
        mLoadingDialog = PromptHelper.getLoadingDialog(mContext, "加载中...");
        mLoadingDialog.show();
    }

    @Override
    public void onError(Throwable e) {
        if (isShowDialog) {
            mLoadingDialog.dismiss();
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
            mLoadingDialog.dismiss();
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
                mListener.onSuccess(t.getSmId());
                return;
            }
            mListener.onSuccess(t.getData());
            return;
        }

        mListener.onFail(t.getRetMsg(),t.getRetCode());
    }
}
