package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class TTInviteFriendsUserListInfo implements Serializable {

    public String userName;
    public String phoneNumber;
    public String userHeadUrl;

    public TTInviteFriendsUserListInfo(String userName, String phoneNumber, String userHeadUrl) {
        this.userName = userName;
        this.phoneNumber = phoneNumber;
        this.userHeadUrl = userHeadUrl;
    }


}
