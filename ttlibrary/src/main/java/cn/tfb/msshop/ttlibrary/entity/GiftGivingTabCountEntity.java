package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

public class GiftGivingTabCountEntity implements Serializable {

    private int videoCount;
    private int voiceCount;

    public int getVideoCount() {
        return videoCount;
    }

    public void setVideoCount(int videoCount) {
        this.videoCount = videoCount;
    }

    public int getVoiceCount() {
        return voiceCount;
    }

    public void setVoiceCount(int voiceCount) {
        this.voiceCount = voiceCount;
    }
}
