package cn.tfb.msshop.ttlibrary.entity;

import android.text.TextUtils;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ProductInfo.java
 * Author: Victor
 * Date: 2019/8/21 17:45
 * Description:
 * -----------------------------------------------------------------
 */
public class ProductInfo implements Serializable {

    @JSONField(serialize = false)
    public int amount;//商品库存数
    @JSONField(serialize = false)
    public int isInShelf;//商品上下架状态
    @JSONField(serialize = false)
    public int productId;//SKUid
    @JSONField(serialize = false)
    public int salesVolume;//销售量
    public String productFullTitle;//商品标题
    public String productMainImgUrl;//商品主图url
    @JSONField(serialize = false)
    public String viewProductUrl;//商品详细页url
    public String sellPrice;//商品页面价
    public double shareProfit;//推广分润

    @JSONField(serialize = false)
    public String productShortTitle;//商品短标题
    @JSONField(serialize = false)
    public int editAction;//0 编辑，1 取消添加

    public int mprodId;//商品ID
    @JSONField(serialize = false)
    public String type;//类型 分为商品和服务

    public int woDian;//是否显示我店标识。  0不显示 1展示。
    public String mproType;//商品类型( 2 10 海外购 3京东 4特产 5点宝店 6,7自营 8苏宁)


    public TTTMGoodsBean toTMGood() {
        TTTMGoodsBean bean = new TTTMGoodsBean();
        bean.type = "1";
        bean.cover = productMainImgUrl;
        bean.editTitle = productShortTitle;
        bean.id = mprodId + "";
        bean.price = sellPrice;
        bean.profit = shareProfit + "";
        bean.skuId = productId + "";
        bean.title = productFullTitle;
        bean.resourceUrl = this.viewProductUrl;
        return bean;
    }

    public ProductInfo() {
    }

    public ProductInfo(TTTMGoodsBean bean) {
        if (bean == null && !"1".equals(bean.type)) return;
        this.productId = TextUtils.isEmpty(bean.skuId) ? 0 : Integer.parseInt(bean.skuId);
        this.productMainImgUrl = bean.cover;
        this.productShortTitle = bean.editTitle;
        this.mprodId = TextUtils.isEmpty(bean.id) ? 0 : Integer.parseInt(bean.id);
        this.sellPrice = bean.price;
        this.shareProfit = TextUtils.isEmpty(bean.profit) ? 0 : Double.parseDouble(bean.profit);
        this.productFullTitle = bean.title;
        this.viewProductUrl = bean.resourceUrl;
    }

}
