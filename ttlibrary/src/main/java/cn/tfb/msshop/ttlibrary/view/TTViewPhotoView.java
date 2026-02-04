package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public interface TTViewPhotoView extends BaseView {

    void onGetPhotoDetailsSuccess(TTPhotoInfo info);
    void attentionSuccess();
    void setLikeSuccess();
    void delPhotoSuccess();

}
