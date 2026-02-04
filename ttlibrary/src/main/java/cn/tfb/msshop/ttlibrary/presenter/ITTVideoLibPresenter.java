package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTVideoLibPresenter extends BasePresenter {

    void postVideoDeleteWatermark(String url);

    void postVideoLibList(boolean isMore);

    void postVideoLibTabList(int tagsId, boolean isMore);
}
