package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: UserAdverise.java
 * Author: Victor
 * Date: 2019/4/19 16:13
 * Description:
 * -----------------------------------------------------------------
 */
public class UserAdverise implements Serializable {
    public int id;
    public int seat;
    public String name;
    public String picUrl;
    public String activityUrl;
    public String userGroup;
    public String topicLimit;
    public String createName;
    public long validStime;
    public long validEtime;
    public long createTime;
}
