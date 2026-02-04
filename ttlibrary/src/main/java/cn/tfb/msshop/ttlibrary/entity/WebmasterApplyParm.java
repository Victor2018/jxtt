package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: WebmasterApplyParm.java
 * Author: Victor
 * Date: 2019/4/9 17:09
 * Description:
 * -----------------------------------------------------------------
 */
public class WebmasterApplyParm extends BaseParm {
    public int userId;
    public String mbphn;
    public int parentUserId;//如果是申请站长就传0  设置记录员传站长的用户编号
}
