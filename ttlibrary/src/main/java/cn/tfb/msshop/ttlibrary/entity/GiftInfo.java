package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GiftInfo.java
 * Author: Victor
 * Date: 2019/7/10 10:33
 * Description:
 * -----------------------------------------------------------------
 */
public class GiftInfo {
    public int id;
    public int fromUserId;
    public int status;
    public int giftType;//1广场礼包 2视频礼包 3:广场拼团礼包，4视频拼团礼包
    public long createTime;
    public String giftId;
    public double latitude;
    public double longitude;
    public double radius; //礼包发送半径
    public double leng;//本人距离礼包的距离 千米
    public String nickName;
    public String logo;
    public String giftUrl;

    public String adLogoUrl;
    public String adSlogan;
    public String effectiveTime;
    public String fallDownPicUrl;
    public String giftAddress;
    public String giftFullAddress;
    public String giftName;
    public String giftPicUrl;
    public String openTime;
    public String plainRunTimes;
    public String recipientType;
    public int expireMinutes;
    public int toUserId;
    public int videoId;
    public double giftTotalAmt;

    public int groupNum;//组团人数
    public String giftIdKey;//礼包Idkey
    public boolean isSelected;

    public boolean isSquareVideo;//是否是视频广场

    public boolean isInGiftArea() {
        return radius >= leng;
    }
}
