package cn.tfb.msshop.ttlibrary.util.points.entity;

import android.text.TextUtils;

import com.amap.api.location.AMapLocation;

import cn.tfb.msshop.ttlibrary.entity.VideoSquareInfo;

/**
 * @author AJY
 * @date 2019/10/29
 * @description
 */
public class PSquareClickUserActionBean {
    public String UserId;
    public String Map_GPS;
    public String GPS_Province;
    public String GPS_City;
    public String GPS_Area;
    public String GPS_Town;

    public PSquareClickUserActionBean(VideoSquareInfo info) {
        UserId = info.userId+"";
        Map_GPS = "(" + info.latitude+","+info.longitude+")";
    }
}
