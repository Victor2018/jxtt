package cn.tfb.msshop.ttlibrary.view;

import android.view.WindowManager;
import android.widget.FrameLayout;

import com.mvp.base.ui.BaseView;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressView;

public interface IVideoEditerView extends BaseView {

    void showError(String msg, boolean isFinish);

    void showProgress(int progress);

    void dismissProgress();

    void processComplete();

    WindowManager getWindowManager();

    VideoProgressView getProgressView();

    FrameLayout getPlayerLayout();
}
