package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTMapVideoPresenter extends BasePresenter {

    void getMapVideoAllList(boolean isMore, boolean isLoading, int type, double longitude, double latitude, String address,int streetId);

    void shareMapVideoWechat(String address);
    void shareMapVideoOther(String address);
}
