package cn.tfb.msshop.ttlibrary.entity;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTShopWindowInfo implements Parcelable {

    public int userId;
    public String logo;//用户logo 有开店铺的时候为店铺logo(店铺名>用户昵称>手机号码) ,
    public String name;// 用户名 有开店的情况为店铺名(店铺名>用户昵称>手机号码)
    public int type;        //信息类型 （1.个人信息 2.店铺信息）
    public String mbPhn;        //手机号码 ,
    public String truncName;    //真实姓名 ,
    public String nickName;     //个人昵称 ,
    public String userLogs;     //个人头像 ,
    public String windowNickName;//橱窗昵称
    public String logoDefault;
    public String starName;
    public boolean mobile;

    public int agentLevel;  //代理商等级 ,
    public int shopId;      //店铺id ,
    public String shopName; // 店铺名称 ,
    public String shopType; //店铺类型(0普通(历史) 2海外 3京东 4特产 5点宝 6厂家自营 7平台自营),

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.userId);
        dest.writeString(this.logo);
        dest.writeString(this.name);
        dest.writeInt(this.type);
        dest.writeString(this.mbPhn);
        dest.writeString(this.truncName);
        dest.writeString(this.nickName);
        dest.writeString(this.userLogs);
        dest.writeString(this.windowNickName);
        dest.writeString(this.logoDefault);
        dest.writeString(this.starName);
        dest.writeByte(this.mobile ? (byte) 1 : (byte) 0);
        dest.writeInt(this.agentLevel);
        dest.writeInt(this.shopId);
        dest.writeString(this.shopName);
        dest.writeString(this.shopType);
    }

    public TTShopWindowInfo() {
    }

    protected TTShopWindowInfo(Parcel in) {
        this.userId = in.readInt();
        this.logo = in.readString();
        this.name = in.readString();
        this.type = in.readInt();
        this.mbPhn = in.readString();
        this.truncName = in.readString();
        this.nickName = in.readString();
        this.userLogs = in.readString();
        this.windowNickName = in.readString();
        this.logoDefault = in.readString();
        this.starName = in.readString();
        this.mobile = in.readByte() != 0;
        this.agentLevel = in.readInt();
        this.shopId = in.readInt();
        this.shopName = in.readString();
        this.shopType = in.readString();
    }

    public static final Parcelable.Creator<TTShopWindowInfo> CREATOR = new Parcelable.Creator<TTShopWindowInfo>() {
        @Override
        public TTShopWindowInfo createFromParcel(Parcel source) {
            return new TTShopWindowInfo(source);
        }

        @Override
        public TTShopWindowInfo[] newArray(int size) {
            return new TTShopWindowInfo[size];
        }
    };
}
