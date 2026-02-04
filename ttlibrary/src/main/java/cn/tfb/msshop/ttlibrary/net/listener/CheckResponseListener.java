package cn.tfb.msshop.ttlibrary.net.listener;

import cn.tfb.msshop.ttlibrary.net.entity.BaseEntity;
import cn.tfb.msshop.ttlibrary.net.entity.JavaRequestEntity;

/**
 * @author AJY
 * @date 2019/8/30
 * @description
 */
public interface CheckResponseListener<T> {
    void onSuccess(BaseEntity<T> t);

    void onFail(String retMsg, String retCode);
}
