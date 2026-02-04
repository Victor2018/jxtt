package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface IMineTouTiaoView extends BaseView {

    void getMySearchListSuccess(MineVideoEntity videoInfoList);
    void getMySearchListListFail();
    void videoDeleteSuccess();

    int getPage();
}
