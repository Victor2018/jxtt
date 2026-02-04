package cn.tfb.msshop.ttlibrary.entity;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: AddVoiceParm.java
 * Author: Victor
 * Date: 2019/5/9 16:16
 * Description:
 * -----------------------------------------------------------------
 */
public class AddVoiceParm extends BaseParm {
    public String userId;
    public String videoId;
    public String voiceUrl;
    public long voiceLength;//单位 秒
    public int videoType;//0视频的评论、 1主页家乡音
}
