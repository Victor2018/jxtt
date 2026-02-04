package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: BaseReq.java
 * Author: Victor
 * Date: 2019/3/22 11:24
 * Description: 网络请求返回数据实体基类
 * -----------------------------------------------------------------
 */
public class BaseReq {
    public boolean success;
    public String resultCode;//0000成功其他失败
    public String resultMessage;
}
