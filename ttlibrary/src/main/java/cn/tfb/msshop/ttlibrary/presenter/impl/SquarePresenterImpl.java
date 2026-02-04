package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.location.Location;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.maps.model.VisibleRegion;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.AnnouncementReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackParm;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.entity.FindUserInSquareParm;
import cn.tfb.msshop.ttlibrary.entity.FindUserInSquareReq;
import cn.tfb.msshop.ttlibrary.entity.GiftDetailParm;
import cn.tfb.msshop.ttlibrary.entity.GiftDetailReq;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvListReq;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareAdReq;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigParm;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigReq;
import cn.tfb.msshop.ttlibrary.entity.SquareOnlineCountReq;
import cn.tfb.msshop.ttlibrary.entity.SquareShopParm;
import cn.tfb.msshop.ttlibrary.entity.SquareShopReq;
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Parm;
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Req;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareParm;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareReq;
import cn.tfb.msshop.ttlibrary.entity.WinningListReq;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareMoreDialog;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;
import cn.tfb.msshop.ttlibrary.util.VibratorUtil;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareActionDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareRefreshMarkerInfo;
import cn.tfb.msshop.ttlibrary.view.AnnouncementView;
import cn.tfb.msshop.ttlibrary.view.CheckBlackView;
import cn.tfb.msshop.ttlibrary.view.FindUserInSquareView;
import cn.tfb.msshop.ttlibrary.view.GiftDetailView;
import cn.tfb.msshop.ttlibrary.view.GiftRecvListView;
import cn.tfb.msshop.ttlibrary.view.ISquareView;
import cn.tfb.msshop.ttlibrary.view.SquareAdView;
import cn.tfb.msshop.ttlibrary.view.SquareConfigView;
import cn.tfb.msshop.ttlibrary.view.SquareOnlineCountView;
import cn.tfb.msshop.ttlibrary.view.SquareShopView;
import cn.tfb.msshop.ttlibrary.view.StickVideoInfoTop5View;
import cn.tfb.msshop.ttlibrary.view.VideoSquareView;
import cn.tfb.msshop.ttlibrary.view.WinninInfoView;

