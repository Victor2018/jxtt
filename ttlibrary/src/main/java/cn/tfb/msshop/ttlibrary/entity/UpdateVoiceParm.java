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
public class UpdateVoiceParm extends BaseParm {
    public String userId;
    public String voiceUrl;
    public long voiceLength;//单位 秒
    public int isDel;//是否删除,0正常、1删除，可以为空
}
