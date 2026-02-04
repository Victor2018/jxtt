package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class SearchUserResultInfo implements Serializable {

    public SearchUserResultInfo() {

    }

    public int id;
    public String petName;//用户名称
    public String userPic;
    public String logo;//用户头像
    public String name;//用戶昵稱
    public String address;//用户地址
    public String hometownNum;//家乡号
    public String userId;//用户ID
    public String userName;//用戶真實名字
    public int isFollow;//是否关注 0 未关注 1 已关注
    public String shopName;//店名
    public int setPrivacy;  //是否开启隐私 0-关闭   1-开启

    public String addressBookName;
    public String agentLevel;
    public int agentLevelInt;
    public String backgroundPic;
    public int headPicType;
    public boolean inAddressBook;
    public String ischeck;
    public String isphone;
    public String isregister;
    public String latitude;
    public String latude;
    public String loginTime;
    public String longitude;
    public String lotude;
    public String nickName;
    public String shopId;
    public String shopPic;
    public String shopType;
    public String userNumber;
    public String userType;
    public int userTypeInt;
    public String windowNickName;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}