package cn.tfb.msshop.widget.entity;

import java.util.LinkedList;

/**
 * 作者：mogo on 2018/1/2 17:07
 * 邮箱：578491743@qq.com
 */

public class FourLevelCityEntity {
    public String cityid;
    public String cityname;
    public String cityFid;
    public LinkedList<FourLevelCountyEntity> county;
}
