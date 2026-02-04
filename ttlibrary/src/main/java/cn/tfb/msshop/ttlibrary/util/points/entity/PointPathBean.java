package cn.tfb.msshop.ttlibrary.util.points.entity;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;

import java.io.Serializable;

/**
 * @author AJY
 * @date 2019/9/24
 * @description
 */
public class PointPathBean implements Serializable {
    @Expose(serialize = false,deserialize = false)
    public String name;
    @Expose(serialize = false,deserialize = false)
    public int hashCode;
    public String Page;
    public String Click;

}
