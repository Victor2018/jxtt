package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.text.TextUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import cn.tfb.msshop.ttlibrary.TTConfig;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: AMapStyleHelper.java
 * Author: Victor
 * Date: 2019/6/17 11:23
 * Description: 自定义地图模块
 * -----------------------------------------------------------------
 */
public class AMapStyleHelper {

    private String TAG = "AMapStyleHelper";
    private Context mContext;
    private Handler mSocketHandler;
    private HandlerThread mSocketHandlerThread;
    private OnSaveStyleDataListener mOnSaveStyleDataListener;

    public interface OnSaveStyleDataListener {
        void OnSaveStyleData ();
    }

    public AMapStyleHelper(Context context,OnSaveStyleDataListener listener) {
        mContext = context;
        mOnSaveStyleDataListener = listener;
        startRequestTask ();
    }

    private void startRequestTask (){
        mSocketHandlerThread = new HandlerThread("amapStyleTask");
        mSocketHandlerThread.start();
        mSocketHandler = new Handler(mSocketHandlerThread.getLooper()){
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case Constant.Action.SAVE_STYLE_DATA_REQUEST:
                        getPathByAssets(mContext,"style.data");
                        getPathByAssets(mContext,"style_extra.data");
                        if (mOnSaveStyleDataListener != null) {
                            mOnSaveStyleDataListener.OnSaveStyleData();
                        }
                        break;
                }
            }
        };
    }

    public void sendRequestWithParms (int action,Object requestData) {
        HashMap<Integer, Object> requestMap = new HashMap<>();
        requestMap.put(action, requestData);
        Message msg = mSocketHandler.obtainMessage(action,requestMap);
        mSocketHandler.sendMessage(msg);
    }

    public void sendRequest (int msg) {
        mSocketHandler.sendEmptyMessage(msg);
    }

    public void onDestroy (){
        if (mSocketHandlerThread != null) {
            mSocketHandlerThread.quit();
            mSocketHandlerThread = null;
        }
    }


    //放置Android工程下的assets文件夹，在assets文件夹里面创建了一个style_map子文件夹。将里面的文件写到sd卡中。
    private String getPathByAssets (Context context,String fileName) {
        String path = null;
        try {
            if (context == null) return path;
            // 先获取系统默认的文档存放根目录
            File parent_path = Environment.getExternalStorageDirectory();
            File dir = new File(parent_path.getAbsoluteFile(), "custom_config");
            if(!dir.exists()){
                dir.mkdirs();
            }
            File file = new File(dir.getAbsoluteFile(), fileName);
            if (file.exists()){
                String fileMd5 = SharePreferencesUtil.getString(context,Constant.SP_MAP_STYLE_FILE_MD5_KEY+fileName,"");
                if (TextUtils.isEmpty(fileMd5)) {
                    fileMd5 = FileUtils.getAsstesFileMD5(TTConfig.getApplication(), "style_map/" + fileName);
                    SharePreferencesUtil.putString(context,Constant.SP_MAP_STYLE_FILE_MD5_KEY+fileName,fileMd5);
                }
                String sdFileMd5 = FileUtils.getFileMD5(file);
                if (fileMd5.equals(sdFileMd5)) {
                    return file.getPath();
                }
            }
            //读取数据文件
            InputStream open = context.getResources().getAssets().open("style_map/" + fileName);

            file.createNewFile();
            path = file.getAbsolutePath();
            FileOutputStream fos = new FileOutputStream(file);
            int len;
            byte[] buf = new byte[1024];
            while((len=open.read(buf))!=-1){
                fos.write(buf,0,len);
            }
            fos.flush();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return path;
    }
}
