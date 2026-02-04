package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class GiftPackageInfo implements Serializable {

    private List<GiftPackageInfoItem> data;
    private int count;

    public List<GiftPackageInfoItem> getData() {
        return data;
    }

    public void setData(List<GiftPackageInfoItem> data) {
        this.data = data;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public class GiftPackageInfoItem implements Serializable {

        private int activityId;//活动ID
        private int activityType;//活动类型 1 拼团 2 礼包领取
        private int authorId;//参与人ID
        private int currentNumber;//当前参与人数
        private String giftId;//礼包ID
        private int giftReceiveNumber;//已领取的礼包数量
        private String productMainUrl;//商品主图
        private String productTitle;//商品标题
        private int sponsorId;//赞助人ID
        private String sponsorName;//赞助人名称
        private int status;//状态 0 未成团 1 已中奖 2 未中奖 3 已过期 4 已撤回
        private int sumNumber;//需要参与的总人数
        private int type;//类型 1 我参与的 2 我发起的
        private String giftPackageUrl;//礼包跳转详情
        private String winningTime;//ka


        public int getActivityId() {
            return activityId;
        }

        public void setActivityId(int activityId) {
            this.activityId = activityId;
        }

        public int getActivityType() {
            return activityType;
        }

        public void setActivityType(int activityType) {
            this.activityType = activityType;
        }

        public int getAuthorId() {
            return authorId;
        }

        public void setAuthorId(int authorId) {
            this.authorId = authorId;
        }

        public int getCurrentNumber() {
            return currentNumber;
        }

        public void setCurrentNumber(int currentNumber) {
            this.currentNumber = currentNumber;
        }

        public String getGiftId() {
            return giftId;
        }

        public void setGiftId(String giftId) {
            this.giftId = giftId;
        }

        public int getGiftReceiveNumber() {
            return giftReceiveNumber;
        }

        public void setGiftReceiveNumber(int giftReceiveNumber) {
            this.giftReceiveNumber = giftReceiveNumber;
        }

        public String getProductMainUrl() {
            return productMainUrl;
        }

        public void setProductMainUrl(String productMainUrl) {
            this.productMainUrl = productMainUrl;
        }

        public String getProductTitle() {
            return productTitle;
        }

        public void setProductTitle(String productTitle) {
            this.productTitle = productTitle;
        }

        public int getSponsorId() {
            return sponsorId;
        }

        public void setSponsorId(int sponsorId) {
            this.sponsorId = sponsorId;
        }

        public String getSponsorName() {
            return sponsorName;
        }

        public void setSponsorName(String sponsorName) {
            this.sponsorName = sponsorName;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getSumNumber() {
            return sumNumber;
        }

        public void setSumNumber(int sumNumber) {
            this.sumNumber = sumNumber;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getGiftPackageUrl() {
            return giftPackageUrl;
        }

        public void setGiftPackageUrl(String giftPackageUrl) {
            this.giftPackageUrl = giftPackageUrl;
        }

        public String getWinningTime() {
            return winningTime;
        }

        public void setWinningTime(String winningTime) {
            this.winningTime = winningTime;
        }
    }
}
