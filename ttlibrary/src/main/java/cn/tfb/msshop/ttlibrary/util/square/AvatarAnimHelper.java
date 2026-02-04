package cn.tfb.msshop.ttlibrary.util.square;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Message;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvInfo;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.widget.AvatarBezierView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: AvatarAnimHelper.java
 * Author: Victor
 * Date: 2019/11/14 16:16
 * Description:
 * -----------------------------------------------------------------
 */
public class AvatarAnimHelper implements MainHandler.OnMainHandlerImpl, Animation.AnimationListener {
    private String TAG = "AvatarAnimHelper";
    public static final int SHOW_GIFT_RECEIVE_ANIM = 0x666;//播放礼包领取记录动画
    private Activity mActivity;
    private List<GiftRecvInfo> datas = new ArrayList<>();
    private View mMainContent;
    private CircleBorderImageView mStartBezierView;
    private View mEndBezierView;
    private OnAvatarChangeListener mOnAvatarChangeListener;
    private Bitmap currentAnimBitmap;

    public AvatarAnimHelper (Activity activity, CircleBorderImageView startBezierView, View endBezierView,View mainContent) {
        MainHandler.get().register(this);
        mActivity = activity;
        mStartBezierView = startBezierView;
        mEndBezierView = endBezierView;
        mMainContent = mainContent;
    }

    public void startAnim(List<GiftRecvInfo> datas) {
        this.datas.addAll(datas);
        Loger.e(TAG,"startAnim-datas.size() = " + datas.size());
        MainHandler.get().removeMessages(SHOW_GIFT_RECEIVE_ANIM);
        MainHandler.get().sendEmptyMessageDelayed(SHOW_GIFT_RECEIVE_ANIM,1000);
    }

    @Override
    public void handleMainMessage(Message message) {
        switch (message.what) {
            case SHOW_GIFT_RECEIVE_ANIM:
                drawAvatar();
                break;
        }
    }

    public void onDestory () {
        if (datas != null) {
            datas.clear();
            datas = null;
        }
    }

    @Override
    public void onAnimationStart(Animation animation) {

    }

    @Override
    public void onAnimationEnd(Animation animation) {
        if (mActivity == null) return;
        if (mStartBezierView == null) return;
        if (mEndBezierView == null) return;

        if (datas != null && datas.size() > 0) {
            if (mOnAvatarChangeListener != null) {
                mOnAvatarChangeListener.OnAvatarChange(datas.get(0));
                MainHandler.get().removeMessages(SHOW_GIFT_RECEIVE_ANIM);
                MainHandler.get().sendEmptyMessageDelayed(SHOW_GIFT_RECEIVE_ANIM,1000);
            }
            startBezierAnim(currentAnimBitmap);
        }

    }

    @Override
    public void onAnimationRepeat(Animation animation) {

    }

    private void drawAvatar () {
        Loger.e(TAG,"drawAvatar()......");

        if (mActivity == null) return;
        if (mStartBezierView == null) return;
        if (mEndBezierView == null) return;
        if (datas == null) return;
        if (datas.size() == 0) return;

        final Animation anim = AnimationUtils.loadAnimation(mActivity, R.anim.anim_receive_gift_avatar);

        GiftRecvInfo data = getAvatarData();

        if (data != null) {
            Glide.with(mActivity).load(data.logo).asBitmap().override(400,400).centerCrop().into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, GlideAnimation<? super Bitmap> glideAnimation) {

                    currentAnimBitmap = resource;
                    mStartBezierView.setImageBitmap(resource);

                    anim.setFillAfter(true);
                    anim.setRepeatCount(1);
                    anim.setAnimationListener(AvatarAnimHelper.this);
                    mStartBezierView.startAnimation(anim);
                }

                @Override
                public void onLoadFailed(Exception e, Drawable errorDrawable) {
                    super.onLoadFailed(e, errorDrawable);
                    mStartBezierView.setImageResource(R.mipmap.ic_avatar_place_holder);
                    mStartBezierView.startAnimation(anim);
                }
            });
        }
    }

    private GiftRecvInfo getAvatarData () {
        GiftRecvInfo data = null;
        if (datas != null && datas.size() > 0) {
            data = datas.get(0);
            datas.remove(0);
        }
        return data;
    }

    private void startBezierAnim (Bitmap bitmap) {
        if (mActivity == null) return;
        if (bitmap == null) {
            bitmap = BitmapFactory.decodeResource(mActivity.getResources(),R.mipmap.ic_avatar_place_holder);
        }
        AvatarBezierView avatarBezierView = new AvatarBezierView(mActivity);
        avatarBezierView.setBitmap(bitmap);

        int position[] = new int[2];
        mStartBezierView.getLocationInWindow(position);
        avatarBezierView.setStartPosition(new Point(position[0], position[1]));

        int endPosition[] = new int[2];
        mEndBezierView.getLocationInWindow(endPosition);
        avatarBezierView.setEndPosition(new Point(endPosition[0], endPosition[1]));// y 为0 到顶部，x为随机生成

//        ViewGroup rootView = (ViewGroup) mActivity.getWindow().getDecorView();
        ViewGroup rootView = (ViewGroup) mMainContent;
        rootView.addView(avatarBezierView);

        avatarBezierView.startBeizerAnimation();
    }

    public void setOnAvatarChangeListener(OnAvatarChangeListener listener) {
        mOnAvatarChangeListener = listener;
    }

    public interface OnAvatarChangeListener {
        void OnAvatarChange(GiftRecvInfo data);
    }

    public List<GiftRecvInfo> getDatas() {
        return datas;
    }

    public void pauseAnim () {
        MainHandler.get().removeMessages(SHOW_GIFT_RECEIVE_ANIM);
    }
}
