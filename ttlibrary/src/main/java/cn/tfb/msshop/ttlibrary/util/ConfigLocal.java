package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ConfigLocal.java
 * Author: Victor
 * Date: 2019/5/9 11:40
 * Description:
 * -----------------------------------------------------------------
 */
public class ConfigLocal {
    /**
     * 初次注册引导
     */
    private static final String HOME_TONE_GUIDE = "HOME_TONE_GUIDE";
    private static final String AIRDROP_GIFT_GUIDE = "AIRDROP_GIFT_GUIDE";
    private static final String GIFT_GIVING_GUIDE = "GIFT_GIVING_GUIDE";
    private static final String GIFT_GIVING_SPEAK_GUIDE = "GIFT_GIVING_SPEAK_GUIDE";
    private static final String PERFECT_PERSONAL_INFO_GUIDE = "PERFECT_PERSONAL_INFO_GUIDE";
    private static final String SQUARE_MAP_GUIDE = "SQUARE_MAP_GUIDE";
    private static final String SQUARE_VOICE_SEARCH_GUIDE = "SQUARE_VOICE_SEARCH_GUIDE";
    private static final String SQUARE_WINNING_ANIM = "SQUARE_WINNING_ANIM";

    /**
     * 是否需要家乡音引导页
     * 针对用户
     *
     * @return
     */
    public static boolean needHomeToneGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,HOME_TONE_GUIDE + ":" + userId,true);
    }

    public static void updateHomeToneGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,HOME_TONE_GUIDE + ":" + userId, enable);
    }

    /**
     * 是否需要空投礼品引导
     * @param context
     * @param userId
     * @return
     */
    public static boolean needAirdropGiftGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,AIRDROP_GIFT_GUIDE + ":" + userId,true);
    }
    public static void updateAirdropGiftGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,AIRDROP_GIFT_GUIDE + ":" + userId, enable);
    }

    /**
     * 是否需要送礼引导
     * @param context
     * @param userId
     * @return
     */
    public static boolean needGiftGivingGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,GIFT_GIVING_GUIDE + ":" + userId,true);
    }
    public static void updateGiftGivingGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,GIFT_GIVING_GUIDE + ":" + userId, enable);
    }

    /**
     * 是否需要送礼说引导
     * @param context
     * @param userId
     * @return
     */
    public static boolean needGiftGivingSpeakGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,GIFT_GIVING_SPEAK_GUIDE + ":" + userId,true);
    }
    public static void updateGiftGivingSpeakGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,GIFT_GIVING_SPEAK_GUIDE + ":" + userId, enable);
    }

    /**
     * 是否显示完善个人信息引导
     * @param context
     * @param userId
     * @return
     */
    public static boolean needShowPerfectPersonalInfoGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,PERFECT_PERSONAL_INFO_GUIDE + ":" + userId,true);
    }

    public static void updatePerfectPersonalInfoGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,PERFECT_PERSONAL_INFO_GUIDE + ":" + userId, enable);
    }

    /**
     * 是否显示完善个人信息引导
     * @param context
     * @param userId
     * @return
     */
    public static boolean needShowSquareMapGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,SQUARE_MAP_GUIDE + ":" + userId,true);
    }

    public static void updateSquareMapGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,SQUARE_MAP_GUIDE + ":" + userId, enable);
    }
    /**
     * 是否显示语音搜索
     * @param context
     * @param userId
     * @return
     */
    public static boolean needShowSquareVoiceSearchGuide(Context context,String userId) {
        return SharePreferencesUtil.getBoolean(context,SQUARE_VOICE_SEARCH_GUIDE + ":" + userId,true);
    }

    public static void updateSquareVoiceSearchGuide(Context context,String userId, boolean enable) {
        SharePreferencesUtil.putBoolean(context,SQUARE_VOICE_SEARCH_GUIDE + ":" + userId, enable);
    }
}
