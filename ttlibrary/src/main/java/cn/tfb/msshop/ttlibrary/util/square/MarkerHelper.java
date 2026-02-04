package cn.tfb.msshop.ttlibrary.util.square;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.maps.AMap;
import com.amap.api.maps.AMapUtils;
import com.amap.api.maps.Projection;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.Polygon;
import com.amap.api.maps.model.PolygonOptions;
import com.amap.api.maps.model.VisibleRegion;
import com.bumptech.glide.Glide;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DensityUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MarkerHelper.java
 * Author: Victor
 * Date: 2019/8/7 10:08
 * Description:
 * -----------------------------------------------------------------
 */
public class MarkerHelper implements MainHandler.OnMainHandlerImpl {
    private String TAG = "MarkerHelper";
    private static final int ZOOM_INIT = 0x37; //初始化
    private static final int ZOOM_IN = 0x38; //放大
    private static final int ZOOM_OUT = 0x39; //缩小
    private static final int ZOOM_MOVE = 0x40; //移动地图
    public static final int ADD_MARKER = 0x41; //添加marker
    public static final int REMOVE_MARKER_NOT_VISIBLE = 0x42; //移除不在可视区域marker
    public static final int UPDATE_MINE_MARKER = 0x43; //刷新自己marker（包含不在可视区域marker）
    public static final int UPDATE_INVITE_RABBIT_MARKER = 0x44; //刷新邀请兔子marker
    public static final int REMOVE_USER_MARKER = 0x45; //移除marker
    public static final int REMOVE_SHOP_MARKER = 0x46; //移除店铺marker
    private float level = 0f; //地图的当前的缩放级别

    private Handler mMapHandler;
    private HandlerThread mMapHandlerThread;

    private MarkerHandleUtil mMarkerHandleUtil;

    public MarkerHelper (Context context, AMap amap) {
        mMarkerHandleUtil = new MarkerHandleUtil(context,amap);
        MainHandler.get().register(this);
        startHandleMapTask ();
    }

