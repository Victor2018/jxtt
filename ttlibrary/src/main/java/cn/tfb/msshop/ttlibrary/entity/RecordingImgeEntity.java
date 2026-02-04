package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class RecordingImgeEntity implements Serializable {

    private int id;
    private int resTyp;
    private String resUrl;
    private String videoLogoUrl;
    private long resSize;
    private int width;
    private int height;
    private int serviceType;
    private int ordIdx;
    private long creTime;
    private int isDel;
    private int delUsrId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getResTyp() {
        return resTyp;
    }

    public void setResTyp(int resTyp) {
        this.resTyp = resTyp;
    }

    public String getResUrl() {
        return resUrl;
    }

    public void setResUrl(String resUrl) {
        this.resUrl = resUrl;
    }

    public long getResSize() {
        return resSize;
    }

    public void setResSize(long resSize) {
        this.resSize = resSize;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getServiceType() {
        return serviceType;
    }

    public void setServiceType(int serviceType) {
        this.serviceType = serviceType;
    }

    public int getOrdIdx() {
        return ordIdx;
    }

    public void setOrdIdx(int ordIdx) {
        this.ordIdx = ordIdx;
    }

    public long getCreTime() {
        return creTime;
    }

    public void setCreTime(long creTime) {
        this.creTime = creTime;
    }

    public int getIsDel() {
        return isDel;
    }

    public void setIsDel(int isDel) {
        this.isDel = isDel;
    }

    public int getDelUsrId() {
        return delUsrId;
    }

    public void setDelUsrId(int delUsrId) {
        this.delUsrId = delUsrId;
    }

    public String getVideoLogoUrl() {
        return videoLogoUrl;
    }

    public void setVideoLogoUrl(String videoLogoUrl) {
        this.videoLogoUrl = videoLogoUrl;
    }
}
