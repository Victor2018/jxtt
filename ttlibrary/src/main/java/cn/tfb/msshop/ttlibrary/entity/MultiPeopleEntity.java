package cn.tfb.msshop.ttlibrary.entity;

import com.chad.library.adapter.base.entity.MultiItemEntity;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class MultiPeopleEntity implements MultiItemEntity {
    public static final int TYPE_HEAD = 0x90;
    public static final int TYPE_DATA = 0x91;

    public String headName;

    public HometownerInfo info;

    public boolean isNearby;

    private int itemType;


    @Override
    public int getItemType() {
        return itemType;
    }

    public MultiPeopleEntity(String headName) {
        this.itemType = TYPE_HEAD;
        this.headName = headName;
    }

    public MultiPeopleEntity(HometownerInfo info) {
        this.itemType = TYPE_DATA;
        this.info = info;
    }

    public MultiPeopleEntity(HometownerInfo info,boolean isNearby) {
        this.itemType = TYPE_DATA;
        this.info = info;
        this.isNearby = isNearby;
    }
}
