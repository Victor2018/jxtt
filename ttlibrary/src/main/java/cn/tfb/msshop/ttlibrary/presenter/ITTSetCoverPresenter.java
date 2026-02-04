package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;

public interface ITTSetCoverPresenter extends BasePresenter {

    void init(long startTime, long stopTime);

    void getThumbnail(TCVideoEditerWrapper.ThumbnailBitmapInfo info, int index);

    void saveCover();
}
