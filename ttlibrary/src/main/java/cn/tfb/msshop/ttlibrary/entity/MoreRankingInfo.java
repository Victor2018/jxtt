package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * 更多榜单 item 实体
 */
public class MoreRankingInfo implements Serializable {
    private String topicName;//话题描述名称
    private String topicDesc;//话题描述
    private int voteCount;//总投票数量
    private int topicId;//话题id
    private String topicUrl;//话题图片地址
    private int vedioCount;
    private String createTime;
    private int effective; //是否进行中：1代表进行中，0代表已经结束 ,
    private int myVoteCount;
    private String updateTime;
    public MoreRankingInfo() {
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getTopicDesc() {
        return topicDesc;
    }

    public void setTopicDesc(String topicDesc) {
        this.topicDesc = topicDesc;
    }

    public Integer getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(Integer voteCount) {
        this.voteCount = voteCount;
    }

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public String getTopicUrl() {
        return topicUrl;
    }

    public void setTopicUrl(String topicUrl) {
        this.topicUrl = topicUrl;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }

    public int getVedioCount() {
        return vedioCount;
    }

    public void setVedioCount(int vedioCount) {
        this.vedioCount = vedioCount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public int getEffective() {
        return effective;
    }

    public void setEffective(int effective) {
        this.effective = effective;
    }

    public int getMyVoteCount() {
        return myVoteCount;
    }

    public void setMyVoteCount(int myVoteCount) {
        this.myVoteCount = myVoteCount;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }
}
