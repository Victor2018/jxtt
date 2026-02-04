package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class RegisterUserInfo implements Serializable {

    public RegisterUserInfo(){}

    private int userId;
    private String nickName;//用户昵称
    private String homeAddress;//用户地址

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }
}
