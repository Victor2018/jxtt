package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface IBGMNewPresenter extends BasePresenter {

    void getBgmRecommendList(boolean isMore);

    void getBgmList();

    void getBgmTabList(int listSts, boolean isMore,boolean isLoading);

    void getSearchBgmList(String name, boolean isMore);
}
