package com.mvp.base.util;

import android.app.Activity;
import android.content.Intent;


/**
 * Msg: Activity跳转帮助类 1、提供Activity跳转的方法；2、可通过配置，改变默认动画
 * Update:  2015/9/8
 * Version: 1.0
 * Created by hxm on 2015/9/8 11:47.
 */
public class ActivityUtil {

    /**
     * 正常启动Activity
     *
     * @param activity 上下文
     * @param clazz    待启动activity
     */
    public static void startActivity(Activity activity, Class<? extends Activity> clazz) {
        activity.startActivity(new Intent(activity, clazz));
    }

    /**
     * 正常启动Activity
     *
     * @param activity 上下文
     * @param i        intent
     */
    public static void startActivity(Activity activity, Intent i) {
        activity.startActivity(i);
    }

    /**
     * 正常启动Activity
     *
     * @param activity 上下文
     * @param i        intent
     * @param result   回调结果标识
     */
    public static void startActivity(Activity activity, Intent i, int result) {
        activity.startActivityForResult(i, result);
    }

    /**
     * 使用动画结束Activity
     *
     * @param activity 上下文
     */
    public static void stopActivity(Activity activity) {
        activity.finish();
        ActivityAnimation.PullLeftPushRight(activity);
    }

    /**
     * 使用默认动画启动Activity
     *
     * @param activity 上下文
     * @param clazz    待启动activity
     */
    public static void startActivityByAnim(Activity activity, Class<? extends Activity> clazz) {
        startActivity(activity, clazz);
        ActivityAnimation.PullRightPushLeft(activity);
    }

    /**
     * 使用默认动画启动Activity
     *
     * @param activity 上下文
     * @param clazz    待启动activity
     */
    public static void startActivityByFadeAnim(Activity activity, Class<? extends Activity> clazz) {
        startActivity(activity, clazz);
        ActivityAnimation.FadeInFadeOut(activity);
    }

    /**
     * 使用默认动画启动Activity
     *
     * @param activity 上下文
     * @param i        intent
     */
    public static void startActivityByAnim(Activity activity, Intent i) {
        startActivity(activity, i);
        ActivityAnimation.PullRightPushLeft(activity);
    }

    /**
     * 使用默认动画启动Activity
     *
     * @param activity 上下文
     * @param i        itent
     * @param result   回调结果标识
     */
    public static void startActivityByAnim(Activity activity, Intent i, int result) {
        startActivity(activity, i, result);
        ActivityAnimation.PullRightPushLeft(activity);
    }
}
