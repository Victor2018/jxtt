package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MyImagesParm.java
 * Author: Victor
 * Date: 2019/4/9 14:20
 * Description:
 * -----------------------------------------------------------------
 */
public class MyImagesParm extends BaseParm {
    public int userId;
    public int type;//1或者空本人主页，2 他人主页,3 查询个人主页不显示下架已经未审核的视频
    public int followUserId;//type为2时传当前用户编号
    public String loginToken;//type为2时传当前用户编号
}
