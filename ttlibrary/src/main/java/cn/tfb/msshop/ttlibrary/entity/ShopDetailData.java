package cn.tfb.msshop.ttlibrary.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ShopDetailData.java
 * Author: Victor
 * Date: 2019/10/22 15:07
 * Description:
 * -----------------------------------------------------------------
 */
public class ShopDetailData implements Serializable {
    public int dataType;                        //数据类型：1:分销网点，2:门店 ,
    public int shopId;                          //门店ID
    public int userId;                          //店主用户ID
    public int distance;                        //店铺详情时的距离:单位米 ,
    public int giftShopId;                      //线上特产店id ,
    public String giftShopType;                 //线上门店类型 ,
    public String giftShopName;                 //线上门店名称
    public String giftShopLogUrl;               //线上店铺头像
    public String giftShopJumpUrl;              //线上店铺H5地址
    public String shopLogUrl;                   //门店图标url
    public String shopName;                     //门店名称
    public String shopAddress;                  //门店地址
    public double longitude;                    //门店经度
    public double latitude;                     //门店维度
    public List<ShopProductInfo> products;      //门店热销商品 ,
    public int imType;                          //好友类型
    public String mainScope;                    //主营范围
    public UserInfo getUserIInfoRes;            //
    public List<ShopLableInfo> labels;          //标签

    public String area;
    public int canInSquareFlg;                  // 能在广场标志：1：能，0:不能 ,
    public String city;
    public String creTime;
    public String giftShopTypeDesc;
    public int hasProductFlg;
    public int id;
    public String province;
    public int recommendFlg;
    public int squareLightFlg;                  //对广场点亮渠道店(分销点)：1：点亮：0:不点亮
    public String syncTime;
    public String updateTime;
    public String userName;                     //店主姓名
    public String businessPhoneNo;              //营业电话
    public String businessTypeDesc;             //营业类型
    public List<CouponInfo> coupons;            //门店优惠券

    public String shopPhoto;                    //店门照片
    public String licensePhoto;                 //营业执照
    public int businessType;                    //营业类型
    public int hasDiscount;                     //是否有优惠：1:有0:无 ,
    public int cutdownType;                     //优惠类型:1:折扣,2:直减 ,
    public String cutdownTypeDesc;              //优惠类型中文
    public String discountDesc;                 //优惠说明 ,
    public double discountValue;                //折扣值 ,
    public double cutdownAmt;                      //直减金额
    public boolean infocompleted;               //资源是否完整:true:完整，false:不完整 ,
    public int clockTimesToday;                //总打卡次数，如没传用户id或不是渠道店，返回为null ,

    public String shopDescribe;                 //门店介绍

    public String shopStatus;// 0 开店 1 关闭 2 草稿

    public String businessTypePhotoOff;         //未点亮的图片
    public String businessTypePhotoOn;          //点亮的图片
    public String individualUserName;           //企业或者个体户姓名 ,
    public int isDense;                         //店铺密集性：默认0否，1密集 ,
    public int isQualifications;                //资质审核：0-未通过，1-已通过 ,
    public String juridicalPersonName;          //法人姓名
    public String registrationNumber;           //社会统一信用代码或注册号 ,
}
