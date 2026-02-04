package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;
import com.tencent.rtmp.ui.TXCloudVideoView;
import com.tencent.ugc.TXRecordCommon;

public interface IUCGVideoRecordView extends BaseView {

    void recordProgress(long l);

    void setRecordTime(long l);

    void onRecording();

    void onRecordPause();

    void onProgressClip();

    void recordComplete(TXRecordCommon.TXRecordResult result);

    void onRecordReset();

    void progressDelLast();

    void progressRest();

    TXCloudVideoView getVideoView();

    void recordTooSmall();

    void recordTooLarge();

    void beforComplete();

    void recordCompleteError();

    void showCloseDialog();
}
