package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;

import java.util.List;

public interface ITTSetCoverView extends BaseView {

    void smallThumbnailResult(List<TCVideoEditerWrapper.ThumbnailBitmapInfo> list);

    void smallThumbnailResult(TCVideoEditerWrapper.ThumbnailBitmapInfo info);

    void bigThumbnailResult(byte[] bytes, String imgPath, boolean isPicList);

    void thumbnailError();

    void startGetBigImg();

    void saveCover(String path);

    void saveError(String msg);
}
