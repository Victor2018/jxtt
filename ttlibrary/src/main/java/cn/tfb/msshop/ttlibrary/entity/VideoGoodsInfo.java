package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class VideoGoodsInfo implements Serializable {

    private int applyStatus;//申请状态  0 审核中 1 审核通过 2 审核未通过 4默认未提交
    private int autheStatus;//身份认证状态 0 未认证 1 已认证
    private String autheStatusEnd;//身份证验证是否完成
    private int examineVideoCount;//审核通过视频数量
    private List<VideoGoodsItemInfo> picls;//
    private String piclsEnd;//网红认证图片 多个图片@ 拼接
    private int piclsStatus;//网红认证状态 0 未认证 1 已认证
    private int userId;
    private int videoStatus;//视频状态 0 未完成 1 已完成
    private int videoCount;//发布视频任务数（后台配置）
    private String videoEnd;//视频是否完成

    public int getAutheStatus() {
        return autheStatus;
    }

    public void setAutheStatus(int autheStatus) {
        this.autheStatus = autheStatus;
    }

    public String getAutheStatusEnd() {
        return autheStatusEnd;
    }

    public void setAutheStatusEnd(String autheStatusEnd) {
        this.autheStatusEnd = autheStatusEnd;
    }

    public int getExamineVideoCount() {
        return examineVideoCount;
    }

    public void setExamineVideoCount(int examineVideoCount) {
        this.examineVideoCount = examineVideoCount;
    }

    public int getApplyStatus() {
        return applyStatus;
    }

    public void setApplyStatus(int applyStatus) {
        this.applyStatus = applyStatus;
    }

    public List<VideoGoodsItemInfo> getPicls() {
        return picls;
    }

    public void setPicls(List<VideoGoodsItemInfo> picls) {
        this.picls = picls;
    }

    public String getPiclsEnd() {
        return piclsEnd;
    }

    public void setPiclsEnd(String piclsEnd) {
        this.piclsEnd = piclsEnd;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPiclsStatus() {
        return piclsStatus;
    }

    public void setPiclsStatus(int piclsStatus) {
        this.piclsStatus = piclsStatus;
    }

    public int getVideoStatus() {
        return videoStatus;
    }

    public void setVideoStatus(int videoStatus) {
        this.videoStatus = videoStatus;
    }

    public int getVideoCount() {
        return videoCount;
    }

    public void setVideoCount(int videoCount) {
        this.videoCount = videoCount;
    }

    public String getVideoEnd() {
        return videoEnd;
    }

    public void setVideoEnd(String videoEnd) {
        this.videoEnd = videoEnd;
    }

}
