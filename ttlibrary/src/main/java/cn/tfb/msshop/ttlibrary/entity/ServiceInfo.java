package cn.tfb.msshop.ttlibrary.entity;

import android.text.TextUtils;

import java.io.Serializable;

public class ServiceInfo implements Serializable {

    public ServiceInfo() {
    }

    public String createTime;//创建时间 ,
    public String firstLevel;//一级代理商分润
    public String goodsImage;//图片地址
    public String goodsName;//业务名称/商品名称
    public int goodsStatus;//带货状态：0表示已带货，1表示未带货
    public int id;
    public int isDel;//是否删除：0表示正常，1表示删除 ,
    public int marketNumber;//销售量
    public int marketStatus;//销售状态：0表示上架，1表示下架 ,
    public String operation;//操作人
    public double pmdAmount;//分润
    public String price;//价格
    public int recommendStatus;//推荐状态 0表示未推荐，1表示已推荐 ,
    public String secondLevel;//二级代理商分润
    public String seesawTime;//上下架时间
    public String serviceType;//服务分类
    public String serviceUrl;//商品服务地址
    public int skuId;   //SKUID
    public int sort;//排序字段
    public String thirdLevel;//三级代理商分润
    public String updateTime;//更新时间
    public String productShortTitle;//短标题


    public TTTMGoodsBean toTMGood(){
        TTTMGoodsBean bean = new TTTMGoodsBean();
        bean.type = "2";
        bean.cover = goodsImage;
        bean.editTitle = productShortTitle;
        bean.id = id+"";
        bean.price = price;
        bean.profit = pmdAmount+"";
        bean.skuId = skuId+"";
        bean.title = goodsName;
        bean.resourceUrl = serviceUrl;
        return bean;
    }

    public ServiceInfo (TTTMGoodsBean bean){
        if (bean == null && !"1".equals(bean.type)) return;
        this.skuId = TextUtils.isEmpty(bean.skuId)?0:Integer.parseInt(bean.skuId);
        this.goodsImage = bean.cover;
        this.productShortTitle = bean.editTitle;
        this.id = TextUtils.isEmpty(bean.id)?0:Integer.parseInt(bean.id);
        this.price = bean.price;
        this.pmdAmount = TextUtils.isEmpty(bean.profit)?0:Double.parseDouble(bean.profit);
        this.goodsName = bean.title;
        this.serviceUrl = bean.resourceUrl;
    }
}
