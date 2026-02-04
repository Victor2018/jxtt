package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;

public interface ITTVideoLibView extends BaseView {

    void videoWatermarkSuccess(String videoUrl);

    void videoLibListSuccess(VideoLibListInfo videoLibListInfo,boolean isMore);

    void videoLibTabListSuccess(VideoLibListInfo videoLibListInfo,boolean isMore);
}
