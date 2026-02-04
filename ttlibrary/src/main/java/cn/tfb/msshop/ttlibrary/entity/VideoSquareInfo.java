package cn.tfb.msshop.ttlibrary.entity;

import cn.tfb.msshop.ttlibrary.TTConfig;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VideoSquareInfo.java
 * Author: Victor
 * Date: 2019/6/14 18:15
 * Description:
 * -----------------------------------------------------------------
 */
public class VideoSquareInfo {
    public int id;
    public int userId;
    public String petName;
    public String userName;
    public String ischeck;
    public String isphone;
    public String isregister;
    public String nickName;
    public String backgroundPic;
    public String userPic;
    public String shopPic;
    public String setPrivacy;
    public double latitude;
    public double longitude;
    public double latude;
    public double lotude;
    public int headPicType;//头像类型：1.普通用户（不加头像框），2.村文建代表，3.站长，4.一级代理商，5.店长

    public boolean isMe;

    public float Zindex = 0;


    public void searchUserToSquareInfo(SearchUserResultInfo info){
        this.id = info.id;

        this.petName = info.petName;
        this.userName = info.userName;
        this.ischeck = info.ischeck;
        this.isphone = info.isphone;
        this.isregister = info.isregister;
        this.nickName = info.nickName;
        this.backgroundPic = info.backgroundPic;
        this.userPic = info.userPic;
        this.shopPic = info.shopPic;
        this.setPrivacy = info.setPrivacy+"";
        try {
            this.userId = Integer.parseInt(info.userId);
            this.latitude = Double.parseDouble(info.latitude);
            this.longitude = Double.parseDouble(info.longitude);
            this.latude = Double.parseDouble(info.latude);
            this.lotude = Double.parseDouble(info.lotude);
        }catch (Exception e){}
        this.headPicType = info.headPicType;
    }
}
