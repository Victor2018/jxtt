package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

import java.util.ArrayList;

public interface IVideoEditerPresenter extends BasePresenter {


    void init(boolean isPicList, ArrayList<String> picList, boolean isAll, int type, int bitrate, int resolution, String videoPath, String coverPath);

    void preprocessVideo(boolean isAll);

    void next();

}
