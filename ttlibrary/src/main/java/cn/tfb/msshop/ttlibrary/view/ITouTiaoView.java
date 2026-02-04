package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.TTRankImageBean;
import cn.tfb.msshop.ttlibrary.entity.TTSystemConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCKeyInfo;
import cn.tfb.msshop.ttlibrary.entity.UserPersonalInfoData;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITouTiaoView extends BaseView {

    void uploadProgress(int publishId, int progress);

    void startUploadVideo(TTVideoInfo info);

    void checkBlacklistSuccess(TTUserAccount entity);
    void checkBlacklistFail();

    void onTopResult(List<HomeTownCountBean> list);

    void getTownVideoListSuccess(List<TTVideoInfo> list,int type);

    void setHomeAddressSuccess(String address, boolean isGet);
    void setHomeAddressFailed(String msg);

    void getTTSystemConfigSuccess(TTSystemConfig config);

    void getUserLevelUpdateInfoSuccess(TTUserLevelUpdateInfo info);

    void showLiftTab();

    void setRankImage(TTRankImageBean bean);
}