package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.MusicEntity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/5)
 */
public interface ISelectBgMusicView extends BaseView {

    void getMusicListSuccess(List<MusicEntity> entities);
    void getMusicListFail();

    int getPage();
}
