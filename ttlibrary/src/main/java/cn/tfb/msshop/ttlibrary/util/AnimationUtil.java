package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import cn.tfb.msshop.ttlibrary.R;

public class AnimationUtil {

    /**
     * 底部显示动画
     */
    public static void showFABAnimation(Context context, final View view) {
        Animation animation = AnimationUtils.loadAnimation(context.getApplicationContext(), R.anim.anim_bottom_in);
        view.startAnimation(animation);
        view.setVisibility(View.VISIBLE);
    }

    /**
     * 底部隐藏动画
     */
    public static void hideFABAnimation(Context context, final View view) {
        Animation animation = AnimationUtils.loadAnimation(context.getApplicationContext(), R.anim.anim_bottom_out);
        view.startAnimation(animation);
        view.setVisibility(View.GONE);
    }
}
