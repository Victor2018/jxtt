package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface INearByTouTiaoPresenter extends BasePresenter {

    void getNearbyHeadlineVideoList(boolean isMore);
//    void videoPublish(String videoURL, String coverURL);

}
