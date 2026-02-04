package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class VideoGoodsImgInfo implements Serializable {

    private String imgPath;
    private boolean isdDelete;
    private boolean isAdd;

    public VideoGoodsImgInfo() {
    }

    public VideoGoodsImgInfo(String imgPath) {
        this.imgPath = imgPath;
    }

    public VideoGoodsImgInfo(String imgPath, boolean isAdd) {
        this.imgPath = imgPath;
        this.isAdd = isAdd;
    }


    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public boolean isIsdDelete() {
        return isdDelete;
    }

    public void setIsdDelete(boolean isdDelete) {
        this.isdDelete = isdDelete;
    }

    public boolean isAdd() {
        return isAdd;
    }

    public void setAdd(boolean add) {
        isAdd = add;
    }
}
