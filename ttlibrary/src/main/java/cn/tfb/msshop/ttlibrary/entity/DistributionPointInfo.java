package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: DistributionPointInfo.java
 * Author: Victor
 * Date: 2019/10/22 9:42
 * Description:
 * -----------------------------------------------------------------
 */
public class DistributionPointInfo {
     public String shopId;              //门店id ,
     public String shopLogUrl;          //门店图标url ,
     public String shopName;            //门店名称
     public double longitude;
     public double latitude;
     public int squareLightFlg;         //对广场点亮渠道店(分销点)：1：点亮：0:不点亮 ,
     public int userId;
     public String shopPhoto;           //店门照片 ,
     public String licensePhoto;        //营业执照
     public String businessTypeDesc;    // 一级营业类型名称 ,
     public int businessType;           //一级营业类型
     public int hasDiscount;            //是否有优惠：1:有0:无 ,
     public int cutdownType;            //优惠类型:1:折扣,2:直减 ,
     public double discountValue;       //折扣值 ,
     public double cutdownAmt;         //直减金额 ,
     public int iconType;              //查询店铺标签 0、不展示icon 1、店内促销 2、优惠券(只有特产店才用改值进行判断) ,
     public boolean infocompleted;          //是否完善资料
     public String shopAddress;//店铺地址
     public int isDense;// 店铺密集性：默认0否，1密集
     public String businessTypePhotoOff;//业务类型图片不点亮
     public String businessTypePhotoOn;//业务类型图片点亮
     @Override
     public boolean equals(Object obj) {
          if (obj instanceof  DistributionPointInfo){
               return ((shopId == null && ((DistributionPointInfo) obj).shopId == null) || (shopId!=null && shopId.equals(((DistributionPointInfo) obj).shopId)))
                       &&((shopLogUrl == null && ((DistributionPointInfo) obj).shopLogUrl == null) || (shopLogUrl!=null && shopLogUrl.equals(((DistributionPointInfo) obj).shopLogUrl)))
                       &&((shopName == null && ((DistributionPointInfo) obj).shopName == null) || (shopName!=null && shopName.equals(((DistributionPointInfo) obj).shopName)))
                       &&((shopPhoto == null && ((DistributionPointInfo) obj).shopPhoto == null) || (shopPhoto!=null && shopPhoto.equals(((DistributionPointInfo) obj).shopPhoto)))
                       &&((licensePhoto == null && ((DistributionPointInfo) obj).licensePhoto == null) || (licensePhoto!=null && licensePhoto.equals(((DistributionPointInfo) obj).licensePhoto)))
                       &&((businessTypeDesc == null && ((DistributionPointInfo) obj).businessTypeDesc == null) || (businessTypeDesc!=null && businessTypeDesc.equals(((DistributionPointInfo) obj).businessTypeDesc)))
                       &&longitude == ((DistributionPointInfo) obj).longitude && latitude == ((DistributionPointInfo) obj).latitude
                       &&squareLightFlg == ((DistributionPointInfo) obj).squareLightFlg && userId == ((DistributionPointInfo) obj).userId
                       &&businessType == ((DistributionPointInfo) obj).businessType &&hasDiscount == ((DistributionPointInfo) obj).hasDiscount
                       &&cutdownType == ((DistributionPointInfo) obj).cutdownType &&discountValue == ((DistributionPointInfo) obj).discountValue
                       &&cutdownAmt == ((DistributionPointInfo) obj).cutdownAmt && iconType == ((DistributionPointInfo) obj).iconType;
          }
          return super.equals(obj);
     }
}
