package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ProductListReq.java
 * Author: Victor
 * Date: 2019/8/21 17:45
 * Description:
 * -----------------------------------------------------------------
 */
public class ProductListReq extends BaseReq {
    public ProductResult result;

    public class ProductResult implements Serializable{
        public List<ProductInfo> data;
        public int count;
    }
}
