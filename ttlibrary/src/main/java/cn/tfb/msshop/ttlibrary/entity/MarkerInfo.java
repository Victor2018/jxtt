package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VideoSquareInfo.java
 * Author: Victor
 * Date: 2019/6/14 18:15
 * Description:
 * -----------------------------------------------------------------
 */
public class MarkerInfo {
    public VideoSquareInfo videoSquareInfo;
    public GiftInfo giftInfo;
    public ShopNewInfo shopNewInfo;//新开门店
    public ShopInfo shopInfo;//门店
    public TownInfo townInfo;//镇
    public DistributionPointInfo distributionPointInfo;//分销网点
    public DistributionPointInfo mineDistributionPointInfo;//自己的分销网点
    public RabbitInfo rabbitInfo;//兔子
    public CountyInfo countyInfo;//县
    public VillageInfo villageInfo;//县
    public SearchUserResultInfo searchUserResultInfo;//搜索返回用户优先展示
    public int markerType;//0 用户；1 自己；2 礼包；3 分销网点；4 门店；5 镇；6 兔子

}
