package cn.tfb.msshop.ttlibrary.view;

import android.content.Context;

import com.amap.api.maps.model.VisibleRegion;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.AnnouncementReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.entity.FindUserInSquareReq;
import cn.tfb.msshop.ttlibrary.entity.GiftDetailReq;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvListReq;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareAdReq;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigReq;
import cn.tfb.msshop.ttlibrary.entity.SquareOnlineCountReq;
import cn.tfb.msshop.ttlibrary.entity.SquareShopReq;
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Req;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareReq;
import cn.tfb.msshop.ttlibrary.entity.WinningListReq;

public interface ISquareView {
    void openLife(boolean open);
    Context getContext();
    void setNewUserGiftInfo(ProductInfo info);
    void showAnnouncementData(final AnnouncementReq data, String msg);
    void OnCheckBlack(CheckBlackReq data, String msg,int type);
    void OnSquareAd(SquareAdReq data, String msg);
    void OnFindUserInSquare(FindUserInSquareReq data, String msg);
    void OnGiftDetail(GiftDetailReq data, String msg);
    void OnGiftRecvList(GiftRecvListReq data, String msg);
    void OnSquareConfig(SquareConfigReq data, String msg);
    void OnSquareOnlineCount(SquareOnlineCountReq data, String msg);
    void showSquareShopData(SquareShopReq data, String msg);
    void showStickVideoInfoTop5Data(final StickVideoInfoTop5Req data, String msg);
    void showVideoSquareData(VideoSquareReq data, String msg);

    void showLoadingDialog();

    void hideLoadingDialog();
    void addRequestVideoSquareCount();
    SquareConfigInfo getConfig(String key);

    VisibleRegion getVisiblePoint();

    void playTipVoice(String fileName);

    void clearMarker();

    boolean isAdded();

    void onDanmakuListResult(List<TTDanmakuInfo> list);

    void onSquareStyleConfigResult(SquareConfigEntity entity);
}
