package cn.tfb.msshop.ttlibrary.entity;

public class TTReceiveCouponBean {

    public boolean continueToReceive;
    public int continueToReceiveAmount;//还可以领取次数
    public String couponNo; //优惠券编码
    public String receiveFailMsg;//领取失败描述 ,
    public boolean receiveResult;//领取结果 true-成功；false-失败
}
