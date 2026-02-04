package cn.tfb.msshop.ttlibrary.view;

import android.graphics.Bitmap;
import android.widget.FrameLayout;

import com.mvp.base.ui.BaseView;

import java.io.File;
import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;

public interface ITTVideoEditerView2 extends BaseView {

    void showToast(String msg);

    void showLoadDialog(String msg);

    void dismissLoadDialog();

    void processVideoSuccess();

    void processVideoError(String msg);


    void showCutterMsg(long startTimeMs,long endTimeMs);

    void setCutterViewData(long duration, int imgSize, long startTime, long endTime);

    void onThumbnail(Bitmap bitmap);

    void onThumbnail(List<Bitmap> list);

    FrameLayout showPlayerLayout();

    void videoPlayProgress(long timeMs);

    void setIsPlaying(boolean isPlaying);

    void onGenerateVideoSuccess();

    void onGenerateVideoError(String result);

    void goToPublish(String videoPath,String coverPath,boolean isEditer);

    int getVideoVol();

    int getBgmVol();

    void addPasterToView(File file);

    void savePasterToManager(TCPasterViewInfoManager manager);

    void recoverPasterFromManager(TCPasterViewInfoManager manager);

    void onPasterListResult(List<TTVideoPasterInfo> list);

}
