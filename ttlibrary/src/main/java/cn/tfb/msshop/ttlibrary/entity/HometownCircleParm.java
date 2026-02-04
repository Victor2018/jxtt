package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HometownCircleParm.java
 * Author: Victor
 * Date: 2019/4/19 16:19
 * Description:
 * -----------------------------------------------------------------
 */
public class HometownCircleParm extends BaseParm {
    public int userId;
    public double longitude;
    public double latitude;
    public String type;//ALL-所有  BASE-基础数据(家乡总人数跟最近登陆前三位用户)
    public String loginToken;
}
