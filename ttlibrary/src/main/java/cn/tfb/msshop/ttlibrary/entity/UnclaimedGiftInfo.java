package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author AJY
 * @date 2019/8/26
 * @description
 */
public class UnclaimedGiftInfo implements Serializable {

    public int fromUserId;              //发送用户ID
    public String giftAddress;          //礼物地址
    public double giftTotalAmt;         //礼物总金额
    public String logo;                 //用户图标
    public String nickName;             //用户昵称
    public int plainRunTimes;           //动画运行次数
    public String fallDownPicUrl;       //掉落礼包的图片
    public String giftName;             //礼包名称
    public String giftPicUrl;           //礼包图片
    public String latitude;             //礼包所在纬度
    public String longitude;            //礼包所在经度
}
