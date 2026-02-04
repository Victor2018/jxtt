package cn.tfb.msshop.ttlibrary.entity;

import java.util.List;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MyVideoBean.java
 * Author: Victor
 * Date: 2019/4/9 15:51
 * Description:
 * -----------------------------------------------------------------
 */
public class MyVideoBean {
    public int homePeopleCount;
    public int headlineCount;
    public int playNum;
    public int videoNum;
    public int fansCount;
    public int followCount;
    public int ttCount;
    public int hometownNum;
    public int isFollow;//0-未关注    1-已关注
    public String voiceUrl;//家乡音
    public String backgroundPic;//背景图
    public int isWindow;// 橱窗 0：未开启   1：已开启

//    public List<MyVideoItem> data;
    public List<TTVideoInfo> data;
}
