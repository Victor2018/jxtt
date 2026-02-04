package cn.tfb.msshop.ttlibrary.net.listener;

public interface IMyResponseListener<T> {
    void onSuccess(T t, boolean isMore);

    void onFail(String retMsg, String retCode, boolean isMore);
}
