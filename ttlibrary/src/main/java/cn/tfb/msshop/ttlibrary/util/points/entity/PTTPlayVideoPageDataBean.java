package cn.tfb.msshop.ttlibrary.util.points.entity;

import org.json.JSONObject;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;

/**
 * @author AJY
 * @date 2019/9/26
 * @description
 */
public class PTTPlayVideoPageDataBean<T> extends BaseSensorsDataBean<T> {
    public String Video_Id;
    public String Video_User_Id;
    public String Video_Desc;
    public String Video_Tag;
    public String Video_Long;
    public String Music_Name;
    public String Music_Write;
    public String Video_Topic;
    public String Video_Address;
    public int Action_Kind;

    public PTTPlayVideoPageDataBean(TTVideoInfo info ,int click_kind) {
        super( "Headline_Video_Play");
        this.Video_Id = info.getId()+"";
        this.Video_User_Id = info.getUserId()+"";
        this.Video_Desc = info.getVideoExplain();
        this.Music_Name = info.getMusicName();
        this.Video_Topic = info.getTopicName();
        this.Video_Address = info.getProvince()+info.getCity()+info.getCounty()+info.getTown();
        this.Video_Long = String.valueOf(info.videoLong);
        this.Action_Kind = click_kind;
    }


}
