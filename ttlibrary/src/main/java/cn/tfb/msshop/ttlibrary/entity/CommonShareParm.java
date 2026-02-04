package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareParm.java
 * Author: Victor
 * Date: 2019/7/19 10:18
 * Description:
 * -----------------------------------------------------------------
 */
public class CommonShareParm extends BaseParm {
    public String userId;
    public int state;//默认微信分享，1其他分享
    public int videoFrom;//1-招募页,2-用户榜单,3-用户晋级,4-成功晋级页, 5 招募报名
    public String parameter;//state == 1 && videoFrom == 3 时才传此参数

}
