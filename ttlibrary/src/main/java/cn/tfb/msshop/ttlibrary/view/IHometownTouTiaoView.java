package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface IHometownTouTiaoView extends BaseView {

    void getHeadlineVideoListSuccess(List<TTVideoInfo> videoInfoList,int pageNo, boolean isMore);
    void getHeadlineVideoListFail(String retCode, boolean isMore);

    void getLatelyListSuccess(HometownCircleData data);
    void getLatelyListFail(String msg);

    void getTownVideoListSuccess(List<TTVideoInfo> list,int type);

}
