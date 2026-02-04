package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TTVideoInfo implements Serializable {
    private int id;
    private int userId;
    private String userName;
    private String userLogo;
    private String addressId;
    private String videoLogo;
    private String videoUrl;
    private String videoExplain;
    private double latitude;
    private double longitude;
    private String issueTime;
    private int likeCount;
    private int playNum;
    private String stick;
    private String geoDistance;
    private int commentNum;
    private int isLike;
    private int isShopOwner;
    private String shopId;
    private String shopType;
    private String shopName;    //店铺名称
    private boolean isPublish = false;
    private int progress;
    private int isCheck;
    private String province = "";
    private String county = "";
    private String town = "";
    private String city = "";
    private int shareNum;
    private String remark;
    private int topicId;
    private String topicName;
    private String ranking;
    private int isFollow;
    private String hometownNum;
    public int effective;
    private UserAdverise userAdverise;
    private int setPrivacy;  //是否开启隐私 0-关闭   1-开启

    private int gitfStatus;  //礼品领取状态 0，没有 ，1，有  2，自己已经领取

    private int giftType;   //礼包类型  2 普通  4拼团

    private String giftId;      //礼物Id

    private String giftUrl;  //礼物链接

    private String giftPicUrl;  //礼物图片链接

    private String giftName;    //礼物名称

    private int isDownload;     //是否可下载 0可下载  1不可下载

    private int relProductId;   //当关联的资源类型 relResTyp 为 2 商品时，这个表示商品ID，用户APP内打开原生商品详情页

    private List<VoiceInfo> voiceList;

    private int voiceSize;

    private int relResTyp;       //关联资源类型：0：未关联 1:广告，2:商品, 3:服务
    private int relResId;        //关联资源的id
    private String relResShortTitle; //关联资源短标题
    private String relResTitle;     //关联资源标题
    private String relResUrl;       //关联资源url
    private int relResIsShelf;   //关联资源0下架 1上架
    private int longVideoFlag;   //视频类型：0短视频 1长视频
    private String relMainPic;      //关联资源主图url
    private String musicName;    //音乐名


    private int streetId;       //镇ID

    private int isCollection;       //是否收藏  0、未收藏  1、已收藏


    public long videoLong;

    //适配器需要 语音评论列表开关
    public boolean isOpen;

    //适配器需要 是否已经显示过视频中商品信息面板
    public boolean hasShowShopLyout;

    private String showTown;

    private int showVideoCount;

    public int getStreetId() {
        return streetId;
    }

    public void setStreetId(int streetId) {
        this.streetId = streetId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public int getIsCollection() {
        return isCollection;
    }

    public void setIsCollection(int isCollection) {
        this.isCollection = isCollection;
    }

    public int getRelProductId() {
        return relProductId;
    }

    public void setRelProductId(int relProductId) {
        this.relProductId = relProductId;
    }

    public String getGiftPicUrl() {
        return giftPicUrl;
    }

    public void setGiftPicUrl(String giftPicUrl) {
        this.giftPicUrl = giftPicUrl;
    }

    public String getGiftName() {
        return giftName;
    }

    public void setGiftName(String giftName) {
        this.giftName = giftName;
    }

    public int getGiftType() {
        return giftType;
    }

    public void setGiftType(int giftType) {
        this.giftType = giftType;
    }

    public int getIsDownload() {
        return isDownload;
    }

    public void setIsDownload(int isDownload) {
        this.isDownload = isDownload;
    }

    public int getRelResTyp() {
        return relResTyp;
    }

    public void setRelResTyp(int relResTyp) {
        this.relResTyp = relResTyp;
    }

    public int getRelResId() {
        return relResId;
    }

    public void setRelResId(int relResId) {
        this.relResId = relResId;
    }

    public String getRelResShortTitle() {
        return relResShortTitle;
    }

    public void setRelResShortTitle(String relResShortTitle) {
        this.relResShortTitle = relResShortTitle;
    }

    public String getRelResTitle() {
        return relResTitle;
    }

    public void setRelResTitle(String relResTitle) {
        this.relResTitle = relResTitle;
    }

    public String getRelResUrl() {
        return relResUrl;
    }

    public void setRelResUrl(String relResUrl) {
        this.relResUrl = relResUrl;
    }

    public int getRelResIsShelf() {
        return relResIsShelf;
    }

    public void setRelResIsShelf(int relResIsShelf) {
        this.relResIsShelf = relResIsShelf;
    }

    public int getLongVideoFlag() {
        return longVideoFlag;
    }

    public void setLongVideoFlag(int longVideoFlag) {
        this.longVideoFlag = longVideoFlag;
    }

    public String getRelMainPic() {
        return relMainPic;
    }

    public void setRelMainPic(String relMainPic) {
        this.relMainPic = relMainPic;
    }

    public String getMusicName() {
        return musicName;
    }

    public void setMusicName(String musicName) {
        this.musicName = musicName;
    }

    public int getGitfStatus() {
        return gitfStatus;
    }

    public void setGitfStatus(int gitfStatus) {
        this.gitfStatus = gitfStatus;
    }

    public String getGiftId() {
        return giftId;
    }

    public void setGiftId(String giftId) {
        this.giftId = giftId;
    }

    public String getGiftUrl() {
        return giftUrl;
    }

    public void setGiftUrl(String giftUrl) {
        this.giftUrl = giftUrl;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCounty() {
        return county;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public String getShowTown() {
        return showTown;
    }

    public void setShowTown(String showTown) {
        this.showTown = showTown;
    }

    public int getShowVideoCount() {
        return showVideoCount;
    }

    public void setShowVideoCount(int showVideoCount) {
        this.showVideoCount = showVideoCount;
    }

    public UserAdverise getUserAdverise() {
        return userAdverise;
    }

    public void setUserAdverise(UserAdverise userAdverise) {
        this.userAdverise = userAdverise;
    }

    public void setIsShelf(int isShelf) {
        this.isShelf = isShelf;
    }

    public int getIsShelf() {
        return isShelf;
    }

    private int isShelf;//0-下架    1-上架



    //适配器需要
    private int showType;//区分本镇本县
    private boolean isUpdataVideo;
    private String advUrl;

    public int getVoiceSize() {
        return voiceSize;
    }

    public void setVoiceSize(int voiceSize) {
        this.voiceSize = voiceSize;
    }

    public List<VoiceInfo> getVoiceList() {
        if (voiceList == null) voiceList = new ArrayList<>();
        return voiceList;
    }

    public void setVoiceList(List<VoiceInfo> voiceList) {
        this.voiceList = voiceList;
    }

    public TTVideoInfo() {

    }

    public TTVideoInfo(String userName, String videoExplain) {
        this.userName = userName;
        this.videoExplain = videoExplain;
    }

    public int getSetPrivacy() {
        return setPrivacy;
    }

    public void setSetPrivacy(int setPrivacy) {
        this.setPrivacy = setPrivacy;
    }

    public String getAdvUrl() {
        return advUrl;
    }

    public void setAdvUrl(String advUrl) {
        this.advUrl = advUrl;
    }

    public String getHometownNum() {
        return hometownNum;
    }

    public void setHometownNum(String hometownNum) {
        this.hometownNum = hometownNum;
    }

    public int getIsFollow() {
        return isFollow;
    }

    public void setIsFollow(int isFollow) {
        this.isFollow = isFollow;
    }

    public boolean isUpdataVideo() {
        return isUpdataVideo;
    }

    public void setUpdataVideo(boolean updataVideo) {
        isUpdataVideo = updataVideo;
    }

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

    public String getRanking() {
        return ranking;
    }

    public void setRanking(String ranking) {
        this.ranking = ranking;
    }

    public int getShowType() {
        return showType;
    }

    public void setShowType(int showType) {
        this.showType = showType;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getShareNum() {
        return shareNum;
    }

    public void setShareNum(int shareNum) {
        this.shareNum = shareNum;
    }

    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserLogo() {
        return userLogo;
    }

    public void setUserLogo(String userLogo) {
        this.userLogo = userLogo;
    }

    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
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

    public String getStick() {
        return stick;
    }

    public void setStick(String stick) {
        this.stick = stick;
    }

    public String getGeoDistance() {
        return geoDistance;
    }

    public void setGeoDistance(String geoDistance) {
        this.geoDistance = geoDistance;
    }

    public int getCommentNum() {
        return commentNum;
    }

    public void setCommentNum(int commentNum) {
        this.commentNum = commentNum;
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

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getShopType() {
        return shopType;
    }

    public void setShopType(String shopType) {
        this.shopType = shopType;
    }

    public boolean isPublish() {
        return isPublish;
    }

    public void setPublish(boolean publish) {
        isPublish = publish;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getIsCheck() {
        return isCheck;
    }

    public void setIsCheck(int isCheck) {
        this.isCheck = isCheck;
    }
}
