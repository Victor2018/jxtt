package cn.tfb.msshop.ttlibrary.net.listener;

public interface IBeanResponseListener<T,K> {
    void onSuccess(T t, K k);

    void onFail(K k, String retMsg, String retCode);
}
