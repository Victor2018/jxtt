package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITouTiaoPresenter extends BasePresenter {
    void checkBlacklist(boolean isShow);
}
