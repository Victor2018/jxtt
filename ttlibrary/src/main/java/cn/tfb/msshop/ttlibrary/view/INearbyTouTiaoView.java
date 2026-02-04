package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface INearbyTouTiaoView extends BaseView {

    void getNearbyHeadlineVideoListSuccess(List<TTVideoInfo> videoInfoList, boolean isMore);
    void getNearbyHeadlineVideoListFail(boolean isMore);
//    void videoPublishSuccess(String videoURL, String coverURL);
//    void videoPublishFail();

    String getLat();
    String getLon();
//    TXUGCPublishTypeDef.TXPublishParam getParam();
    String getFirstVideoTime(boolean isMore);
}
