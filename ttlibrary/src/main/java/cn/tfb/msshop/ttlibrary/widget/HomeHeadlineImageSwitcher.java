package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageSwitcher;
import android.widget.ImageView;
import android.widget.ViewFlipper;
import android.widget.ViewSwitcher;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Info;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HomeHeadlineImageSwitcher.java
 * Author: Victor
 * Date: 2019/11/14 18:01
 * Description:
 * -----------------------------------------------------------------
 */
public class HomeHeadlineImageSwitcher extends ViewFlipper {
    private String TAG = "HomeHeadlineImageSwitcher";
    private static final int CHANGE_IMAGE = 0x801;
    private int flipInterval = 1000;
    private Context mContext;
    private List<TTVideoInfo> datas = new ArrayList<>();
    private int position;
    private OnFlipListener mOnFlipListener;
    public HomeHeadlineImageSwitcher(Context context) {
        this(context,null);
    }

    public HomeHeadlineImageSwitcher(Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
        init();
    }

    private void init () {
//        setAutoStart(false);
//        setFlipInterval(flipInterval);
        setInAnimation(AnimationUtils.loadAnimation(mContext, R.anim.anim_home_headline_in));
        setOutAnimation(AnimationUtils.loadAnimation(mContext,R.anim.anim_home_headline_out));

        //加载默认图片
        RoundRectImageView defaultIv = new RoundRectImageView(mContext);

        defaultIv.setImageResource(R.mipmap.img_headline_bg);
        addView(defaultIv);

        ImageSwitcher is = new ImageSwitcher(mContext);

    }


    @Override
    public void showNext() {
        super.showNext();
        position++;
        if (position >= datas.size()) {
            position = 0;
        }
        if (mOnFlipListener != null) {
            mOnFlipListener.onShowNext(this,position);
        }
        Loger.e(TAG,"showNext-position = " + position);
    }


    public void setDatas(List<TTVideoInfo> datas) {
        if (datas == null) return;
        if (datas.size() == 0) return;

        this.datas.clear();
        this.datas.addAll(datas);

        removeAllViews();

        for (TTVideoInfo item: datas) {
            Loger.e(TAG,"setDatas-getVideoLogo() = " + item.getVideoLogo());
            RoundRectImageView mIvBanner = new RoundRectImageView(mContext);
            mIvBanner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(mContext).load(item.getVideoLogo()).placeholder(R.mipmap.img_headline_bg).into(mIvBanner);
            addView(mIvBanner);
        }
    }

    public List<TTVideoInfo> getDatas() {
        return datas;
    }

    public void  pausePlay () {
        stopFlipping();
    }

    public void resumePlay() {
        startFlipping();
    }

    public void destroy() {
        pausePlay();
    }

    public void setOnFlipListener (OnFlipListener listener) {
        mOnFlipListener = listener;
    }

    private TTVideoInfo getCellData() {
        if (datas != null && datas.size() > 0) {
            if (position < datas.size()) {
                return datas.get(position);
            }
        }
        return null;
    }

    public int getPosition() {
        return position;
    }

    public void onDestroy () {
        if (datas != null) {
            datas.clear();
            datas = null;
        }
    }

    public interface OnFlipListener{
        void onShowNext(ViewFlipper flipper,int position);
    }
}
