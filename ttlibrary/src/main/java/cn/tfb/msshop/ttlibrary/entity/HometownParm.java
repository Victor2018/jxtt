package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HometownParm.java
 * Author: Victor
 * Date: 2019/4/18 18:17
 * Description:
 * -----------------------------------------------------------------
 */
public class HometownParm extends BaseParm {
    public int userId;
    public double longitude;
    public double latitude;
    public int type;//1 查询附近家乡人，2 查询同城家乡人
    public String loginToken;
}
