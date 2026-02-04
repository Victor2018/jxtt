package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索列表item info
 * @params
 */

public class SearchItemInfo implements Serializable {
    public SearchItemInfo(){}
    private int topicId;//话题ID
    private int id;//热门话题ID
    private String topicName;//话题名称
    private String topicUrl;//话题封面

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getTopicUrl() {
        return topicUrl;
    }

    public void setTopicUrl(String topicUrl) {
        this.topicUrl = topicUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}