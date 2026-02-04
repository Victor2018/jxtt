package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITTVodPlayerView extends BaseView {

    void addVideoLikeSuccess();
    void getVideoShareInfoSuccess(VideoShareInfoEntity entity);

}
