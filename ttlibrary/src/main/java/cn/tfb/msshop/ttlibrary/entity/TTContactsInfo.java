package cn.tfb.msshop.ttlibrary.entity;

import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CN;

/**
 * @author XiangBill
 * @date 2019-3-1
 * @description 通讯录好友实体类
 * @params
 */

public class TTContactsInfo implements CN {

    private long id;

    private String name;//用户名字

    private String userHeadUrl;//用户头像地址 Base64

    private String phone;//用户号码

    private int isRegister;//是否已注册 0-否 1-是

    private String userId;

    public TTContactsInfo() {

    }

    public TTContactsInfo(long id, String name, String userHeadUrl, String phone) {
        this.id = id;
        this.name = name;
        this.userHeadUrl = userHeadUrl;
        this.phone = phone;
    }


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }


    public String getUserHeadUrl() {
        return userHeadUrl;
    }

    public void setUserHeadUrl(String userHeadUrl) {
        this.userHeadUrl = userHeadUrl;
    }


    /**
     * 以用户名字进行排序检索
     *
     * @return
     */
    @Override
    public String chinese() {
        return name;
    }

    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public boolean equals(Object obj) {
        TTContactsInfo contactsInfo = (TTContactsInfo) obj;
        return phone.equals(contactsInfo.phone);
    }

    @Override
    public int hashCode() {
        return phone.hashCode();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getIsRegister() {
        return isRegister;
    }

    public void setIsRegister(int isRegister) {
        this.isRegister = isRegister;
    }
}
