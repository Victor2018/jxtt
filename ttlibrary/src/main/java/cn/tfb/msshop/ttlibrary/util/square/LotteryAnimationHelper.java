package cn.tfb.msshop.ttlibrary.util.square;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mvp.base.util.DeviceUtil;
import com.opensource.svgaplayer.SVGACallback;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteFrameEntity;
import com.opensource.svgaplayer.utils.SVGARect;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.WinningInfo;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: LotteryAnimationHelper.java
 * Author: Victor
 * Date: 2019/10/29 9:28
 * Description: 广场开奖动画模块
 * -----------------------------------------------------------------
 */
public class LotteryAnimationHelper implements SVGAParser.ParseCompletion,
        LotteryAvatarGenerator.OnLotteryAvatarModifyListener,
        LotteryImageGenerator.OnLotteryImageModifyListener, SVGACallback {
    private String TAG = "LotteryAnimationHelper";
    private Context mContext;
    private int animRepeatCount = 1;
    private SVGAImageView mSVGAImageView;
    private SVGAVideoEntity mSVGAVideoEntity;
    private WinningInfo mWinningInfo;
    public LotteryAnimationHelper(Context context,SVGAImageView svgaImageView) {
        mContext = context;
        mSVGAImageView = svgaImageView;
        init();
    }

    private void init () {
        mSVGAImageView.setCallback(this);
    }

    private void parseAnimData () {
        Loger.e(TAG,"LotteryAnimationHelper-parseAnimData()......");
        SVGAParser svgaParser = new SVGAParser(mContext);
        svgaParser.parse("square_lottery.svga", this);
    }

    @Override
    public void onComplete(SVGAVideoEntity svgaVideoEntity) {
        Loger.e(TAG,"LotteryAnimationHelper-onComplete()......mWinningInfo = " + mWinningInfo);
        Loger.e(TAG,"LotteryAnimationHelper-onComplete()......svgaVideoEntity = " + svgaVideoEntity);
        Loger.e(TAG,"LotteryAnimationHelper-onComplete()......mContext = " + mContext);

        mSVGAVideoEntity = svgaVideoEntity;
        if (mWinningInfo == null) return;

        if (TextUtils.isEmpty(mWinningInfo.logo)) {
            Glide.with(mContext).load(R.mipmap.ic_avatar_place_holder)
                    .asBitmap().placeholder(R.mipmap.ic_avatar_place_holder)
                    .into(new LotteryAvatarGenerator(mContext,mSVGAImageView,this));
        } else {
            Glide.with(mContext).load(mWinningInfo.logo)
                    .asBitmap().placeholder(R.mipmap.ic_avatar_place_holder)
                    .into(new LotteryAvatarGenerator(mContext,mSVGAImageView,this));
        }

    }

    @Override
    public void onError() {
        Loger.e(TAG, "parse svga error");
    }

    @Override
    public void OnLotteryAvatarModify(SVGADynamicEntity entity) {
        Loger.e(TAG,"LotteryAnimationHelper-OnLotteryAvatarModify()......");
        if (mWinningInfo == null) return;

        if (!TextUtils.isEmpty(mWinningInfo.giftPicUrl)) {
            Glide.with(mContext).load(mWinningInfo.giftPicUrl)
                    .asBitmap().
                    into(new LotteryImageGenerator(mContext,mSVGAImageView,entity,this));
        } else {
            OnPrepareAnim(entity);
        }
    }

    @Override
    public void OnLotteryImageModify(SVGADynamicEntity entity) {
        Loger.e(TAG,"LotteryAnimationHelper-OnLotteryImageModify()......");
        OnPrepareAnim(entity);
    }

    /**
     * @param entity
     * 修改动画数据准备开始播放动画
     */
    private void OnPrepareAnim (SVGADynamicEntity entity) {
        Loger.e(TAG,"LotteryAnimationHelper-OnPrepareAnim()......");
        if (mSVGAVideoEntity == null) return;
        if (entity == null) return;

        Bitmap userNameBm = viewToBitmap(inflateViewUserNameByLayout());
        if (userNameBm != null) {
            if (userNameBm != null) {
                entity.setDynamicImage(userNameBm,"yhmcbg");
            }
        }
        Bitmap giftNameBm = viewToBitmap(inflateViewGiftNameByLayout());
        if (userNameBm != null) {
            if (giftNameBm != null) {
                entity.setDynamicImage(giftNameBm,"lbmcbg");
            }
        }
        mSVGAImageView.setLoops(animRepeatCount);
        mSVGAImageView.setVideoItem(mSVGAVideoEntity,entity);
        Bitmap oldAvatarBm = mSVGAVideoEntity.getImages$library_release().get("touxiang");
        Bitmap oldImageBm = mSVGAVideoEntity.getImages$library_release().get("shop-img");
        Bitmap oldUserNameBm = mSVGAVideoEntity.getImages$library_release().get("yhmcbg");
        Bitmap oldGiftNameBm = mSVGAVideoEntity.getImages$library_release().get("lbmcbg");
        List<SVGAVideoSpriteEntity> list = mSVGAVideoEntity.getSprites$library_release();
        for (SVGAVideoSpriteEntity it : list) {
            if (it.getImageKey().equals("touxiang")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldAvatarBm.getWidth(), oldAvatarBm.getHeight()));
                }
            }
            if (it.getImageKey().equals("shop-img")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldImageBm.getWidth(), oldImageBm.getHeight()));
                }
            }
           /* if (it.getImageKey().equals("yhmcbg")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldUserNameBm.getWidth(), oldUserNameBm.getHeight()));
                }
            }
            if (it.getImageKey().equals("lbmcbg")) {
                for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                    svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), oldGiftNameBm.getWidth(), oldGiftNameBm.getHeight()));
                }
            }*/
        }
        mSVGAImageView.startAnimation();
        Loger.e(TAG,"LotteryAnimationHelper-OnPrepareAnim()-start......");
    }

    @Override
    public void onFinished() {
    }

    @Override
    public void onPause() {

    }

    @Override
    public void onRepeat() {

    }

    @Override
    public void onStep(int i, double v) {

    }

    private View inflateViewUserNameByLayout() {
        View view = getViewByResource(R.layout.lottery_user_name_cell);
        TextView mTvUserName = view.findViewById(R.id.tv_user_name);
        if (mWinningInfo != null) {
            String name = mWinningInfo.name;
            if (!TextUtils.isEmpty(name)) {
                if (name.length() > 4) {
                    name = name.substring(0,4);
                }
            }
            mTvUserName.setText(String.format("“%s”",name));
        }
        return view;
    }
    private View inflateViewGiftNameByLayout() {
        View view = getViewByResource(R.layout.lottery_gift_name_cell);
        TextView mTvGiftName = view.findViewById(R.id.tv_gift_name);

        if (mWinningInfo != null) {
            if (!TextUtils.isEmpty(mWinningInfo.giftName)) {
                if (mWinningInfo.giftName.length() < 10) {
                    Bitmap bit = mSVGAVideoEntity.getImages$library_release().get("lbmcbg");
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) mTvGiftName.getLayoutParams();
                    params.width = bit == null ? 0 : bit.getWidth();
                    params.height = bit == null ? 0 : bit.getHeight();
                    mTvGiftName.setLayoutParams(params);
                }
            }
            mTvGiftName.setText(mWinningInfo.giftName);
        }
        return view;
    }

    private View getViewByResource (int layoutId) {
        return LayoutInflater.from(mContext).inflate(layoutId,null);
    }

    /**
     * 从view获取bitmap
     * @param view
     * @return
     */
    private Bitmap viewToBitmap(View view) {
        try {
            view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());

            Bitmap bitmap = Bitmap.createBitmap(view.getMeasuredWidth(), view.getMeasuredHeight(),
                    Bitmap.Config.ARGB_8888); //创建一个和View大小一样的Bitmap
            Canvas canvas = new Canvas(bitmap);  //使用上面的Bitmap创建canvas
            view.draw(canvas);  //把View画到Bitmap上
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public void start(WinningInfo winningInfo) {
        mWinningInfo = winningInfo;

        if (mWinningInfo == null) return;
        if (mContext == null) return;
        if (mSVGAImageView == null) return;
        parseAnimData();
    }

    public void pause () {
        if (mSVGAImageView == null) return;
        if (mSVGAImageView.isAnimating()) {
            mSVGAImageView.stopAnimation(true);
        }
    }

    public void onDestroy() {
        mSVGAImageView = null;
        mSVGAVideoEntity = null;
    }
}
