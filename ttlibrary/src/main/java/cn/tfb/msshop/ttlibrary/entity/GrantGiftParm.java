package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GrantGiftParm.java
 * Author: Victor
 * Date: 2019/7/10 10:05
 * Description:
 * -----------------------------------------------------------------
 */
public class GrantGiftParm extends BaseParm {
    public int userId;//礼物发送人
    public String gift_ids;//可以接受多个礼物，用，隔开
    public double latitude;// 纬度
    public double longitude;//经度
    public String radius;//单位：千米 保留两位小数
    public int gift_type;//1广场礼包 2视频礼包
    public String giftUrl;//礼品领取url
    public int video_id;//视频id
    public double gift_total_amt;//礼包金额
    public String gift_address;//礼包地址城市
    public String gift_full_address;//礼包地址城市详细
    public String recipient_type;//0-送给所有用户 1-送给未注册的用户 2-送给指定的用户 3-送给未领取过点购礼品的用户
    public int groupNum;//组团人数 == 0 直接赠送，否则是组团抽手气
    public String ad_logo_url;
    public String ad_slogan;
    public String fall_down_pic_url;
    public String gift_pic_url;
    public String gift_name;
    public String effective_time;//生效时间：可为空或yyyyMMddHHmmss
}
