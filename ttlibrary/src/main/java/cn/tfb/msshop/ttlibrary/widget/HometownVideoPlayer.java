package cn.tfb.msshop.ttlibrary.widget;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;
import com.danikula.videocache.HttpProxyCacheServer;
//import com.bumptech.glide.load.resource.bitmap.VideoDecoder;
//import com.bumptech.glide.request.RequestOptions;

import java.security.MessageDigest;
import java.util.HashMap;
import java.util.LinkedHashMap;

import cn.jzvd.JZUserActionStd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.AESCryptUtil;
import io.reactivex.annotations.NonNull;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HometownVideoPlayer.java
 * Author: Victor
 * Date: 2019/3/12 16:02
 * Description:
 * -----------------------------------------------------------------
 */
public class HometownVideoPlayer extends JzvdStd {
    public HometownVideoPlayer(Context context) {
        super(context);
    }

    public HometownVideoPlayer(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public int getLayoutId() {
        return R.layout.hometown_video_player;
    }

    @Override
    public void setAllControlsVisiblity(int topCon, int bottomCon, int startBtn, int loadingPro, int thumbImg, int bottomPro, int retryLayout) {
        topContainer.setVisibility(View.GONE);
        bottomContainer.setVisibility(View.GONE);
        startButton.setVisibility(startBtn);
        loadingProgressBar.setVisibility(loadingPro);
        thumbImageView.setVisibility(thumbImg);
        bottomProgressBar.setVisibility(bottomPro);
        mRetryLayout.setVisibility(retryLayout);
    }

    @Override
    public void setUp(String url, String title, int screen) {
        if (TextUtils.isEmpty(url)){
//            PromptHelper.showToast(getContext(),"视频地址异常");
            super.setUp(url,title,screen);
            return;
        }

        String desUrl = url;
        if (!url.startsWith("http")){
            desUrl = AESCryptUtil.aesDecryptByBytes(url);
        }
        HttpProxyCacheServer proxy = TTConfig.getProxy();
        String proxyUrl = proxy.getProxyUrl(desUrl);
        super.setUp(proxyUrl, title, screen);
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (v.getId() == R.id.surface_container) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    break;
                case MotionEvent.ACTION_MOVE:
                    break;
                case MotionEvent.ACTION_UP:
                    break;
            }
        }
        return true;
    }

    @Override
    public void onAutoCompletion() {
        super.onAutoCompletion();
        startVideo();
    }

    @Override
    public void showWifiDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage("当前为非wifi环境，是否使用流量观看视频");
        builder.setPositiveButton("播放", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                onEvent(JZUserActionStd.ON_CLICK_START_WIFIDIALOG);
                WIFI_TIP_DIALOG_SHOWED = true;
                startVideo();
            }
        });
        builder.setNegativeButton("暂停播放", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                clearFloatScreen();
            }
        });
        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                dialog.dismiss();
            }
        });
        builder.create().show();
    }

    /**
     *
     有个0- 到1秒的延迟
     * @param context 上下文
     * @param uri 视频地址
     * @param imageView 设置image
     * @param frameTimeMicros 获取某一时间帧
     */

    public void loadVideoScreenshot(final Context context, String uri, ImageView imageView, long frameTimeMicros) {
       /* RequestOptions requestOptions = RequestOptions.frameOf(frameTimeMicros);
        requestOptions.set(FRAME_OPTION, MediaMetadataRetriever.OPTION_CLOSEST);
        requestOptions.transform(new BitmapTransformation() {
            @Override
            protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap toTransform, int outWidth, int outHeight) {
                return toTransform;
            }
            @Override
            public void updateDiskCacheKey(MessageDigest messageDigest) {
                try {
                    messageDigest.update((context.getPackageName() + "RotateTransform").getBytes("utf-8"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        Glide.with(context).load(uri).apply(requestOptions).into(imageView);*/
    }


}
