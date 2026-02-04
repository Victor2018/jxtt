package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class VideoGoodsItemInfo implements Serializable {

    public VideoGoodsItemInfo() {

    }

    public VideoGoodsItemInfo(String picUrl, boolean isAdd) {
        this.isAdd = isAdd;
        this.picUrl = picUrl;
    }

    private boolean isAdd;//是否是添加，前端自己控制
    private String createTime;//图片创建时间
    private String picUrl;//图片地址
    private int userId;

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isAdd() {
        return isAdd;
    }

    public void setAdd(boolean add) {
        isAdd = add;
    }
}
