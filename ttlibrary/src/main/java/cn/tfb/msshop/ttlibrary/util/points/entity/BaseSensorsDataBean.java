package cn.tfb.msshop.ttlibrary.util.points.entity;

import android.text.TextUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.amap.api.location.AMapLocation;
import com.google.gson.annotations.Expose;

import java.io.Serializable;
import java.util.List;

import cn.tfb.msshop.ttlibrary.BuildConfig;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;

/**
 * @author AJY
 * @date 2019/9/24
 * @description
 */
public class BaseSensorsDataBean<T> implements Serializable {

    private String UserId;              //用户ID
    private String Dgmall_Version;       //APP版本号
    private String UUID;                 //UUID
    public String Action_Time;          //时间
    private int Channel_Type;            //渠道 （0：app，1：小程序，2：H5）
    private String Brand;                //设备品牌
    private String OS;                   //系统类型（Android、IOS、其他）
    private String OS_Version;           //系统版本
    public String IP;                   //IP地址
    private double Longitude_Mac;        //用户位置经度
    private double Latitude_Mac;         //用户位置纬度
    private String GPS_ProvinceId;          //所在省份ID
    private String GPS_CityId;              //所在城市ID
    private String GPS_AreaId;              //所在区ID
    public String GPS_TownId;              //所在镇ID
    public List<PointPathBean> Path;              //路径
    public String action;               //事件
    @Expose(serialize = false,deserialize = false)
    public T Detail_Info;

    public BaseSensorsDataBean( String action) {
        this.action = action;
        UserId = TTConfig.getUserId();
        Dgmall_Version = BuildConfig.VERSION_NAME;
        UUID = SharePreferenceManager.getInstance().getUUID();
        Action_Time = String.valueOf(System.currentTimeMillis());
        Channel_Type = 0;
        Brand = DeviceUtils.getPhoneBrand()+" "+DeviceUtils.getPhoneModel();
        OS = "Android";
        OS_Version = DeviceUtils.getSysVersion();

        AMapLocation aMapLocation =  LocationUtil.getInstance().getLocation();
        if (aMapLocation!=null) {
            Longitude_Mac = aMapLocation.getLongitude();
            Latitude_Mac = aMapLocation.getLatitude();
            if (!TextUtils.isEmpty(aMapLocation.getAdCode()) && aMapLocation.getAdCode().length() >= 6) {
                GPS_ProvinceId = aMapLocation.getAdCode().substring(0, 2);
                GPS_CityId =  aMapLocation.getAdCode().substring(0, 4);
                GPS_AreaId = aMapLocation.getAdCode().length() > 6 ? aMapLocation.getAdCode().substring(0, 6) : aMapLocation.getAdCode();
            }
        }
        setPath(PointPathListManage.getPathList());
    }


    public void setPath(List<PointPathBean> list){
        if (list!=null && list.size()>0) {
            list.remove(list.size() - 1);
            Path = list;
        }
    }
}
