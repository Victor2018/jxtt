package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索结果返回列表info
 * @params
 */

public class SearchReusltInfo implements Serializable {

    public SearchReusltInfo() {

    }

    private List<SearchUserResultInfo> userData;
    private List<TopicInfo> topicDataList;
    private List<String> keywordData;
    private SearchVideoInfo videoData;//家乡之最榜单集合

    public List<SearchUserResultInfo> getUserData() {
        return userData;
    }

    public void setUserData(List<SearchUserResultInfo> userData) {
        this.userData = userData;
    }

    public List<String> getKeywordData() {
        return keywordData;
    }

    public void setKeywordData(List<String> keywordData) {
        this.keywordData = keywordData;
    }

    public SearchVideoInfo getVideoData() {
        return videoData;
    }

    public void setVideoData(SearchVideoInfo videoData) {
        this.videoData = videoData;
    }

    public List<TopicInfo> getTopicDataList() {
        return topicDataList;
    }

    public void setTopicDataList(List<TopicInfo> topicDataList) {
        this.topicDataList = topicDataList;
    }
}