    private void startHandleMapTask (){
        mMapHandlerThread = new HandlerThread("HandleMapTask");
        mMapHandlerThread.start();
        mMapHandler = new Handler(mMapHandlerThread.getLooper()){
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case ADD_MARKER:
                        HashMap<Integer,Object> deviceReportMap = (HashMap<Integer, Object>) msg.obj;
                        List<Cluster> clusterList = (List<Cluster>) deviceReportMap.get(ADD_MARKER);
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.initClusterData(clusterList);
                        }
//                        sendMsg(ZOOM_INIT,null);
                        break;
                    case ZOOM_IN:
                        if (mMarkerHandleUtil != null) {
                            sendMsg(ZOOM_IN, mMarkerHandleUtil.getZoomInData());
                        }
                        break;
                    case ZOOM_OUT:
                        if (mMarkerHandleUtil != null) {
                            sendMsg(ZOOM_OUT, mMarkerHandleUtil.getZoomOutData());
                        }
                        break;
                    case REMOVE_MARKER_NOT_VISIBLE:
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.removeNotInScreenMarker();
                        }
                        break;
                    case UPDATE_MINE_MARKER:
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.ME);
                            mMarkerHandleUtil.addMeMarker();
                        }
                        break;
                    case UPDATE_INVITE_RABBIT_MARKER:
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.INVITE_RABBIT);
                            mMarkerHandleUtil.addInviteRabbitMarker();
                        }
                        break;
                    case REMOVE_USER_MARKER:
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.USER);
                        }
                        break;
                    case REMOVE_SHOP_MARKER:
                        if (mMarkerHandleUtil != null) {
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.SHOP);
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.SHOP_NEW);
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.DISTRIBUTION_POINT);
                            mMarkerHandleUtil.removeMarkerByType(Constant.MarkerType.MINE_DISTRIBUTION_POINT);
                        }
                        break;
                }
            }
        };
    }

    public void sendRequestWithParms (int action,Object requestData) {
        HashMap<Integer, Object> requestMap = new HashMap<>();
        requestMap.put(action, requestData);
        Message msg = mMapHandler.obtainMessage(action,requestMap);
        mMapHandler.sendMessage(msg);
    }

    public void sendRequestWithParmsDelayed (int action,Object requestData) {
        HashMap<Integer, Object> requestMap = new HashMap<>();
        requestMap.put(action, requestData);
        Message msg = mMapHandler.obtainMessage(action,requestMap);
        mMapHandler.sendMessageDelayed(msg,1000);
    }

    public void sendRequest (int msg) {
        mMapHandler.sendEmptyMessage(msg);
    }
    public void sendRequestDelayed (int msg,long delayMillis) {
        mMapHandler.sendEmptyMessageDelayed(msg,delayMillis);
    }

    private void sendMsg(int what, MsgResult msgResult) {
        Message message = MainHandler.get().obtainMessage(what,
                msgResult);
        message.sendToTarget();
    }


    /**
     * OnCameraChangeListener 的onCameraChangeFinish里面进行调用
     * 放大缩小完成后对聚合点进行重新计算
     *
     * @param cameraPosition
     */
    public void onCameraChangeFinish(CameraPosition cameraPosition) {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.onCameraChangeFinish(cameraPosition,level);
        }
        float levelTemp = cameraPosition.zoom;
        if (levelTemp != level) {
            int zoomType = level > levelTemp ? ZOOM_OUT : ZOOM_IN;

            mMapHandler.removeMessages(zoomType);
            mMapHandler.sendEmptyMessage(zoomType);

            level = levelTemp;
        } else {
            mMapHandler.removeMessages(ZOOM_MOVE);
            mMapHandler.sendEmptyMessage(ZOOM_MOVE);
        }

    }

    @Override
    public void handleMainMessage(Message message) {
        final MsgResult msgResult = (MsgResult) message.obj;
        switch (message.what) {
            case ZOOM_INIT: //init初始化
                Loger.e(TAG,"handleMainMessage()......ZOOM_INIT");
                mMarkerHandleUtil.addCluster();
                break;
            case ZOOM_OUT: //缩小
                Loger.e(TAG,"handleMainMessage()......ZOOM_OUT");
               mMarkerHandleUtil.zoomOut(msgResult);
                break;
            case ZOOM_IN: //放大
                Loger.e(TAG,"handleMainMessage()......ZOOM_IN");
                mMapHandler.removeMessages(REMOVE_MARKER_NOT_VISIBLE);
                mMapHandler.sendEmptyMessage(REMOVE_MARKER_NOT_VISIBLE);
                mMarkerHandleUtil.zoomIn(msgResult);
                break;
            case ZOOM_MOVE: //移动地图
                Loger.e(TAG,"handleMainMessage()......ZOOM_MOVE");
                mMapHandler.removeMessages(REMOVE_MARKER_NOT_VISIBLE);
                mMapHandler.sendEmptyMessage(REMOVE_MARKER_NOT_VISIBLE);
                break;
        }
    }

    //移除地图上除自己外的所有Maker
    public void clearMarker() {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.clearMarker();
            mMarkerHandleUtil.addMeMarker();
        }
    }

    public int getShowClusterCount () {
        return mMarkerHandleUtil != null ? mMarkerHandleUtil.getShowClusterCount() : 0;
    }

    public int getMarkerCount (boolean isGift) {
        return mMarkerHandleUtil != null ? mMarkerHandleUtil.getMarkerCount(Constant.MarkerType.GIFT) : 0;
    }
    public int getUserMarkerCount () {
        return mMarkerHandleUtil != null ? mMarkerHandleUtil.getMarkerCount(Constant.MarkerType.USER) : 0;
    }
    public int getGiftMarkerCount () {
        return mMarkerHandleUtil != null ? mMarkerHandleUtil.getMarkerCount(Constant.MarkerType.GIFT) : 0;
    }

    public void addMeMarker () {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.addMeMarker();
        }
    }

    /**
     * 设置最大用户marker数量
     * @param maxUserMarkerCount
     */
    public void setMaxUserMarkerCount (int maxUserMarkerCount) {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.setMaxUserMarkerCount(maxUserMarkerCount);
        }
    }

    /**
     * 设置最大礼包makrer数量
     * @param maxGiftMarkerCount
     */
    public void setMaxGiftMarkerCount (int maxGiftMarkerCount) {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.setMaxGiftMarkerCount(maxGiftMarkerCount);
        }
    }

    /**
     * 设置最大兔子marker数量
     * @param maxRabbitMarkerCount
     */
    public void setMaxRabbitMarkerCount (int maxRabbitMarkerCount) {
        Loger.e(TAG,"setMaxRabbitMarkerCount()......maxRabbitMarkerCount = " + maxRabbitMarkerCount);
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.setMaxRabbitMarkerCount(maxRabbitMarkerCount);
        }
    }

    public void setLessPersonCount (int lessPersonCount) {
        Loger.e(TAG,"setLessPersonCount()......lessPersonCount = " + lessPersonCount);
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.setLessPersonCount(lessPersonCount);
        }
    }

    public void stopRabbitAnim () {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.stopRabbitAnim();
        }
    }

    public void refreshMarkerIcon (Marker marker) {
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.refreshMarkerIcon(marker);
        }
    }

    public void onDestroy () {
        MainHandler.get().unregister(this);
        if (mMapHandlerThread != null) {
            mMapHandlerThread.quit();
            mMapHandlerThread = null;
        }
        if (mMarkerHandleUtil != null) {
            mMarkerHandleUtil.onDestroy();
        }
    }

}
