package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface IMyHeadLinePersenter extends BasePresenter {

    void getMyVideo(boolean isMore, boolean showDialog);

    void delVideo(int videoId);

    void getHomeAddress();

    void checkBlacklist();

}
