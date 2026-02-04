package cn.tfb.msshop.ttlibrary.entity;

import java.util.ArrayList;
import java.util.List;

public class VideoDetailBean {

    /**
     * commentNum : 0
     * likeCount : 0
     * playNum : 12
     * shareNum : 0
     * isLike : 2
     */

    public int id;
    public int commentNum;
    public int likeCount;
    public int playNum;
    public int shareNum;
    public int isLike;
    public int isFollow;
    public int voiceSize;
    public int gitfStatus;
    public String giftId;
    public String giftUrl;
    public List<VoiceInfo> voiceList = new ArrayList<>();
}
