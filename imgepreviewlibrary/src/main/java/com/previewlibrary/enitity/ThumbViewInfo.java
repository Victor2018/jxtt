package com.previewlibrary.enitity;

import android.graphics.Rect;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by yangc on 2017/4/26.
 * E-Mail:yangchaojiang@outlook.com
 * Deprecated: 图片预览实体类
 */
public class ThumbViewInfo implements Parcelable {

    private String url;  //图片地址
    private int baseImg; //默认图片Id
    private Rect mBounds; // 记录坐标

    public ThumbViewInfo(String url) {
        this.url = url;
    }

    public ThumbViewInfo(String url, int baseImg) {
        this.url = url;
        this.baseImg = baseImg;
    }

    public ThumbViewInfo(String url, int baseImg, Rect mBounds) {
        this.url = url;
        this.baseImg = baseImg;
        this.mBounds = mBounds;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Rect getBounds() {
        return mBounds;
    }

    public void setBounds(Rect bounds) {
        mBounds = bounds;
    }

    public int getBaseImg() {
        return baseImg;
    }

    public void setBaseImg(int baseImg) {
        this.baseImg = baseImg;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.url);
        dest.writeInt(this.baseImg);
        dest.writeParcelable(this.mBounds, flags);
    }

    protected ThumbViewInfo(Parcel in) {
        this.url = in.readString();
        this.baseImg = in.readInt();
        this.mBounds = in.readParcelable(Rect.class.getClassLoader());
    }

    public static final Creator<ThumbViewInfo> CREATOR = new Creator<ThumbViewInfo>() {
        @Override
        public ThumbViewInfo createFromParcel(Parcel source) {
            return new ThumbViewInfo(source);
        }

        @Override
        public ThumbViewInfo[] newArray(int size) {
            return new ThumbViewInfo[size];
        }
    };
}
