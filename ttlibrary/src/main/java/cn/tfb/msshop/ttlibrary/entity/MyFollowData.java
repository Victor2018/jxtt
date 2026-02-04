package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MyFollowData.java
 * Author: Victor
 * Date: 2019/4/9 14:15
 * Description:
 * -----------------------------------------------------------------
 */
public class MyFollowData {
     public int id;
     public int delFlag;
     public boolean isNewRecord;
     public int userId;
     public int followUserId;
     public String followUserName;
     public String town;
     public String city;
     public String userLog;
     public long createTime;
     public int followStatus;//0-未关注  1-已关注  2-互相关注
     public int setPrivacy;//0 未开启隐私设置，1开启隐私设置

}
