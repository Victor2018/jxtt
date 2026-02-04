package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author XiangBill
 * @date 2019-3-13
 * @description 话题视频item实体类
 * @params
 */
public class TopicItemInfo implements Serializable {

    public TopicItemInfo() {

    }

    private Integer id;//话题ID
    private Integer userId;
    private String userName;
    private Integer addressId;
    private String videoLogo;//視頻封面
    private String videoUrl;//視頻播放地址
    private String videoExplain;
    private double latitude;
    private double longitude;
    private String issueTime;
    private int commentNum;
    private int likeCount;
    private int playNum;//播放次数
    private int shareNum;//分享数量
    private int isCheck;
    private int isLike;
    private int isShopOwner;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getAddressId() {
        return addressId;
    }

    public void setAddressId(Integer addressId) {
        this.addressId = addressId;
    }

    public String getVideoLogo() {
        return videoLogo;
    }

    public void setVideoLogo(String videoLogo) {
        this.videoLogo = videoLogo;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getVideoExplain() {
        return videoExplain;
    }

    public void setVideoExplain(String videoExplain) {
        this.videoExplain = videoExplain;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getIssueTime() {
        return issueTime;
    }

    public void setIssueTime(String issueTime) {
        this.issueTime = issueTime;
    }

    public int getCommentNum() {
        return commentNum;
    }

    public void setCommentNum(int commentNum) {
        this.commentNum = commentNum;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getPlayNum() {
        return playNum;
    }

    public void setPlayNum(int playNum) {
        this.playNum = playNum;
    }

    public int getShareNum() {
        return shareNum;
    }

    public void setShareNum(int shareNum) {
        this.shareNum = shareNum;
    }

    public int getIsCheck() {
        return isCheck;
    }

    public void setIsCheck(int isCheck) {
        this.isCheck = isCheck;
    }

    public int getIsLike() {
        return isLike;
    }

    public void setIsLike(int isLike) {
        this.isLike = isLike;
    }

    public int getIsShopOwner() {
        return isShopOwner;
    }

    public void setIsShopOwner(int isShopOwner) {
        this.isShopOwner = isShopOwner;
    }
}
