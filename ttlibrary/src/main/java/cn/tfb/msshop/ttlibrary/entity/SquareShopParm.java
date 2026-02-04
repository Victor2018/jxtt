package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareShopParm.java
 * Author: Victor
 * Date: 2019/10/22 9:22
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareShopParm extends BaseParm {
    public int dataType;//数据类型 1:分销网点， 2:门店 ，3：镇信息 （可以获取多个，如获取分销网点和门店传12 ，三个都要传123）
    public double alati;
    public double alongt;
    public double blati;
    public double blongt;
    public double clati;
    public double clongt;
}
