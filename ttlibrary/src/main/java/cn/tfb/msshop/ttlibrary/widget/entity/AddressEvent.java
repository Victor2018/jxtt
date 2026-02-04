package cn.tfb.msshop.ttlibrary.widget.entity;

import android.text.TextUtils;

import java.io.Serializable;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/10/12)
 */
public class AddressEvent implements Serializable{

    public String province;
    public String city;
    public String area;
    public String town;
    public int provinceId;
    public int cityId;
    public int areaId;
    public int townId;
    public String address;
    public String latitude;
    public String longitude;

    public int level;


    public String getTownAddress(){
        return (province==null?"":province) + (city==null?"":city) +(area==null?"":area)  +(town==null?"":town);
    }

    public boolean isDetail(){
        return isEmpty(province,city,area,town) && isNoNull(provinceId,cityId,areaId,townId);
    }

    private boolean isNoNull(int... ints){
        for (int anInt : ints) {
            if (anInt ==0) {
                return false;
            }
        }
        return true;
    }


    public boolean isEmpty(String... strings){
        for (String string : strings) {
            if (TextUtils.isEmpty(string)){
                return false;
            }
        }
        return true;
    }


}
