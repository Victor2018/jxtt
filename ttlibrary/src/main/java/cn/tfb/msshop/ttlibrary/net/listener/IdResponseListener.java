package cn.tfb.msshop.ttlibrary.net.listener;

public interface IdResponseListener<T> {
    void onSuccess(T t, int position);

    void onFail(String retMsg, String retCode, int position);
}
