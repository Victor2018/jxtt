package cn.tfb.msshop.ttlibrary.entity;

import cn.tfb.msshop.ttlibrary.util.WebConfig;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: BaseParm.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 网络请求参数实体基类
 * -----------------------------------------------------------------
 */
public class BaseParm {
    public int pageNo;//从1开始
    public int pageSize = WebConfig.PAGE_SIZE;
}
