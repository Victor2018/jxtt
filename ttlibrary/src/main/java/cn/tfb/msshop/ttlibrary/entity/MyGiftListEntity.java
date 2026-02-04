package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class MyGiftListEntity implements Serializable {

    private int status;
    private String name;
    private String content;
    private String imgUrl;

    public MyGiftListEntity() {
    }

    public MyGiftListEntity(int status, String name, String content, String imgUrl) {
        this.status = status;
        this.name = name;
        this.content = content;
        this.imgUrl = imgUrl;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }
}
