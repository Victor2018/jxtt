package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.MusicEntity;

public interface IBGMListView extends BaseView {

    void getMusicListSuccess(List<MusicEntity> list, boolean isMore);
    void getMusicListFail(boolean isMore);
}
