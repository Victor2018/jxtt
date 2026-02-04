package cn.tfb.msshop.ttlibrary.entity;

import java.util.List;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HometownCircleInfo.java
 * Author: Victor
 * Date: 2019/4/19 16:07
 * Description:
 * -----------------------------------------------------------------
 */
public class HometownCircleInfo {
    public List<HometownCircleVideoInfo> videoList;
    public List<HometownerInfo> hometownList;//最近登陆三个用户
    public List<HometownerInfo> nearbyHomeList;//附近家乡人
    public List<HometownerInfo> sceneHomeList;//到场家乡人
}
