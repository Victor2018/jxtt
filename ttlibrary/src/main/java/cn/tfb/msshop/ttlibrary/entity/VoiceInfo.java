package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author AJY
 * @date 2019/5/13
 * @description
 */
public class VoiceInfo implements Serializable {

    public String createTime;
    public int id;
    public int isDel;
    public int userId;
    public int videoId;
    public int videoType;
    public int voiceLength;
    public String voiceUrl;
    public String userLogo;
    public int setPrivacy;

    public boolean isPlaying;

    public VoiceInfo(int userId, int videoId, int voiceLength, String voiceUrl,String userLogo) {
        this.userId = userId;
        this.videoId = videoId;
        this.voiceLength = voiceLength;
        this.voiceUrl = voiceUrl;
        this.userLogo = userLogo;
    }

    public VoiceInfo() {

    }
}
