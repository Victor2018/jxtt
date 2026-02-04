package cn.tfb.msshop.ttlibrary.widget.entity;


import java.util.LinkedList;

/**
 * 作者：mogo on 2018/1/2 17:03
 * 邮箱：578491743@qq.com
 */

public class FourLevelEntity {
    public int provinceid;
    public String provincename;
    public String provinceFid;
    public LinkedList<FourLevelCityEntity> city;
}
