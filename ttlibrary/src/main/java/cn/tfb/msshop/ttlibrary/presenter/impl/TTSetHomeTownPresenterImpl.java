package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;

import com.amap.api.location.AMapLocation;
import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.mvp.base.presenter.BasePresenterImpl;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.TTSetHomeTownPresenter;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.view.ISettingAddressView;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (18/1/23)
 */
public class TTSetHomeTownPresenterImpl extends BasePresenterImpl<ISettingAddressView> implements TTSetHomeTownPresenter {

    public TTSetHomeTownPresenterImpl(ISettingAddressView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    @Override
    public void getHomeAddress() {
        NetWorkRequest.getHomeAddress(getView().getContext(),true, new IResponseListener<AddressInfo>() {
            @Override
            public void onSuccess(AddressInfo entity) {
                if (getView() == null) {
                    return;
                }
                getView().getHomeAddressSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) {
                    return;
                }
                getView().getHomeAddressFailed(retMsg);
            }
        });
    }

    @Override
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
                OnGeocodeSearchListener(prov,provId, city,cityId,area,areaId, town,townId,address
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
                        TTConfig.userAccount.setHeadlineHomeAddress(info);
                        getView().setHomeAddressSuccess(prov+city+area+town , false);
                    }

                    @Override
                    public void onFail(String retMsg, String retCode) {
                        getView().setHomeAddressFailed(retMsg);
                    }
                });
    }

}
