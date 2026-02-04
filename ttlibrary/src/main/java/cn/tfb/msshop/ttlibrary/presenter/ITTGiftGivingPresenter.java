package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;

public interface ITTGiftGivingPresenter extends BasePresenter {

    void postRecordingImageList();

    void createSignature();

    void loadVideo();

    void addVideo(TXUGCPublishTypeDef.TXPublishParam param, int type);

    void getTabCount(int serviceType, int privateType,int intentType);

    void getTabList(boolean isMore, boolean isLoading, int intentType, int serviceType, int rmsType, int privateType);

    void deleteGiftGiving(int id,int position);
}
