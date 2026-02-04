package cn.tfb.msshop.ttlibrary.util.points.entity;

import com.google.gson.annotations.SerializedName;

import cn.tfb.msshop.ttlibrary.util.points.GsonUtils;

/**
 * @author AJY
 * @date 2019/10/8
 * @description
 */
public class PUserPageInteractiveDataBean<T> extends BaseSensorsDataBean<T> {

    private int Action_Kind;
    private String InterestedMan_Info;
    public PUserPageInteractiveDataBean(int action_Kind) {
        super("Headline_InterestedMan_Interact");
        this.Action_Kind = action_Kind;
    }

    public void setInterestedMan_Info(InterestedManInfo info){
        this.InterestedMan_Info = GsonUtils.gson().toJson(info);
    }

    public static class InterestedManInfo{
        public String InterestedMan_Id;
        public int Type;
        public String Phone;
        public String Map_GPS;
        public String GPS_Province;
        public String GPS_City;
        public String GPS_Area;
        public String GPS_Town;

        public void setLocation(String latitude,String longitude){
            Map_GPS = "(" + latitude+","+ longitude + ")";
        }
    }

}
