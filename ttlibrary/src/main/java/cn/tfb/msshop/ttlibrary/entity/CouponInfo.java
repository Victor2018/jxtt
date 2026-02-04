package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class CouponInfo implements Serializable {

    public String cutAmount;//优惠金额
    public String couponContent;// 优惠券内容 ,
    public String couponNo;//优惠券编码
    public boolean isSuccess;
    public CouponInfo() {

    }
}
