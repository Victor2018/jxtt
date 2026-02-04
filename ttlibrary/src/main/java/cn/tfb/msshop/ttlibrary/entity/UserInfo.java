package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: UserInfo.java
 * Author: Victor
 * Date: 2019/4/9 18:39
 * Description:
 * -----------------------------------------------------------------
 */
public class UserInfo {
     public int id;
     public String truename;
     public String hometownNum;
     public String userLog;
     public String agentNo;
     public String username;
     public String address;
     public int agentId;
     public int agentLevel;
     public int isFollow;//0-未关注，1-已关注，2-互相关注
     public int imType;//关系类型:1.不是好友,2.同体系不是好友,3.是好友
     public int headPicType;
     public String mbphn;//未加明文的手机号
     public String shopId;
     public boolean dfml;
     public int isWindow;//是否展示橱窗
     public int setPrivacy;//是否展示橱窗
     public AddressInfo headlineHomeAddress;
}
