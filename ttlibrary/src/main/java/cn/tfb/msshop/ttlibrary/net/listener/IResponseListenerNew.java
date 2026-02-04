package cn.tfb.msshop.ttlibrary.net.listener;

/**
 * 作者：mogo on 2017/12/5 17:34
 * 邮箱：578491743@qq.com
 */

public interface IResponseListenerNew<T> {
    void onSuccess(T t, String retCode);

    void onFail(String retMsg, String retCode);
}
