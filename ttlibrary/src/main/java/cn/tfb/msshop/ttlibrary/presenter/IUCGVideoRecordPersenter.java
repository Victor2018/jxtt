package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

import java.util.List;

public interface IUCGVideoRecordPersenter extends BasePresenter {

    void startCameraPreview();

    void stopCameraPreview();

    void switchRecord();

    void pauseRecord();

    void stopRecord();

    void delVideo();


    void setVideoParts(List<Integer> list);

    void recordCompate();

    void releaseRecord();

    void backPressed();

    void switchCamera();

    void recover();

    void back();

}
