package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface IBGMListPresenter extends BasePresenter {

    void getBgmList(String name, boolean isMore);

}
