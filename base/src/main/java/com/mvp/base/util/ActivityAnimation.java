package com.mvp.base.util;

import android.app.Activity;

import com.mvp.base.R;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 17:32
 * @package com.ccb.svca.base.util
 * @description This is activity animation util class.
 * @params
 */
public class ActivityAnimation {

    public static void PullRightPushLeft(Activity a) {
        a.overridePendingTransition(R.anim.pull_in_right, R.anim.push_out_left);
    }

    public static void PullLeftPushRight(Activity a) {
        a.overridePendingTransition(R.anim.pull_in_left, R.anim.push_out_right);
    }

    public static void FadeInFadeOut(Activity a){
        a.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
