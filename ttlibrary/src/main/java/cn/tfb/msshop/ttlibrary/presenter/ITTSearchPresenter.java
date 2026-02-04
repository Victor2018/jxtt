package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTSearchPresenter extends BasePresenter {

    void getSearchAllList(boolean isMore);

    void getSearchHotList(boolean isMore);

    void getSearchReulstList(boolean isMore, String content,int type);
}
