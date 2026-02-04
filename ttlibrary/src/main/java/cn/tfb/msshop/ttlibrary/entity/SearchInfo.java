package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索列表info
 * @params
 */

public class SearchInfo implements Serializable {

    public SearchInfo() {
    }

    private String content;//關鍵字内容
    private List<SearchItemInfo> hotTopicData;// 热门话题
    private List<String> keywordData;//关键字
    private List<ShopDetailData> shopData;//店铺信息
    private List<MoreRankingInfo> topicData;//家乡之最榜单集合
    private List<SearchUserResultInfo> userData;//用户信息
    private SearchVideoInfo videoData;//视频
    private List<ProductInfo> products;//商品list
    //    private List<ProductInfo> products;//商品list
    private List<TopicInfo> topicDataList;//搜索話題結果list
    private List<CategoryInfo> categoryInfos;//三级类目
    private List<AdveriseDataInfo> adveriseData;//廣告

    public List<TopicInfo> getTopicDataList() {
        return topicDataList;
    }

    public void setTopicDataList(List<TopicInfo> topicDataList) {
        this.topicDataList = topicDataList;
    }

    public List<SearchItemInfo> getHotTopicData() {
        return hotTopicData;
    }

    public void setHotTopicData(List<SearchItemInfo> hotTopicData) {
        this.hotTopicData = hotTopicData;
    }

    public List<MoreRankingInfo> getTopicData() {
        return topicData;
    }

    public void setTopicData(List<MoreRankingInfo> topicData) {
        this.topicData = topicData;
    }

    public SearchVideoInfo getVideoData() {
        return videoData;
    }

    public void setVideoData(SearchVideoInfo videoData) {
        this.videoData = videoData;
    }

    //
    public List<AdveriseDataInfo> getAdveriseData() {
        return adveriseData;
    }

    public void setAdveriseData(List<AdveriseDataInfo> adveriseData) {
        this.adveriseData = adveriseData;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getKeywordData() {
        return keywordData;
    }

    public void setKeywordData(List<String> keywordData) {
        this.keywordData = keywordData;
    }

    public List<ShopDetailData> getShopData() {
        return shopData;
    }

    public void setShopData(List<ShopDetailData> shopData) {
        this.shopData = shopData;
    }

    public List<SearchUserResultInfo> getUserData() {
        return userData;
    }

    public void setUserData(List<SearchUserResultInfo> userData) {
        this.userData = userData;
    }

    public List<ProductInfo> getProducts() {
        return products;
    }

    public void setProducts(List<ProductInfo> products) {
        this.products = products;
    }

    public List<CategoryInfo> getCategoryInfos() {
        return categoryInfos;
    }

    public void setCategoryInfos(List<CategoryInfo> categoryInfos) {
        this.categoryInfos = categoryInfos;
    }

    public class CategoryInfo implements Serializable {
        public String categoryid;
        public String categoryName;
    }
}
