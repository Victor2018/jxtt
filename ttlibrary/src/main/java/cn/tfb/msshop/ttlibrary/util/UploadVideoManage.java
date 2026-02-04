package cn.tfb.msshop.ttlibrary.util;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class UploadVideoManage {

    private static final String SP_NAME = "jxtt_upload_video_sp";
    private static final String SP_KEY_VIDEO_LISG = "upload_video_list";

    private static class Holder{
        public static final UploadVideoManage instance = new UploadVideoManage();
    }

    private UploadVideoManage(){}

    public static UploadVideoManage getInstance(){
        return Holder.instance;
    }

    private SharedPreferences spf;

    private List<UploadVideoInfo> list = new ArrayList<>();


    public void addVideo(UploadVideoInfo info){
        if (!list.contains(info)){
            list.add(info);
        }
    }


    public void removeVideo(UploadVideoInfo info){
        list.remove(info);
    }

    public void push(){

    }

    public class UploadVideoInfo{
        public String userId;
        public String longitude;
        public String latitude;
        public String videologo;
        public String videourl;
        public String videoexplain;
        public String address;
        public String fileid;

        public UploadVideoInfo(String userId, String longitude, String latitude, String videologo, String videourl, String videoexplain, String address, String fileid) {
            this.userId = userId;
            this.longitude = longitude;
            this.latitude = latitude;
            this.videologo = videologo;
            this.videourl = videourl;
            this.videoexplain = videoexplain;
            this.address = address;
            this.fileid = fileid;
        }
    }
}
