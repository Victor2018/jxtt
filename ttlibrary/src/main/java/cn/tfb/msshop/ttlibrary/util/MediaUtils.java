package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.support.v4.content.FileProvider;
import android.text.TextUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MediaUtils.java
 * Author: Victor
 * Date: 2019/3/13 13:35
 * Description: 获取视频第一帧图片工具类
 * -----------------------------------------------------------------
 */
public class MediaUtils {

    private static OnVideoImageListener mOnVideoImageListener;

    /**
     * 获取视频的第一帧图片
     */
    public static void getImageForVideo(String videoPath, OnVideoImageListener listener) {
        mOnVideoImageListener = listener;
        VideoImageTask task = new VideoImageTask();
        task.execute(videoPath);
    }

    public static class VideoImageTask extends AsyncTask<String, Integer, Bitmap> {

        @Override
        protected Bitmap doInBackground(String... params) {
            return getVideoBitmap(params[0]);
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            super.onPostExecute(bitmap);
            if (mOnVideoImageListener != null) {
                mOnVideoImageListener.OnVideoImage(bitmap);
            }
        }
    }

    /**
     *  服务器返回url，通过url去获取视频的第一帧
     *  Android 原生给我们提供了一个MediaMetadataRetriever类
     *  提供了获取url视频第一帧的方法,返回Bitmap对象
     *
     *  @param path
     *  @return
     */
    public static Bitmap getVideoBitmap(String path) {
        Bitmap bitmap = null;

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            if (TextUtils.isEmpty(path)) return null;
            if (path.startsWith("http")) {
                //根据url获取缩略图
                retriever.setDataSource(path, new HashMap<String, String>());
            } else {
                //根据文件路径获取缩略图
                retriever.setDataSource(path);
            }
            //获得第一帧图片
            bitmap = retriever.getFrameAtTime();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } finally {
            retriever.release();
        }
        return bitmap;
    }

    public interface OnVideoImageListener {
        void OnVideoImage(Bitmap bitmap);
    }
}
