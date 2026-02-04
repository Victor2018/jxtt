package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITTVodPlayerPresenter extends BasePresenter {

    void addVideoLike(String videoId, String type);

    void getVideoShareInfo(String videoId);

    void videoShareStatistics(String videoId);

    void videoDetailStatistics(String ids);

}
