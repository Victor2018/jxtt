package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;
import android.view.View;

import com.amap.api.location.AMapLocation;
import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.google.gson.Gson;
import com.mvp.base.presenter.BasePresenterImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.TTSystemConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCKeyInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IBeanResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITouTiaoPresenter;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PPublishVideoBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareLoginBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareLoginDataBean;
import cn.tfb.msshop.ttlibrary.view.ITouTiaoView;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public class TouTiaoPresenterImpl extends BasePresenterImpl<ITouTiaoView> implements ITouTiaoPresenter {


    public TouTiaoPresenterImpl(ITouTiaoView view) {
        super(view);
    }


    @Override
    public void checkBlacklist(boolean isShow) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(getView().getContext(), params, isShow, new IResponseListener<TTUserAccount>() {

            @Override
            public void onSuccess(TTUserAccount entity) {
                if (getView() == null) return;
                getView().checkBlacklistSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().checkBlacklistFail();
            }
        });
    }

    public void getTownVideoList(int type, final TTVideoInfo info){
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", 10);
        params.put("userId", TTConfig.getUserId());
        params.put("type",type);
        params.put("videoId",info.getId());
        NetWorkRequest.getTownVideoList(getView().getContext(), params, type, new IdResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> listEntity, int id) {

                List<TTVideoInfo> list;
                if (listEntity == null || listEntity.data == null){
                    list = new ArrayList<>();
                    list.add(info);
                }else{
                    list = new ArrayList<>(listEntity.data);
                    list.add(0,info);
                }
                if (getView() == null) return;
                getView().getTownVideoListSuccess(list,id);
            }

            @Override
            public void onFail(String retMsg, String retCode, int id) {
                if (getView() == null) return;
                getView().toast(retMsg);
            }
        });
    }


    public void getHomeTownCount() {
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.getHomeTownCount(getView().getContext(), params, new IResponseListener<List<HomeTownCountBean>>() {
            @Override
            public void onSuccess(List<HomeTownCountBean> list) {
                if (getView()!=null) getView().onTopResult(list);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.e(retMsg);
            }
        });
    }

    public void configData(){
        Map params = new HashMap();
        params.put("groupName","videoConfig");
        NetWorkRequest.configData(getView().getContext(), params,false, new IResponseListener<List<SquareConfigInfo>>() {
            @Override
            public void onSuccess(List<SquareConfigInfo> squareConfigInfos) {
                if (squareConfigInfos!=null && squareConfigInfos.size()>0){
                    for (SquareConfigInfo squareConfigInfo : squareConfigInfos) {
                        if ("videoDownloadBtnDisplaySwitch".equals(squareConfigInfo.keyName)){
                            TTConfig.switchVideoDownload = "1".equals(squareConfigInfo.keyValue);
                        }
                        if ("sys_life_tab_switch".equals(squareConfigInfo.keyName)){
                            TTConfig.switchConvenienceService = "1".equals(squareConfigInfo.keyValue);
                        }
                        if ("sys_life_tab_url".equals(squareConfigInfo.keyName)){
                            TTConfig.convenienceUrl = squareConfigInfo.keyValue;
                            if (TTConfig.switchConvenienceService){
                                if (getView()!=null)
                                    getView().showLiftTab();
                            }
                        }
                        if ("buyHuiyuan".equals(squareConfigInfo.keyName)){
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


    public void getTTSystemConfigData(){
        NetWorkRequest.getTTSystemConfig(getView().getContext(), new IResponseListener<TTSystemConfig>() {
            @Override
            public void onSuccess(TTSystemConfig config) {
                if (getView() == null) return;
                getView().getTTSystemConfigSuccess(config);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
            }
        });
    }

    private String loginTime;
    private String extTime;
    public void userLoginSquare(boolean isLogin){
        if (isLogin){
            loginTime = System.currentTimeMillis()+"";
            extTime = "";
        }else{
            extTime = System.currentTimeMillis()+"";
        }

        PSquareLoginDataBean<PSquareLoginBean> bean = new PSquareLoginDataBean<>(isLogin?1:0,new PSquareLoginBean(loginTime,extTime));
        SensorsUtils.track(bean);

        Map map = new HashMap();
        map.put("uuid",SharePreferenceManager.getInstance().getUUID());
        map.put("userId",TTConfig.getUserId());
        map.put("actionType",isLogin?"login":"loginOut");

        Map pointMap = new HashMap();
        pointMap.put("Log_type",isLogin?"Enter":"Leave");
        pointMap.put("Action_time",System.currentTimeMillis());
        pointMap.put("Channel_type","APP");
        NetWorkRequest.userLoginSquare(getView().getContext(), map,pointMap, null);
    }



    public void getUserLevelUpdateInfo() {
        Map params = new HashMap();
        params.put("oprType","query");
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.getUserLevelUpdateInfo(getView().getContext(), params, new IResponseListener<TTUserLevelUpdateInfo>() {
            @Override
            public void onSuccess(TTUserLevelUpdateInfo ttUserLevelUpdateInfo) {
                if (getView() == null) return;
                getView().getUserLevelUpdateInfoSuccess(ttUserLevelUpdateInfo);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.e(retMsg);
            }
        });
    }



    public void setHomeAddress(String prov,int provId, final String city,int cityId, String area,int areaId,final String town,int townId, final String address) {
        geocodeSearch(prov,provId, city,cityId,area,areaId, town,townId,address);
    }

    class OnGeocodeSearchListener implements GeocodeSearch.OnGeocodeSearchListener {
        private String prov;
        private int provId;
        private String city;
        private int cityId;
        private String area;
        private int areaId;
        private String town;
        private int townId;
        private String address;

        public OnGeocodeSearchListener(String prov, int provId, String city, int cityId, String area, int areaId, String town, int townId, String address) {
            this.prov = prov;
            this.provId = provId;
            this.city = city;
            this.cityId = cityId;
            this.area = area;
            this.areaId = areaId;
            this.town = town;
            this.townId = townId;
            this.address = address;
        }

        @Override
        public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {
        }

        @Override
        public void onGeocodeSearched(GeocodeResult geocodeResult, int i) {
            if (i == AMapException.CODE_AMAP_SUCCESS) {
                if (geocodeResult != null && geocodeResult.getGeocodeAddressList() != null
                        && geocodeResult.getGeocodeAddressList().size() > 0) {
                    GeocodeAddress geocodeAddress = geocodeResult.getGeocodeAddressList().get(0);
//                addressName = "经纬度值:" + address.getLatLonPoint() + "\n位置描述:"
//                        + address.getFormatAddress();
                    //获取到的经纬度
                    LatLonPoint latLongPoint = geocodeAddress.getLatLonPoint();
                    final double lat = latLongPoint.getLatitude();
                    final double lon = latLongPoint.getLongitude();

                    AMapLocation location = LocationUtil.getInstance().getLocation();
                    String gpsLon = "";
                    String gpsLat = "";
                    if (location != null){
                        gpsLon = location.getLongitude()+"";
                        gpsLat = location.getLatitude()+"";
                    }
                    setHomeTown(lon,lat,prov,provId,city,cityId,area,areaId,town,townId,address,gpsLon,gpsLat);
                }
            } else {
                getView().setHomeAddressFailed("获取地址错误");
            }
        }
    }

    //发起正地理编码搜索
    public void geocodeSearch(String prov,int provId, final String city,int cityId, String area,int areaId,final String town,int townId, final String address) {
        //构造 GeocodeSearch 对象，并设置监听。
        GeocodeSearch geocodeSearch = new GeocodeSearch(getView().getContext());
        geocodeSearch.setOnGeocodeSearchListener(new
                TouTiaoPresenterImpl.OnGeocodeSearchListener(prov,provId, city,cityId,area,areaId, town,townId,address
        ));
        //通过GeocodeQuery设置查询参数,调用getFromLocationNameAsyn(GeocodeQuery geocodeQuery) 方法发起请求。
        //address表示地址，第二个参数表示查询城市，中文或者中文全拼，citycode、adcode都ok
        GeocodeQuery query = new GeocodeQuery(address, address);
        geocodeSearch.getFromLocationNameAsyn(query);
    }


    public void setHomeTown(final double lon, final double lat, final String prov, final int provId, final String city, final int cityId, final String area, final int areaId, final String town, final int townId, final String address,
                            String gpsLon, String gpsLat){
        NetWorkRequest.setHomeAddress(getView().getContext(), lon, lat,
                prov,provId+"", city,cityId+"",area,areaId+"", town,townId+"",
                address, gpsLon,
                gpsLat,
                new IResponseListener() {
                    @Override
                    public void onSuccess(Object o) {
                        AddressInfo info = new AddressInfo();
                        try {
                            info.address = address;
                            info.latitude = String.valueOf(lat);
                            info.longitude = String.valueOf(lon);
                            info.province = prov;
                            info.provinceId = provId;
                            info.city = city;
                            info.cityId = cityId;
                            info.area = area;
                            info.areaId = areaId;
                            info.town = town;
                            if (!TextUtils.isEmpty(town))
                                info.townId = townId;
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                        TTConfig.setUserHomeTown(info);
                        TTConfig.userAccount.setIsSetAddress(1);
                        getView().setHomeAddressSuccess(prov+city+area+town , false);
                    }

                    @Override
                    public void onFail(String retMsg, String retCode) {
                        getView().setHomeAddressFailed(retMsg);
                    }
                });
    }


    @Override
    public void onResume() {

    }
}
