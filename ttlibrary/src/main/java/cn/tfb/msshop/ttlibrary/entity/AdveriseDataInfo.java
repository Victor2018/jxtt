package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * @author XiangBill
 * @date 2019-5-13
 * @description 搜索广告info
 * @params
 */

public class AdveriseDataInfo implements Serializable {

    public AdveriseDataInfo(){}

    private int id;
    private String name;
    private String picUrl;
    private String activityUrl;
    private String userGroup;
    private String topicLimit;
    private long validStime;
    private long validEtime;
    private int seat;
    private String createName;
    private long createTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public String getActivityUrl() {
        return activityUrl;
    }

    public void setActivityUrl(String activityUrl) {
        this.activityUrl = activityUrl;
    }

    public String getUserGroup() {
        return userGroup;
    }

    public void setUserGroup(String userGroup) {
        this.userGroup = userGroup;
    }

    public String getTopicLimit() {
        return topicLimit;
    }

    public void setTopicLimit(String topicLimit) {
        this.topicLimit = topicLimit;
    }

    public long getValidStime() {
        return validStime;
    }

    public void setValidStime(long validStime) {
        this.validStime = validStime;
    }

    public long getValidEtime() {
        return validEtime;
    }

    public void setValidEtime(long validEtime) {
        this.validEtime = validEtime;
    }

    public int getSeat() {
        return seat;
    }

    public void setSeat(int seat) {
        this.seat = seat;
    }

    public String getCreateName() {
        return createName;
    }

    public void setCreateName(String createName) {
        this.createName = createName;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
