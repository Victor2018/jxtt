package cn.tfb.msshop.ttlibrary.util.event;

import android.annotation.SuppressLint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;

public class PlayVideoEvent {

    private static class Holder {
        public static final PlayVideoEvent instance = new PlayVideoEvent();
    }

    private PlayVideoEvent() {
    }

    public static PlayVideoEvent getInstance() {
        return Holder.instance;
    }

    private List<OnVideoMsgListener> list = new ArrayList<>();


    public void addListener(OnVideoMsgListener listener) {
        if (!list.contains(listener))
            list.add(listener);
    }

    public void removeListener(OnVideoMsgListener listener) {
        list.remove(listener);
    }


    public void Send(VideoMsg msg){
        for (OnVideoMsgListener onVideoMsgListener : list) {
            if (onVideoMsgListener!=null)
            onVideoMsgListener.onVideoMsgReceive(msg);
        }
    }

    public void sendAndGone(VideoMsg msg,OnVideoMsgListener listener){
        for (OnVideoMsgListener onVideoMsgListener : list) {
            if (onVideoMsgListener!=null && listener!=null && onVideoMsgListener != listener)
                onVideoMsgListener.onVideoMsgReceive(msg);
        }
    }


    public void sendAttention(int userId){
        VideoMsg msg = new VideoMsg();
        msg.type = VideoMsg.TYPE_ATTENTION_USER;
        msg.userId = userId;
        for (OnVideoMsgListener onVideoMsgListener : list) {
            if (onVideoMsgListener!=null)
                onVideoMsgListener.onVideoMsgReceive(msg);
        }
    }

    public void sendAttention(int userId,OnVideoMsgListener listener){
        VideoMsg msg = new VideoMsg();
        msg.type = VideoMsg.TYPE_ATTENTION_USER;
        msg.userId = userId;
        for (OnVideoMsgListener onVideoMsgListener : list) {

            if (onVideoMsgListener!=null){
                if (listener!=null && onVideoMsgListener == listener){
                    return;
                }
                onVideoMsgListener.onVideoMsgReceive(msg);
            }

        }
    }


    public void sendUnAttention(int userId){
        VideoMsg msg = new VideoMsg();
        msg.type = VideoMsg.TYPE_UNATTENTION_USER;
        msg.userId = userId;
        for (OnVideoMsgListener onVideoMsgListener : list) {
            if (onVideoMsgListener!=null)
                onVideoMsgListener.onVideoMsgReceive(msg);
        }
    }

    public void sendUnAttention(int userId,OnVideoMsgListener listener){
        VideoMsg msg = new VideoMsg();
        msg.type = VideoMsg.TYPE_UNATTENTION_USER;
        msg.userId = userId;
        for (OnVideoMsgListener onVideoMsgListener : list) {
            if (onVideoMsgListener!=null && listener!=null && onVideoMsgListener != listener)
                onVideoMsgListener.onVideoMsgReceive(msg);
        }
    }

    public interface OnVideoMsgListener {
        void onVideoMsgReceive(VideoMsg msg);
    }

    public static class VideoMsg {
        public static final int TYPE_PAGE_NO = 0X05;
        public static final int TYPE_NO_MORE = 0X06;
        public static final int TYPE_LOAD_MORE = 0X07;
        public static final int TYPE_SCROLL_TO = 0x08;
        public static final int TYPE_SET_LIKE = 0x09;
        public static final int TYPE_VIDEO_UPDATA = 0x10;
        public static final int TYPE_ADD_COMMENT = 0X11;
        public static final int TYPE_ATTENTION_USER = 0X12;
        public static final int TYPE_UNATTENTION_USER = 0x13;

        public int what;
        public int type;
        public int position;
        public int videoId;
        public int userId;

        public boolean isNoMore;
        public int pageNo;

        public VideoDetailBean details;

        public List<TTVideoInfo> list;

        public List<VideoInfo> leaderboardList;

        public VideoMsg() {

        }

        public VideoMsg(int what, int position, int videoId){
            this.what = what;
            this.type = TYPE_ADD_COMMENT;
            this.position = position;
        }

        public VideoMsg(int what,int position) {
            this.what = what;
            this.type = TYPE_SCROLL_TO;
            this.position = position;
        }

        public VideoMsg(int what,int type, int position,int videoId){
            this.what = what;
            this.type = type;
            this.position = position;
            this.videoId = videoId;
        }

        public VideoMsg(int what,int type,int pageNo,boolean isNoMore) {
            this.what = what;
            this.type = type;
            this.pageNo = pageNo;
            this.isNoMore = isNoMore;
        }

        public VideoMsg(int what, List<VideoInfo> list, int pageNo, boolean isNoMore,boolean isMore){
            this.what = what;
            this.type = TYPE_LOAD_MORE;
            this.leaderboardList = list;
            this.pageNo = pageNo;
        }

        public VideoMsg(int what,List<TTVideoInfo> list,int pageNo,boolean isNoMore){
            this.what = what;
            this.type = TYPE_LOAD_MORE;
            this.list = list;
            this.pageNo = pageNo;
        }

        public VideoMsg(int what, VideoDetailBean details,int position,int videoId) {
            this.what = what;
            this.videoId = videoId;
            this.type = TYPE_VIDEO_UPDATA;
            this.details = details;
            this.position = position;
        }
    }
}
