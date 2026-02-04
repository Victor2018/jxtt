package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface IMineTouTiaoPresenter extends BasePresenter {

    void getMySearchList();
    void videoDelete(int videoId);

}
