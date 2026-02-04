package cn.tfb.msshop.ttlibrary.entity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public class TTUserAccount{

    /**
     * 是否为黑名单 0 不是 ，1是
     */
    private int isBlacklist;
    /**
     * 是否设置了家乡地址 0，未设置， 1设置了
     */
    private int isSetAddress;
    /**
     * 地址信息 （如果是没有设置家乡地的则为空，一下是地址信息的对象字段）
     */
    private AddressInfo headlineHomeAddress;
    /**
     * 是否实名认证 0表示未提交 ，
     * 1表示审核通过，
     * 2表示审核中，
     * 3表示审核不通过
     */
    private int ischeck;
    /**
     * 是否同意协议
     */
    private int isRead;

    /**
     * 身份 -1 普通用户 0 已报名村文建用户 1、站长 2、村文建代表 3表示预备文村建 4预备站长
     */
    private int role;

    private int switchs;

    private int publishVideoCount;
    /**
     * 家乡号
     */
    private String hometownNum;

    /**
     * 是否开始隐私开关 0关闭  1已开启
     */
    private int setPrivacy;

    /**
     *设置广场智能名片 0-关闭 1-开启
     */
    private int setCardSwith;

    /**
     * 线下店铺id
     */
    private int offLineshopId;

    public void setOffLineshopId(int offLineshopId) {
        this.offLineshopId = offLineshopId;
    }

    public int getOffLineshopId() {
        return offLineshopId;
    }

    public int getSetCardSwith() {
        return setCardSwith;
    }

    public void setSetCardSwith(int setCardSwith) {
        this.setCardSwith = setCardSwith;
    }

    /**
     * 用户头像（普通用户为个人头像，店主为店铺店铺头像）
     */
    private String userLog;

    /**
     * 用户名（普通用户为昵称，店主为店铺名）
     */
    private String username;

    /**
     * 真实姓名
     */
    private String truncName;
    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户手机号码
     */
    private String mbPhn;

    /**
     * 用户个人头像
     */
    private String userLog2;

    /**
     * 用户类型（1.普通用户 2.店主）
     */
    private int type;

    /**
     * 登陆时间
     */
    private String loginTime;

    /**
     * 登陆城市
     */
    private String city;

    private double latitude;

    private double longitude;
    /**
     * 采集视频开关 0关 1开
     */
    private int vedioLibSwitch;


    /**
     * 视频添加商品权限 1能  0不能
     */
    private int hasPriVideoRelProduct;

    private String shopId;//店铺id

    private boolean dfml;//地方名录开关

    private int headPicType;//头像类型：1.普通用户（不加头像框），2.村文建代表，3.站长，4.一级代理商，5.店长


    private int offLinePointSquareLightFlg;// 对广场点亮渠道店(分销点)：1：点亮：0:不点亮 ,

    private int offLinePointshopId;// 如有分销点返回分销点id ,

    private int setAircraftAnimation;//设置飞机动画 0-关闭 1-开启 ,

    private int setAircraftMusic;//设置飞机音效 0-关闭 1-开启 ,

    private int setNewyearBlessing;//设置新春孔明灯祝福语弹幕 0-关闭 1-开启

    private boolean infocompleted;//渠道店是否完善资料

    public boolean getInfocompleted() {
        return infocompleted;
    }

    public void setInfocompleted(boolean infocompleted) {
        this.infocompleted = infocompleted;
    }

    public String getMbPhn() {
        return mbPhn;
    }

    public void setMbPhn(String mbPhn) {
        this.mbPhn = mbPhn;
    }

    public int getSetAircraftAnimation() {
        return setAircraftAnimation;
    }

    public void setSetAircraftAnimation(int setAircraftAnimation) {
        this.setAircraftAnimation = setAircraftAnimation;
    }

    public int getSetAircraftMusic() {
        return setAircraftMusic;
    }

    public void setSetAircraftMusic(int setAircraftMusic) {
        this.setAircraftMusic = setAircraftMusic;
    }

    public int getSetNewyearBlessing() {
        return setNewyearBlessing;
    }

    public void setSetNewyearBlessing(int setNewyearBlessing) {
        this.setNewyearBlessing = setNewyearBlessing;
    }

    public int getHeadPicType() {
        return headPicType;
    }

    public void setHeadPicType(int headPicType) {
        this.headPicType = headPicType;
    }

    public int getOffLinePointshopId() {
        return offLinePointshopId;
    }

    public void setOffLinePointshopId(int offLinePointshopId) {
        this.offLinePointshopId = offLinePointshopId;
    }

    public int getOffLinePointSquareLightFlg() {
        return offLinePointSquareLightFlg;
    }

    public void setOffLinePointSquareLightFlg(int offLinePointSquareLightFlg) {
        this.offLinePointSquareLightFlg = offLinePointSquareLightFlg;
    }

    public boolean isDfml() {
        return dfml;
    }

    public void setDfml(boolean dfml) {
        this.dfml = dfml;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getShopId() {
        return shopId;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getUserLog2() {
        return userLog2;
    }

    public void setUserLog2(String userLog2) {
        this.userLog2 = userLog2;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getHasPriVideoRelProduct() {
        return hasPriVideoRelProduct;
    }

    public void setHasPriVideoRelProduct(int hasPriVideoRelProduct) {
        this.hasPriVideoRelProduct = hasPriVideoRelProduct;
    }

    public int getVedioLibSwitch() {
        return vedioLibSwitch;
    }

    public void setVedioLibSwitch(int vedioLibSwitch) {
        this.vedioLibSwitch = vedioLibSwitch;
    }

    public String getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(String loginTime) {
        this.loginTime = loginTime;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public String getUserLog() {
        return userLog;
    }

    public void setUserLog(String userLog) {
        this.userLog = userLog;
    }

    public String getTruncName() {
        return truncName;
    }

    public void setTruncName(String truncName) {
        this.truncName = truncName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getHometownNum() {
        return hometownNum;
    }

    public void setHometownNum(String hometownNum) {
        this.hometownNum = hometownNum;
    }

    public int getSetPrivacy() {
        return setPrivacy;
    }

    public void setSetPrivacy(int setPrivacy) {
        this.setPrivacy = setPrivacy;
    }

    public int getPublishVideoCount() {
        return publishVideoCount;
    }

    public void setPublishVideoCount(int publishVideoCount) {
        this.publishVideoCount = publishVideoCount;
    }

    public int getSwitchs() {
        return switchs;
    }

    public void setSwitchs(int switchs) {
        this.switchs = switchs;
    }

    public int getIsRead() {
        return isRead;
    }

    public void setIsRead(int isRead) {
        this.isRead = isRead;
    }

    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
    }

    public int getIscheck() {
        return ischeck;
    }

    public void setIscheck(int ischeck) {
        this.ischeck = ischeck;
    }

    public int getIsBlacklist() {
        return isBlacklist;
    }

    public void setIsBlacklist(int isBlacklist) {
        this.isBlacklist = isBlacklist;
    }

    public int getIsSetAddress() {
        return isSetAddress;
    }

    public void setIsSetAddress(int isSetAddress) {
        this.isSetAddress = isSetAddress;
    }

    public AddressInfo getHeadlineHomeAddress() {
        return headlineHomeAddress;
    }

    public void setHeadlineHomeAddress(AddressInfo headlineHomeAddress) {
        this.headlineHomeAddress = headlineHomeAddress;
    }
}