public class SquarePresenterImpl implements
        AnnouncementView<AnnouncementReq>, SquareShopView<SquareShopReq>, CheckBlackView<CheckBlackReq>,
        SquareOnlineCountView<SquareOnlineCountReq>, SquareConfigView<SquareConfigReq>, VideoSquareView<VideoSquareReq>, GiftRecvListView<GiftRecvListReq>,
        FindUserInSquareView<FindUserInSquareReq>, SquareAdView<SquareAdReq>, GiftDetailView<GiftDetailReq>, StickVideoInfoTop5View<StickVideoInfoTop5Req> {

    private static final String TAG = "SquarePresenterImpl";

    private float shopLevel_50M = 17f;//地图比例尺50米
    private float shopLevel_500M = 14.6f;//地图比例尺500米
    private float shopLevel_5KM = 11.7f;//地图比例尺5公里
    private float shopLevel_2KM = 12.8f;//地图比例尺2公里

    private VideoSquarePresenterImpl videoSquarePresenter;
    private GiftRecvListPresenterImpl giftRecvListPresenter;
    private SquareConfigPresenterImpl squareConfigPresenter;
    private SquareOnlineCountPresenterImpl squareOnlineCountPresenter;
    private GiftDetailPresenterImpl giftDetailPresenter;
    private AnnouncementPresenterImpl announcementPresenter;
    private SquareShopPresenterImpl squareShopPresenter;
    private FindUserInSquarePresenterImpl findUserInSquarePresenter;
    private SquareAdPresenterImpl squareAdPresenter;
    private CheckBlackPresenterImpl checkBlackPresenter;
    private StickVideoInfoTop5PresenterImpl stickVideoInfoTop5Presenter;

    public ISquareView view;

    public SquarePresenterImpl(ISquareView view) {
        this.view = view;
    }


    public void getSquareImageConfig(){
        NetWorkRequest.getSquareImageConfig(view.getContext(), null, new IResponseListener<SquareConfigEntity>() {
            @Override
            public void onSuccess(SquareConfigEntity entity) {
                if (view == null) return;
                if (entity!=null){
                    view.onSquareStyleConfigResult(entity);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }



    /**
     * 获取系统配置
     *
     * @param isStart
     */
    public void configData(final boolean isStart) {
        Map params = new HashMap();
        params.put("groupName", "videoConfig");
        NetWorkRequest.configData(view.getContext(), params, isStart, new IResponseListener<List<SquareConfigInfo>>() {
            @Override
            public void onSuccess(List<SquareConfigInfo> squareConfigInfos) {
                if (squareConfigInfos != null && squareConfigInfos.size() > 0) {
                    for (SquareConfigInfo squareConfigInfo : squareConfigInfos) {
                        if ("videoDownloadBtnDisplaySwitch".equals(squareConfigInfo.keyName)) {
                            TTConfig.switchVideoDownload = "1".equals(squareConfigInfo.keyValue);
                        }
                        if ("sys_life_tab_switch".equals(squareConfigInfo.keyName)) {
                            TTConfig.switchConvenienceService = "1".equals(squareConfigInfo.keyValue);
                            if (isStart) {
                                if (view == null) return;
                                view.openLife(false);
                            }
                        }
                        if ("sys_life_tab_url".equals(squareConfigInfo.keyName)) {
                            TTConfig.convenienceUrl = squareConfigInfo.keyValue;
                        }
                        if ("buyHuiyuan".equals(squareConfigInfo.keyName)) {
                            TTConfig.switchBuyTakeGoods = "1".equals(squareConfigInfo.keyValue);
                        }
                    }
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.e(retMsg);
            }
        });
    }

    /**
     * 获取弹幕列表
     */
    public void getDanmakuList() {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        NetWorkRequest.getDanmakuList(view.getContext(), map, new IResponseListener<List<TTDanmakuInfo>>() {
            @Override
            public void onSuccess(List<TTDanmakuInfo> list) {
                if (view == null) return;
                view.onDanmakuListResult(list);
            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }


    /**
     * 获取新用户礼包信息
     */
    public void getNewUserGiftInfo() {
        LogUtils.eTag("DialogProcess","获取礼包信息");
        NetWorkRequest.getNewUserGiftInfo(view.getContext(), null, new IResponseListener<List<ProductInfo>>() {
            @Override
            public void onSuccess(List<ProductInfo> list) {
                if (view == null) return;
                if (list != null && list.size() > 0) {
                    view.setNewUserGiftInfo(list.get(0));
                } else {
                    view.setNewUserGiftInfo(null);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (view == null) return;
                view.setNewUserGiftInfo(null);
            }
        });
    }

    public void sendGiftDetailRequest(GiftInfo giftInfo) {
        if (view == null) return;
        if (giftInfo == null) return;
        if (giftDetailPresenter == null) giftDetailPresenter = new GiftDetailPresenterImpl(this);

//        if (!TTConfig.hasLogin()) {
//            TTConfig.noUserLoginDo(mActivity);
//            return;
//        }

        GiftDetailParm parm = new GiftDetailParm();
        parm.gift_id = giftInfo.giftId;

        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();
        if (aMapLocation != null) {
            parm.longitude = aMapLocation.getLongitude();
            parm.latitude = aMapLocation.getLatitude();
        }

        HashMap<String, Object> pointMap = new HashMap<>();
        pointMap.put("Log_type", giftInfo.giftType == 3 ? "Group_package" : "Click_gift");
        pointMap.put("Action_time", System.currentTimeMillis());
        pointMap.put("Gift_type", giftInfo.giftType == 3 ? 1 : 0);//0：红色礼包，1：金色拼包
        pointMap.put("Gift_owner", giftInfo.fromUserId);
        pointMap.put("Gift_id", giftInfo.giftId);
        parm.BuriedPointParamter = NetWorkRequest.getPoint(pointMap);

        giftDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.GIFT_DETAIL_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));

        view.showLoadingDialog();
    }

    public void sendSquareOnlineCountRequest() {
        if (view == null) return;
        if (!view.isAdded()) return;


        if (squareOnlineCountPresenter == null)
            squareOnlineCountPresenter = new SquareOnlineCountPresenterImpl(this);
        squareOnlineCountPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_ONLINE_COUNT_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), null);


    }

    public void sendSquareConfigRequest() {
        if (view == null) return;
        if (squareConfigPresenter == null)
            squareConfigPresenter = new SquareConfigPresenterImpl(this);
        SquareConfigParm parm = new SquareConfigParm();
        parm.groupName = "squareGift";
        squareConfigPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_CONFIG_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
    }

    public void sendGiftRecvListRequest() {
        if (view == null) return;
        if (giftRecvListPresenter == null)
            giftRecvListPresenter = new GiftRecvListPresenterImpl(this);

        SquareConfigInfo info = view.getConfig(Constant.SquareConfig.SQUARE_GIFT_RECV_RECORD_SWITCH);
        if (info != null) {
            if ("1".equals(info.keyValue)) {
                giftRecvListPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.GIFT_RECV_LIST_URL),
                        WebConfig.getHttpHeaderParm(view.getContext()), null);
            }
        }

    }

    public void sendAnnouncementRequest() {
        Loger.e(TAG, "sendAnnouncementRequest()......");
        if (view == null) return;
        if (announcementPresenter == null)
            announcementPresenter = new AnnouncementPresenterImpl(this);

        announcementPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.ANNOUNCEMENT_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), null);

    }


    public void sendSquareShopRequest(float level) {
        Loger.e(TAG, "sendSquareShopRequest()......level = " + level);
        if (view == null) return;
        if (squareShopPresenter == null) squareShopPresenter = new SquareShopPresenterImpl(this);

        // 1，分销网点；2，门店 ；3，镇信息；4 县；5，村
        int dataType = 0;
        if (level >= shopLevel_5KM && level <= shopLevel_2KM) {//5公里-2公里 门店
            dataType = 2;
        } else if (level >= shopLevel_2KM && level <= shopLevel_500M) {//2公里-500米分销网点，门店,县
            dataType = 124;
        } else if (level >= shopLevel_500M && level <= shopLevel_50M) {//500米-50米 分销网点，门店，镇
            dataType = 123;
        } else if (level >= shopLevel_50M) {//大于50米分销网点，门店,村
            dataType = 125;
        }
        int mapMode = SharePreferencesUtil.getInt(view.getContext(), Constant.SQUARE_MAP_MODE_KEY, SquareMoreDialog.MAP_ALL_MODE);
        if (mapMode == SquareMoreDialog.MAP_SHOP_MODE) {
            dataType = 12;
        }

        Loger.e(TAG, "sendSquareShopRequest()......dataType = " + dataType);
        if (dataType == 0) return;

        SquareShopParm parm = new SquareShopParm();
        parm.dataType = dataType;
        VisibleRegion region = view.getVisiblePoint();
        if (region != null) {
            parm.alati = region.farLeft.latitude;
            parm.alongt = region.farLeft.longitude;
            parm.blati = region.farRight.latitude;
            parm.blongt = region.farRight.longitude;
            parm.clati = region.nearLeft.latitude;
            parm.clongt = region.nearLeft.longitude;
        /*
            parm.dlati = nearRight.latitude;
            parm.dlongt = nearRight.longitude;
        }*/
        }
        Loger.e(TAG, "sendSquareShopRequest()......start-level = " + level);
        squareShopPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_SHOP_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
    }

    public void sendStickVideoInfoTop5Request() {
        if (view == null) return;
        if (stickVideoInfoTop5Presenter == null)
            stickVideoInfoTop5Presenter = new StickVideoInfoTop5PresenterImpl(this);

        StickVideoInfoTop5Parm parm = new StickVideoInfoTop5Parm();
        parm.userId = TTConfig.getUserId();
        stickVideoInfoTop5Presenter.sendRequest(WebConfig.getRequestUrl(WebConfig.STICK_VIDEO_INFO_TOP5_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
    }

    /**
     * @param shakeType 0代表点击，1代表物理 2、滑动
     */
    public void sendVideoSquareRequest(int shakeType) {
        if (videoSquarePresenter == null) videoSquarePresenter = new VideoSquarePresenterImpl(this);
        if (view == null) return;
        if (shakeType != 2) {
            view.clearMarker();
            VibratorUtil.Vibrate(view.getContext(), 300);
            view.playTipVoice("video_square_shake_music.amr");
        }

        //广场刷新marker点动作埋点
        Map map = new HashMap();
        map.put("Refresh", new PSquareRefreshMarkerInfo(shakeType + 1));
        PSquareActionDataBean<Map> bean = new PSquareActionDataBean<>(4, map);
        SensorsUtils.track(bean);

        view.addRequestVideoSquareCount();

        final VideoSquareParm parm = new VideoSquareParm();

        String dataType = "12";

        int mapMode = SharePreferencesUtil.getInt(view.getContext(), Constant.SQUARE_MAP_MODE_KEY, SquareMoreDialog.MAP_ALL_MODE);
        if (mapMode == SquareMoreDialog.MAP_USER_MODE) {
            dataType = "1";
        } else if (mapMode == SquareMoreDialog.MAP_SHOP_MODE) {
            dataType = "2";
        }
        parm.dataType = dataType;
        parm.userId = TTConfig.getUserId();
        VisibleRegion region = view.getVisiblePoint();
        if (region != null) {
            parm.alati = region.farLeft.latitude;
            parm.alongt = region.farLeft.longitude;
            parm.blati = region.farRight.latitude;
            parm.blongt = region.farRight.longitude;
            parm.clati = region.nearLeft.latitude;
            parm.clongt = region.nearLeft.longitude;
            parm.dlati = region.nearRight.latitude;
            parm.dlongt = region.nearRight.longitude;
        }
        if (TTConfig.getUserHomeTown() != null) {
            parm.longitude = Double.parseDouble(TTConfig.getUserHomeTown().longitude);
            parm.latitude = Double.parseDouble(TTConfig.getUserHomeTown().latitude);
        }

        HashMap<String, Object> pointMap = new HashMap<>();
        pointMap.put("Log_type", "Shake");
        pointMap.put("Shake_type", shakeType);
        parm.BuriedPointParamter = NetWorkRequest.getPoint(pointMap);

        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();

        if (aMapLocation != null) {
            parm.longitude = aMapLocation.getLongitude();
            parm.latitude = aMapLocation.getLatitude();
            videoSquarePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.VIDEO_SQUARE_URL),
                    WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
        } else {
            LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                @Override
                public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                    if (aMapLocation != null) {
                        if (videoSquarePresenter == null) return;

                        parm.longitude = aMapLocation.getLongitude();
                        parm.latitude = aMapLocation.getLatitude();
                        videoSquarePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.VIDEO_SQUARE_URL),
                                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
                    }
                }

                @Override
                public void onLocationDisable(boolean hasHistory) {

                }
            });
        }
    }

    /**
     * 获取用户数据
     * @param type 0： 初始化时获取  1完善资料  2用户登录 5家乡圈  6新春祝福
     */
    public void sendCheckBlackRequest(int type) {
        if (view == null) return;
        if (type>=5)
            view.showLoadingDialog();
        if (checkBlackPresenter == null) checkBlackPresenter = new CheckBlackPresenterImpl(this);
        CheckBlackParm parm = new CheckBlackParm();
        parm.userId = TTConfig.getUserId();
        parm.mbphn = TTConfig.getUserName();
        Location location = LocationUtils.getInstance(view.getContext()).getLocation();
        if (location != null) {
            parm.latitude = location.getLatitude();
            parm.longitude = location.getLongitude();
        }
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            parm.city = info.city;
        }
        checkBlackPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.CHECK_BLACK_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm),type);
    }

    public void sendSquareAdRequest() {
        if (view == null) return;
        if (squareAdPresenter == null) squareAdPresenter = new SquareAdPresenterImpl(this);
        squareAdPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_AD_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), null);
    }

    public void sendFindUserInSquareRequest(int userId) {
        if (view == null) return;
        if (findUserInSquarePresenter == null)
            findUserInSquarePresenter = new FindUserInSquarePresenterImpl(this);

        FindUserInSquareParm parm = new FindUserInSquareParm();
        parm.userId = userId;
        findUserInSquarePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.FIND_USER_IN_SQUARE_URL),
                WebConfig.getHttpHeaderParm(view.getContext()), JSON.toJSONString(parm));
    }

    public void destory() {
        view = null;
        if (videoSquarePresenter != null) {
            videoSquarePresenter.detachView();
            videoSquarePresenter = null;
        }
        if (giftRecvListPresenter != null) {
            giftRecvListPresenter.detachView();
            giftRecvListPresenter = null;
        }
        if (squareConfigPresenter != null) {
            squareConfigPresenter.detachView();
            squareConfigPresenter = null;
        }
        if (squareOnlineCountPresenter != null) {
            squareOnlineCountPresenter.detachView();
            squareOnlineCountPresenter = null;
        }
        if (giftDetailPresenter != null) {
            giftDetailPresenter.detachView();
            giftDetailPresenter = null;
        }
        if (announcementPresenter != null) {
            announcementPresenter.detachView();
            announcementPresenter = null;
        }
        if (squareShopPresenter != null) {
            squareShopPresenter.detachView();
            squareShopPresenter = null;
        }
        if (squareAdPresenter != null) {
            squareAdPresenter.detachView();
            squareAdPresenter = null;
        }
        if (checkBlackPresenter != null) {
            checkBlackPresenter.detachView();
            checkBlackPresenter = null;
        }
        if (stickVideoInfoTop5Presenter != null) {
            stickVideoInfoTop5Presenter.detachView();
            stickVideoInfoTop5Presenter = null;
        }
        if (findUserInSquarePresenter != null) {
            findUserInSquarePresenter.detachView();
            findUserInSquarePresenter = null;
        }
    }

    @Override
    public void OnAnnouncement(AnnouncementReq data, String msg) {
        if (view == null) return;
        view.showAnnouncementData(data, msg);
    }

    @Override
    public void OnCheckBlack(CheckBlackReq data, String msg,int type) {
        if (view == null) return;
        view.hideLoadingDialog();
        view.OnCheckBlack(data, msg,type);
    }

    @Override
    public void OnFindUserInSquare(FindUserInSquareReq data, String msg) {
        if (view == null) return;
        view.OnFindUserInSquare(data, msg);
    }

    @Override
    public void OnGiftDetail(GiftDetailReq data, String msg) {
        if (view == null) return;
        view.OnGiftDetail(data, msg);
    }

    @Override
    public void OnGiftRecvList(GiftRecvListReq data, String msg) {
        if (view == null) return;
        view.OnGiftRecvList(data, msg);
    }

    @Override
    public void OnSquareAd(SquareAdReq data, String msg) {
        if (view == null) return;
        view.OnSquareAd(data, msg);
    }

    @Override
    public void OnSquareConfig(SquareConfigReq data, String msg) {
        if (view == null) return;
        view.OnSquareConfig(data, msg);
    }

    @Override
    public void OnSquareOnlineCount(SquareOnlineCountReq data, String msg) {
        if (view == null) return;
        view.OnSquareOnlineCount(data, msg);
    }

    @Override
    public void OnSquareShop(SquareShopReq data, String msg) {
        if (view == null) return;
        view.showSquareShopData(data, msg);
    }

    @Override
    public void OnStickVideoInfoTop5(StickVideoInfoTop5Req data, String msg) {
        if (view == null) return;
        view.showStickVideoInfoTop5Data(data, msg);
    }

    @Override
    public void OnVideoSquare(VideoSquareReq data, String msg) {
        if (view == null) return;
        view.showVideoSquareData(data, msg);
    }
}
