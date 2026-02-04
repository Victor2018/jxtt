package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class TopicInfo implements Serializable {

    public TopicInfo() {

    }

    public TopicInfo(String topicName) {
        this.topicName = topicName;
    }

    private int topicId;//话题ID
    private int playNum;//播放次数
    private int videoNum;//视频数量
    private String topicName;//所属话题
    private String iconUrl;//icon地址
    private String picUrl;//封面地址
    private int ranking;//打榜 0 默认 1 打榜
    private int effective;//是否失效 0 失效，1 生效
    private String topicDesc;//話題描述
    private List<TTVideoInfo> data;

    public int getPlayNum() {
        return playNum;
    }

    public void setPlayNum(int playNum) {
        this.playNum = playNum;
    }

    public int getVideoNum() {
        return videoNum;
    }

    public void setVideoNum(int videoNum) {
        this.videoNum = videoNum;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getPicUrl() {
        return picUrl;
    }

    public void setPicUrl(String picUrl) {
        this.picUrl = picUrl;
    }

    public List<TTVideoInfo> getData() {
        return data;
    }

    public void setData(List<TTVideoInfo> data) {
        this.data = data;
    }

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }

    public int getEffective() {
        return effective;
    }

    public void setEffective(int effective) {
        this.effective = effective;
    }

    public String getTopicDesc() {
        return topicDesc;
    }

    public void setTopicDesc(String topicDesc) {
        this.topicDesc = topicDesc;
    }
}
