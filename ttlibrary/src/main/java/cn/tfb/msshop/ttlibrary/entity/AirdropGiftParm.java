package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: AirdropGiftParm.java
 * Author: Victor
 * Date: 2019/10/21 11:15
 * Description:
 * -----------------------------------------------------------------
 */
public class AirdropGiftParm {
    public int type;// 0-直接送礼 1-组团抢礼
    public String giftUrl;//礼包url
    public String giftId;//礼包id 就是之前的returnGiftIds
    public double giftPackMoney;//礼包金额
    public int groupNum;//组团人数 == 0 直接赠送，否则是组团抽手气
    public String reciveObject;//0-送给所有用户 1-送给未注册的用户 2-送给指定的用户 3-送给未领取过点购礼品的用户
    public String giftTitle;//礼品标题
    public String giftPic;//礼品主图
}
