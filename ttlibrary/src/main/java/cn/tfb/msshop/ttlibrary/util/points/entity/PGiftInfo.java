package cn.tfb.msshop.ttlibrary.util.points.entity;

import android.text.TextUtils;

import com.amap.api.location.AMapLocation;
import com.amap.api.maps.model.LatLng;
import com.amap.api.services.geocoder.RegeocodeAddress;
import com.amap.api.services.geocoder.RegeocodeQuery;

import cn.tfb.msshop.ttlibrary.entity.GiftInfo;

/**
 * @author AJY
 * @date 2019/9/30
 * @description
 */
public class PGiftInfo{
    public String Gift_Id;
    public String Gift_SKU_Id;
    public String Gift_OwnerId;
    public int Gift_Type;
    public String Map_GPS;
    public String GPS_Province;
    public String GPS_City;
    public String GPS_Area;
    public String GPS_Town;

    public PGiftInfo() {

    }

    public PGiftInfo(GiftInfo info){
        if (info == null) return;
        Gift_Id = info.giftId;
        Gift_Type = info.giftType <=2?1:2;
        Map_GPS = "(" + info.latitude+","+info.longitude+")";
    }


    public PGiftInfo(String gift_Id, String gift_SKU_Id, String gift_OwnerId, int giftType, AMapLocation aMapLocation) {
        Gift_Id = gift_Id;
        Gift_SKU_Id = gift_SKU_Id;
        Gift_OwnerId = gift_OwnerId;
        Gift_Type = giftType<=2?1:2;

        if (aMapLocation != null) {
            Map_GPS = "(" + aMapLocation.getLatitude()+","+aMapLocation.getLongitude()+")";
            if (!TextUtils.isEmpty(aMapLocation.getAdCode()) && aMapLocation.getAdCode().length() >= 6) {
                GPS_Province = aMapLocation.getAdCode().substring(0, 2);
                GPS_City =  aMapLocation.getAdCode().substring(0, 4);
                GPS_Area =  aMapLocation.getAdCode().length() > 6 ? aMapLocation.getAdCode().substring(0, 6) : aMapLocation.getAdCode();
            }
        }
    }

    public void setGiftLocation(RegeocodeAddress address, LatLng latLng){
        if (latLng != null) {
            Map_GPS = "(" + latLng.latitude+","+latLng.longitude+")";
        }
        if (address==null) return;
        if (!TextUtils.isEmpty(address.getTowncode()) && address.getTowncode().length() >= 6) {
            GPS_Province = address.getTowncode().substring(0, 2);
            GPS_City =  address.getTowncode().substring(0, 4);
            GPS_Area = address.getTowncode().length() > 6 ? address.getTowncode().substring(0, 6) : address.getTowncode();
            GPS_Town = address.getTowncode().length() > 9?address.getTowncode().substring(0,9):address.getTowncode();
        }
    }

    public void setGiftInfo(GiftInfo info){
        if (info == null) return;
        Gift_Id = info.giftId;
        Gift_Type = info.giftType <=2?1:2;
        Map_GPS = "(" + info.latitude+","+info.longitude+")";
    }
}