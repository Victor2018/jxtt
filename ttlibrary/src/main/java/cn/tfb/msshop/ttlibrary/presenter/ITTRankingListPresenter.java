package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTRankingListPresenter extends BasePresenter {

    void getDataList(boolean isMore);
}
