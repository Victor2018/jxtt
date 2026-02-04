package cn.tfb.msshop.ttlibrary.entity;

import android.text.TextUtils;

import com.amap.api.maps.model.LatLng;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.square.IClusterItem;
import cn.tfb.msshop.ttlibrary.util.square.IconRes;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareMarkerData.java
 * Author: Victor
 * Date: 2019/7/12 14:36
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareMarkerData implements IClusterItem {
    LatLng latLng;
    String imgStr;
    MarkerInfo markerInfo;

    public SquareMarkerData(LatLng latLng, MarkerInfo info) {
        this.latLng = latLng;
        markerInfo = info;
    }

    @Override
    public LatLng getPosition() {
        return latLng;
    }

    @Override
    public IconRes getIconRes() {
        IconRes iconRes = null;
        if (markerInfo != null) {
            String avatarUrl = "";
            if (markerInfo.videoSquareInfo != null) {
                avatarUrl = markerInfo.videoSquareInfo.shopPic;
                if (TextUtils.isEmpty(avatarUrl)) {
                    avatarUrl = markerInfo.videoSquareInfo.userPic;
                }
                iconRes =  new IconRes(avatarUrl);
            } else {
                iconRes = new IconRes(R.mipmap.ic_square_gift);
            }
        }
        return iconRes;
    }

    @Override
    public MarkerInfo getMarkerInfo() {
        return markerInfo;
    }

    @Override
    public String toString() {
        return "ImgData{" +
                "latLng=" + latLng +
                ", imgStr='" + imgStr + '\'' +
                '}';
    }
}
