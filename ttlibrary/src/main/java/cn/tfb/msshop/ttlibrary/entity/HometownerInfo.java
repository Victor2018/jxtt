package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HometownerInfo.java
 * Author: Victor
 * Date: 2019/3/8 13:50
 * Description:
 * -----------------------------------------------------------------
 */
public class HometownerInfo {
    public int id;
    public int userId;
    public String userName;
    public String realName;
    public String nickName;
    public String city;
    public String idcardTopsix;
    public String isDel;
    public String headportrait;//头像
    public int gender;
    public long regTime;
    public String loginTime;
    public String mbphn;//未加明文的手机号
    public int distance;//单位是米
    public int imType;//关系类型:1.不是好友,2.同体系不是好友,3.是好友
    public int headPicType;
}
