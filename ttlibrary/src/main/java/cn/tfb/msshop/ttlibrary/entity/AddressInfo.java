package cn.tfb.msshop.ttlibrary.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class AddressInfo implements Serializable {
    public String addressId;
    public String address;
    public String longitude;
    public String latitude;
    public int isDel;
    public String id;
    public String delFlag;
    public String isNewRecord;
    public int isSet;

    public int provinceId;
    public int cityId;
    public int areaId;
    public int townId;
    public String province;
    public String city;
    public String area;
    public String town;
    public String setTime;
    public String updateTime;
    public String updateUser;
    public String hometownNum;
    public int userId;
    public int isread;
    public int setPrivacy;
    public int setCardSwith;

}
