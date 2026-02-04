package cn.tfb.msshop.ttlibrary.util.square;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TypeEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Point;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;

import com.amap.api.location.AMapLocation;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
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
import com.amap.api.maps.model.animation.Animation;
import com.amap.api.maps.model.animation.TranslateAnimation;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareInfo;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareMoreDialog;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DensityUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MarkerHandleUtil.java
 * Author: Victor
 * Date: 2019/8/28 11:15
 * Description:
 * -----------------------------------------------------------------
 */
public class MarkerHandleUtil {
    private String TAG = "MarkerHandleUtil";
    private final static int DEFAULT_MAX_USER_MARKER_COUNT = 20;//默认用户marker数量
    private final static int DEFAULT_MAX_GIFT_MARKER_COUNT = 10;//默认礼包marker数量
    private final static int DEFAULT_MAX_TOWN_MARKER_COUNT = 20;//默认镇marker数量
    private final static int DEFAULT_MAX_SHOP_MARKER_COUNT = 20;//默认门店marker数量
    private final static int DEFAULT_MAX_SHOP_NEW_MARKER_COUNT = 20;//新开门店marker数量
    private final static int DEFAULT_MAX_DISTRIBUTION_POINT_MARKER_COUNT = 50;//默认分销网点marker数量
    private final static int DEFAULT_MAX_RABBIT_MARKER_COUNT = 10;//默认兔子marker数量
    private final static int DEFAULT_MAX_COUNTY_MARKER_COUNT = 20;//默认县marker数量
    private final static int DEFAULT_MAX_VILLAGE_MARKER_COUNT = 20;//默认村marker数量

    private float shopLevel_50M = 17f;//地图比例尺50米
    private float shopLevel_500M = 14.6f;//地图比例尺500米
    private float shopLevel_5KM = 11.7f;//地图比例尺5公里
    private float shopLevel_2KM = 12.8f;//地图比例尺2公里

    private final static String INVITE_RABBIT_ID = "INVITE_RABBIT_ID";//默认邀请兔子唯一key

    public Context mContext;
    private AMap mAMap;
    private Projection mProjection;
    private int mClusterRadius;//聚合点半径,单位 dp

    private List<Cluster> mAllClusters = new ArrayList<>(); //所有的聚合点
    private List<Cluster> mShowClusters = new ArrayList<>(); //显示聚合点

    private HashMap<Marker, MarkIconGenerator> iconGeneratorMap = new HashMap<>();
    private HashMap<String,Cluster> clusterHashMap = new HashMap<>();

    private int maxUserMarkerCount = DEFAULT_MAX_USER_MARKER_COUNT;//用户marker数量
    private int maxGiftMarkerCount = DEFAULT_MAX_GIFT_MARKER_COUNT;//礼包marker数量
    private int maxTownMarkerCount = DEFAULT_MAX_TOWN_MARKER_COUNT;//镇marker数量
    private int maxShopMarkerCount = DEFAULT_MAX_SHOP_MARKER_COUNT;//门店marker数量
    private int maxShopNewMarkerCount = DEFAULT_MAX_SHOP_NEW_MARKER_COUNT;//新开门店marker数量
    private int maxDistributionPointMarkerCount = DEFAULT_MAX_DISTRIBUTION_POINT_MARKER_COUNT;//分销网点marker数量
    private int maxRabbitMarkerCount = DEFAULT_MAX_RABBIT_MARKER_COUNT;//兔子marker数量
    private int maxCountyMarkerCount = DEFAULT_MAX_COUNTY_MARKER_COUNT;//县marker数量
    private int maxVillageMarkerCount = DEFAULT_MAX_VILLAGE_MARKER_COUNT;//村marker数量

    private int lessPersonCount;
    private LatLng rabbitLatLng;//当前邀请兔子marker位置

    //门店标识
    private String SHOP_KEY = "SHOP_KEY";
    private String SHOP_NEW_KEY = "SHOP_NEW_KEY";
    private String DISTRIBUTION_POINT_KEY = "DISTRIBUTION_POINT_KEY";
    private String MINE_DISTRIBUTION_POINT_KEY = "MINE_DISTRIBUTION_POINT_KEY";

    private MarkIconGenerator lastMarkIconGenerator;

    public MarkerHandleUtil (Context context, AMap amap) {
        mContext = context;
        mAMap = amap;
        mProjection = mAMap.getProjection();
        mClusterRadius = DensityUtil.dip2px(mContext,200);
    }

    public void zoomIn (final MsgResult msgResult) {
        if (msgResult != null) {
            if (msgResult.redrawClusters != null) {
                //移出
                MainHandler.get().post(new Runnable() {
                    @Override
                    public void run() {
                        Iterator<Cluster> redrawIterator = msgResult.redrawClusters.iterator();
                        while (redrawIterator.hasNext()) {
                            Cluster cluster = redrawIterator.next();
                            addCluster(cluster);
                        }
                        for (Map.Entry<Cluster, LatLng> kv : msgResult.moveClusters.entrySet()) {
                            Cluster cluster = kv.getKey();
                            addCluster(cluster);
//                            moveMarkerAnim(cluster.getMarker(),kv.getValue(), cluster.getPosition(), true);
                        }
                    }
                });
            }
        }
    }

    public void zoomOut (final MsgResult msgResult) {
        clearMarker();
        addMeMarker();
        if (msgResult != null) {
            if (msgResult.redrawClusters != null) {
                MainHandler.get().post(new Runnable() {
                    @Override
                    public void run() {

                        Iterator<Cluster> redrawIterator = msgResult.redrawClusters.iterator();
                        while (redrawIterator.hasNext()) {
                            Cluster cluster = redrawIterator.next();
                            addCluster(cluster);
                        }
                        /*for (Map.Entry<Cluster, LatLng> kv : msgResult.moveClusters.entrySet()) {
                            Cluster cluster = kv.getKey();
                            moveMarkerAnim(cluster.getMarker(), cluster.getPosition(), kv.getValue(), false);
                        }*/
                    }
                });
            }
        }
    }

    public void moveMarkerAnim(final Marker marker, final LatLng start, final LatLng end, final boolean isVisible) {
        ValueAnimator animator = new ValueAnimator();
        animator.setDuration(300);
        animator.setObjectValues(start, end);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.setEvaluator(new TypeEvaluator<LatLng>() {
            @Override
            public LatLng evaluate(float fraction, LatLng startValue, LatLng endValue) {
                double longitude = startValue.longitude + (fraction * (endValue.longitude - startValue.longitude));
                double latitude = startValue.latitude + (fraction * (endValue.latitude - startValue.latitude));
                return new LatLng(latitude, longitude);
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (marker != null) {
                    marker.setVisible(isVisible);
                }
                animation.removeListener(this);
            }
        });
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                LatLng latLng = (LatLng) animation.getAnimatedValue();
                if (marker != null) {
                    marker.setPosition(latLng);
                }
            }
        });
        animator.start();

    }

    /**
     * 添加me marker
     */
    public void addMeMarker () {
        Loger.e(TAG,"addMeMarker()......TTConfig.userAccount = " + TTConfig.userAccount);
        int mapMode = SharePreferencesUtil.getInt(mContext, Constant.SQUARE_MAP_MODE_KEY, SquareMoreDialog.MAP_ALL_MODE);
        if (mapMode == SquareMoreDialog.MAP_SHOP_MODE) {
            return;
        }

        final List<Cluster> clusterItems = new ArrayList<>();
        final MarkerInfo info = new MarkerInfo();

        VideoSquareInfo videoSquareInfo = new VideoSquareInfo();

        if (TTConfig.userAccount != null) {
            videoSquareInfo.userId = TTConfig.getUserIdInt();
            videoSquareInfo.userPic = TTConfig.userAccount.getUserLog();
            Loger.e(TAG,"addMeMarker()......TTConfig.userAccount.getUserLog() = " + TTConfig.userAccount.getUserLog());
        }else {
            videoSquareInfo.userId = 0;
            videoSquareInfo.userPic = "";
        }


        info.videoSquareInfo = videoSquareInfo;
        info.markerType = Constant.MarkerType.ME;

        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();

        if (aMapLocation != null) {
            if (aMapLocation.getLatitude() != 0.0 && aMapLocation.getLongitude() != 0.0) {
                clusterItems.add(new Cluster(new LatLng(aMapLocation.getLatitude(),aMapLocation.getLongitude()), MarkerViewUtil.getIconRes(info), info));
                initClusterData(clusterItems);
                MainHandler.get().post(new Runnable() {
                    @Override
                    public void run() {
                        addCluster();
                    }
                });
            }
        } else {
            LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                @Override
                public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                    if (aMapLocation != null) {
                        if (aMapLocation.getLatitude() != 0.0 && aMapLocation.getLongitude() != 0.0) {
                            clusterItems.add(new Cluster(new LatLng(aMapLocation.getLatitude(),aMapLocation.getLongitude()), MarkerViewUtil.getIconRes(info), info));
                            initClusterData(clusterItems);
                            MainHandler.get().post(new Runnable() {
                                @Override
                                public void run() {
                                    addCluster();
                                }
                            });
                        }
                    }
                }

                @Override
                public void onLocationDisable(boolean hasHistory) {

                }
            });
        }
    }
    /**
     * 添加邀请兔子marker
     */
    public void addInviteRabbitMarker () {
        Loger.e(TAG,"addInviteRabbitMarker()......");

        List<Cluster> clusterItems = new ArrayList<>();
        MarkerInfo info = new MarkerInfo();

        info.markerType = Constant.MarkerType.INVITE_RABBIT;

        LatLng rabbitLatLng = getRabbitLatLng();
        clusterItems.add(new Cluster(rabbitLatLng, MarkerViewUtil.getIconRes(info), info));
        initClusterData(clusterItems);
        MainHandler.get().post(new Runnable() {
            @Override
            public void run() {
                addCluster();
            }
        });
    }


    /**in
     * 添加marker
     */
    public synchronized void addCluster () {
        Loger.e(TAG,"addCluster()......");
        if (mShowClusters != null && mShowClusters.size() > 0) {
            try {
                for (int i=0;i<mShowClusters.size();i++) {
                    if (mShowClusters.get(i).getMarkerInfo() != null) {
                        int userMarkerCount = getMarkerCount(Constant.MarkerType.USER);
                        int giftMarkerCount = getMarkerCount(Constant.MarkerType.GIFT);
                        int townMarkerCount = getMarkerCount(Constant.MarkerType.TOWN);
                        int shopMarkerCount = getMarkerCount(Constant.MarkerType.SHOP);
                        int shopNewMarkerCount = getMarkerCount(Constant.MarkerType.SHOP_NEW);
                        int distributionPointMarkerCount = getMarkerCount(Constant.MarkerType.DISTRIBUTION_POINT);
                        int rabbitMarkerCount = getMarkerCount(Constant.MarkerType.RABBIT);
                        int countyMarkerCount = getMarkerCount(Constant.MarkerType.COUNTY);
                        int villageMarkerCount = getMarkerCount(Constant.MarkerType.VILLAGE);


                        //添加用户Marker点
                        Cluster cluster = mShowClusters.get(i);
                        if (mShowClusters.get(i).getMarkerInfo().videoSquareInfo!=null){
                            if (cluster.getMarkerInfo().markerType == Constant.MarkerType.ME){
                                addCluster(cluster);
                            }else if (cluster.getMarkerInfo().videoSquareInfo.Zindex>0){
                                addCluster(cluster);
                            }else if (userMarkerCount < maxCountyMarkerCount){
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().videoSquareInfo.userId + "") == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                            continue;
                        }
                        //添加礼包marker
                        if (giftMarkerCount < maxGiftMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().giftInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().giftInfo.giftId) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加镇marker
                        if (townMarkerCount < maxTownMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().townInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().townInfo.areaCode) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加门店marker
                        if (shopMarkerCount < maxShopMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().shopInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().shopInfo.shopId + SHOP_KEY) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加新开门店marker
                        if (shopNewMarkerCount < maxShopNewMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().shopNewInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().shopNewInfo.shopId + SHOP_NEW_KEY) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }

                        if (mShowClusters.get(i).getMarkerInfo().markerType == Constant.MarkerType.DISTRIBUTION_POINT) {
                            Loger.e(TAG,"addCluster()......添加的分销网点-distributionPointInfo--->" + mShowClusters.get(i).getMarkerInfo().distributionPointInfo);
                        }
                        //添加分销网点marker
                        if (distributionPointMarkerCount < maxDistributionPointMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().distributionPointInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().distributionPointInfo.shopId + DISTRIBUTION_POINT_KEY) == null) {
                                    Log.e(TAG,"addCluster()......添加的分销网点:"+mShowClusters.get(i).getMarkerInfo().distributionPointInfo.shopName);
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加自己分销网点marker
                        //去重处理
                        if (mShowClusters.get(i).getMarkerInfo().mineDistributionPointInfo != null) {
                            Log.e(TAG,"添加自己的分销网点");
                            addCluster(mShowClusters.get(i));
                        }
                        //添加兔子marker
                        if (rabbitMarkerCount < maxRabbitMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().rabbitInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().rabbitInfo.id + "") == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加县marker
                        if (countyMarkerCount < maxCountyMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().countyInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().countyInfo.areaCode) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加村marker
                        if (villageMarkerCount < maxVillageMarkerCount) {
                            //去重处理
                            if (mShowClusters.get(i).getMarkerInfo().villageInfo != null) {
                                if (clusterHashMap.get(mShowClusters.get(i).getMarkerInfo().villageInfo.areaCode) == null) {
                                    addCluster(mShowClusters.get(i));
                                }
                            }
                        }
                        //添加邀请兔子marker
                        if (mShowClusters.get(i).getMarkerInfo().markerType == Constant.MarkerType.INVITE_RABBIT) {
                            addCluster(mShowClusters.get(i));
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    /**
     * 将单个聚合元素添加至地图显示
     *
     * @param cluster
     */
    private synchronized void addCluster(final Cluster cluster) {
        if (mAMap == null) return;
        int num = cluster.getClusterCount();
        if (cluster.getMarker() == null) {

            LatLng latlng = cluster.getPosition();
            MarkerOptions markerOptions = new MarkerOptions();
//
//            ArrayList<BitmapDescriptor> giflist = new ArrayList<>();
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_1));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_2));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_3));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_4));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_5));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_6));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_7));
//            giflist.add(BitmapDescriptorFactory.fromResource(R.mipmap.shop_point_8));

            BitmapDescriptor bitmapDescriptor = BitmapDescriptorFactory.fromView(MarkerViewUtil.inflateViewByDrawable(mContext,null,cluster.getMarkerInfo(), num,0));


//            if (cluster.getMarkerInfo().markerType == Constant.MarkerType.DISTRIBUTION_POINT) {
//                markerOptions.anchor(0.5f, 0.5f).icons(giflist).position(latlng);
//            } else {
                markerOptions.anchor(0.5f, 0.5f).icon(bitmapDescriptor).position(latlng);
//            }

            //设置marker层级，礼包在最上层
            markerOptions.zIndex(getMarkerZIndex(cluster.getMarkerInfo().markerType));
            if (cluster.getMarkerInfo().markerType == Constant.MarkerType.USER && cluster.getMarkerInfo().videoSquareInfo!=null){
                markerOptions.zIndex(cluster.getMarkerInfo().videoSquareInfo.Zindex);
            }else if (cluster.getMarkerInfo().markerType == Constant.MarkerType.DISTRIBUTION_POINT){
                DistributionPointInfo info = cluster.getMarkerInfo().distributionPointInfo;
                if (info!=null && info.squareLightFlg == 1 && info.infocompleted){
                    markerOptions.zIndex(9);
                }
            }else if (cluster.getMarkerInfo().markerType == Constant.MarkerType.MINE_DISTRIBUTION_POINT){
                markerOptions.zIndex(9);
            }
            Marker marker = mAMap.addMarker(markerOptions);
            marker.setObject(cluster);
            cluster.setMarker(marker);
            iconGeneratorMap.put(marker, new MarkIconGenerator(mContext, marker, num, cluster.getMarkerInfo()));
            MarkerViewUtil.loadIcon(mContext,iconGeneratorMap,cluster);

            if (cluster.getMarkerInfo().markerType == Constant.MarkerType.RABBIT) {
                rabbitMarkerAnim(marker);
            }else if (cluster.getMarkerInfo().markerType == Constant.MarkerType.INVITE_RABBIT) {
                rabbitMarkerAnim(marker);
            }
        } else {
            //重新生成icon
            MarkIconGenerator markIconGenerator = iconGeneratorMap.get(cluster.getMarker());
            if (markIconGenerator != null) {
                markIconGenerator.setNumAndRefresh(num);
            }
        }

        if (cluster.getMarkerInfo().videoSquareInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().videoSquareInfo.userId + "",cluster);
        }
        if (cluster.getMarkerInfo().giftInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().giftInfo.giftId,cluster);
        }
        if (cluster.getMarkerInfo().townInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().townInfo.areaCode,cluster);
        }
        if (cluster.getMarkerInfo().shopInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().shopInfo.shopId + SHOP_KEY,cluster);
        }
        if (cluster.getMarkerInfo().shopNewInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().shopNewInfo.shopId + SHOP_NEW_KEY,cluster);
        }
        if (cluster.getMarkerInfo().distributionPointInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().distributionPointInfo.shopId + DISTRIBUTION_POINT_KEY,cluster);
        }
        if (cluster.getMarkerInfo().mineDistributionPointInfo!=null){
            clusterHashMap.put(cluster.getMarkerInfo().mineDistributionPointInfo.shopId + MINE_DISTRIBUTION_POINT_KEY,cluster);
        }
        if (cluster.getMarkerInfo().rabbitInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().rabbitInfo.id + "",cluster);
        }
        if (cluster.getMarkerInfo().searchUserResultInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().searchUserResultInfo.getUserId(),cluster);
        }
        if (cluster.getMarkerInfo().countyInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().countyInfo.areaCode,cluster);
        }
        if (cluster.getMarkerInfo().villageInfo != null) {
            clusterHashMap.put(cluster.getMarkerInfo().villageInfo.areaCode,cluster);
        }
        if (cluster.getMarkerInfo().markerType == Constant.MarkerType.INVITE_RABBIT) {
            clusterHashMap.put(INVITE_RABBIT_ID,cluster);
        }

    }

    /**
     * 获取marker层级
     * @param markerType
     * @return
     */
    private synchronized int  getMarkerZIndex (int markerType) {
        int zIndex = 0;
        switch (markerType) {
            case Constant.MarkerType.USER:
                zIndex = 1;
                break;
            case Constant.MarkerType.SEACH_USER:
                zIndex = 1;
                break;
            case Constant.MarkerType.COUNTY:
                zIndex = 2;
                break;
            case Constant.MarkerType.TOWN:
                zIndex = 3;
                break;
            case Constant.MarkerType.VILLAGE:
                zIndex = 4;
                break;
            case Constant.MarkerType.SHOP:
                zIndex = 5;
                break;
            case Constant.MarkerType.SHOP_NEW:
                zIndex = 6;
                break;
            case Constant.MarkerType.DISTRIBUTION_POINT:
            case Constant.MarkerType.MINE_DISTRIBUTION_POINT:
                zIndex = 7;
                break;
            case Constant.MarkerType.ME:
                zIndex = 10;
                break;
            case Constant.MarkerType.GIFT:
                zIndex = 11;
                break;
            case Constant.MarkerType.RABBIT:
                zIndex = 12;
                break;
            case Constant.MarkerType.INVITE_RABBIT:
                zIndex = 13;
                break;
        }
        return zIndex;
    }

    //移除地图上除中心点的所有Maker
    public void clearMarker() {
        if (mAMap != null) {
            mAMap.clear();
        }
        if (clusterHashMap != null) {
            clusterHashMap.clear();
        }
        if (iconGeneratorMap != null) {
            iconGeneratorMap.clear();
        }
        if (mAllClusters != null) {
            mAllClusters.clear();
        }
        if (mShowClusters != null) {
            mShowClusters.clear();
        }
    }

    /**
     * 初始化显示cluster数据
     */
    public synchronized void initClusterData (List<Cluster> clusterList) {
        Loger.e(TAG,"initClusterData()......");
        try {
            //移除可视区域外的maker
            removeNotInScreenMarker();

            if (mAllClusters == null) return;
            if (mShowClusters == null) return;

            mAllClusters.clear();
            mAllClusters.addAll(clusterList);
            if (mAllClusters.size() == 0) return;

            mShowClusters.clear();

            for (int i=0;i<mAllClusters.size();i++) {
                if (mAllClusters.get(i).getMarkerInfo() != null) {
                    switch (mAllClusters.get(i).getMarkerInfo().markerType) {
                        case Constant.MarkerType.GIFT://礼包
                            if (mAllClusters.get(i).getMarkerInfo().giftInfo != null) {
                                //礼物不聚合直接添加显示
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().giftInfo.giftId) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.TOWN://镇
                            if (mAllClusters.get(i).getMarkerInfo().townInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().townInfo.areaCode) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.SHOP://门店
                            if (mAllClusters.get(i).getMarkerInfo().shopInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().shopInfo.shopId + SHOP_KEY) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }

                            break;
                        case Constant.MarkerType.SHOP_NEW://新开门店
                            if (mAllClusters.get(i).getMarkerInfo().shopNewInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().shopNewInfo.shopId + SHOP_NEW_KEY) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }

                            break;
                        case Constant.MarkerType.DISTRIBUTION_POINT://分销网点
                            if (mAllClusters.get(i).getMarkerInfo().distributionPointInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().distributionPointInfo.shopId + DISTRIBUTION_POINT_KEY) == null) {
                                    Log.e(TAG,"initClusterData()-添加的分销网点:"+ mAllClusters.get(i).getMarkerInfo().distributionPointInfo.shopName);
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.MINE_DISTRIBUTION_POINT://自己的分销网点
                            /*Cluster info = clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().mineDistributionPointInfo.shopId + MINE_DISTRIBUTION_POINT_KEY);
                            boolean hasShow =  info !=null;
                            Log.e(TAG,"添加自己的分销网点，是否已有自己的分销网点数据："+ hasShow);
                            if (info!=null && mAllClusters.get(i).getMarkerInfo().mineDistributionPointInfo.equals(info.getMarkerInfo().mineDistributionPointInfo)) {
                                Log.e(TAG,"添加自己的分销网点，无自己的分销网点数据或数据已刷新：");
                                mShowClusters.add(mAllClusters.get(i));
                            } else if (info == null){
                                mShowClusters.add(mAllClusters.get(i));
                            }*/

                            Cluster existMinePointCluster = clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().mineDistributionPointInfo.shopId + MINE_DISTRIBUTION_POINT_KEY);
                            if (existMinePointCluster != null) {
                                //刷新数据
                                Cluster newMinePoitCluster = mAllClusters.get(i);
                                existMinePointCluster.getMarker().setObject(newMinePoitCluster);

                                //刷新头像
                                existMinePointCluster.setIconRes(newMinePoitCluster.getIconRes());
                                MarkerViewUtil.loadIcon(mContext,iconGeneratorMap,existMinePointCluster);

                            } else {
                                mShowClusters.add(mAllClusters.get(i));
                            }

                            if (mAllClusters.get(i).getMarkerInfo().mineDistributionPointInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().mineDistributionPointInfo.shopId + MINE_DISTRIBUTION_POINT_KEY) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.USER://用户
                        case Constant.MarkerType.ME://自己
                            LatLng latlng = mAllClusters.get(i).getPosition();
                            Cluster existCluster = getCluster(latlng);
                            if (existCluster != null) {
                                existCluster.addClusterItem(mAllClusters.get(i));
                            } else {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().videoSquareInfo.userId + "") == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.RABBIT:
                            if (mAllClusters.get(i).getMarkerInfo().rabbitInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().rabbitInfo.id + "") == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.COUNTY:
                            if (mAllClusters.get(i).getMarkerInfo().countyInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().countyInfo.areaCode) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.VILLAGE:
                            if (mAllClusters.get(i).getMarkerInfo().villageInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().villageInfo.areaCode) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.SEACH_USER:
                            if (mAllClusters.get(i).getMarkerInfo().searchUserResultInfo != null) {
                                if (clusterHashMap.get(mAllClusters.get(i).getMarkerInfo().searchUserResultInfo.getUserId()) == null) {
                                    //去重
                                    mShowClusters.add(mAllClusters.get(i));
                                }
                            }
                            break;
                        case Constant.MarkerType.INVITE_RABBIT:
                            if (clusterHashMap.get(INVITE_RABBIT_ID) == null) {
                                //去重
                                mShowClusters.add(mAllClusters.get(i));
                            }
                            break;
                    }
                }
            }
            addCluster();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Loger.e(TAG,"initClusterData-mShowClusters.size() = " + mShowClusters.size());

    }

    public MsgResult getZoomInData () {
        MsgResult msgResult = null;
        //放大是移出动画
        Set<Cluster> redrawClusters = new HashSet<>();
        Map<Cluster, LatLng> moveClusters = new HashMap<>();

        for (Cluster cluster : mAllClusters) {
            LatLng latlng = cluster.getPosition();
            Cluster existCluster = getCluster(latlng);
            if (existCluster == null) {
                Cluster parent = findParent(cluster);
                if (parent == null) {
                    continue;
                }
                parent.removeClusterItem(cluster);
                //独立出一个聚合点
                mShowClusters.add(cluster);

                moveClusters.put(cluster, parent.getPosition());
                redrawClusters.add(parent);
            } else {
                //
                if (moveClusters.containsKey(existCluster)) {
                    Cluster parent = findParent(cluster);
                    if (parent == null) {
                        continue;
                    }
                    parent.removeClusterItem(cluster);
                    existCluster.addClusterItem(cluster);
                }
            }
        }
        msgResult = new MsgResult(moveClusters, redrawClusters);
        return msgResult;
    }

    public MsgResult getZoomOutData () {
        MsgResult msgResult = null;
        Set<Cluster> redrawClusters = new HashSet<>();
        Map<Cluster, LatLng> moveClusters = new HashMap<>();
        List<Cluster> tempList = new ArrayList<>();
        tempList.addAll(mShowClusters);
        for (Cluster cluster : tempList) {
            LatLng latlng = cluster.getPosition();
            Cluster existCluster = getCluster(latlng);
            if (existCluster != null
                    && !existCluster.equals(cluster)) {
                existCluster.addAllClusterItem(cluster.getClusterItems());
                cluster.clearClusterItem();

                mShowClusters.remove(cluster);

                moveClusters.put(cluster, existCluster.getPosition());
                redrawClusters.add(existCluster);
            }
        }
        tempList.clear();
        msgResult = new MsgResult(moveClusters, redrawClusters);
        return msgResult;
    }

    /**
     * 移除不在屏幕的点
     */
    public void removeNotInScreenMarker () {
        Loger.e(TAG,"removeNotInScreenMarker()......");
        if (mAMap == null) return;
        List<Marker> markerList = mAMap.getMapScreenMarkers();

        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                if (!isInScreen(marker.getPosition())) {
                    //不移除自己
                    Cluster cluster = (Cluster) marker.getObject();
                    if (cluster != null) {
                        if (cluster.getMarkerInfo() != null) {
                            if (cluster.getMarkerInfo().markerType != Constant.MarkerType.ME &&
                                    cluster.getMarkerInfo().markerType != Constant.MarkerType.INVITE_RABBIT) {
                                marker.destroy();
                            }
                        }
                    }
                }
            }
        }

        removeNotInScreenCacheData(-1);
        removeNotInScreenIcon(-1);
        removeNotInScreenCacheMap(-1);
    }

    public void removeMarkerByType (int markerType) {
        Loger.e(TAG,"removeMineMarker()......");
        if (mAMap == null) return;
        List<Marker> markerList = mAMap.getMapScreenMarkers();

        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                Cluster cluster = (Cluster) marker.getObject();
                if (cluster != null) {
                    if (cluster.getMarkerInfo() != null) {
                        if (cluster.getMarkerInfo().markerType == markerType) {
                            marker.destroy();
                        } else {
                            if (!isInScreen(marker.getPosition())) {
                                marker.destroy();
                            }
                        }
                    }
                }
            }
        }

        removeNotInScreenCacheData(markerType);
        removeNotInScreenIcon(markerType);
        removeNotInScreenCacheMap(markerType);
    }

    /**
     * removeMineMarker 是否移除自己marker
     * 移除不在屏幕可视区域的marker数据
     */
    private void removeNotInScreenCacheData (int removeMarkerType) {
        Loger.e(TAG,"removeNotInScreenData()......");
        if (mAMap == null) return;

        try {
            if (mAllClusters != null && mAllClusters.size() > 0) {
                for (int i=0;i<mAllClusters.size();i++) {
                    if (mAllClusters.get(i).getMarkerInfo() != null) {
                        if (mAllClusters.get(i).getMarkerInfo().markerType == removeMarkerType) {
                            mAllClusters.remove(i);
                        } else {
                            if (!isInScreen(mAllClusters.get(i).getPosition())) {
                                mAllClusters.remove(i);
                            }
                        }
                    }
                }
            }
            if (mShowClusters != null && mShowClusters.size() > 0) {
                for (int i=0;i<mShowClusters.size();i++) {
                    if (mShowClusters.get(i).getMarkerInfo() != null) {
                        if (mShowClusters.get(i).getMarkerInfo().markerType == removeMarkerType) {
                            mShowClusters.remove(i);
                        } else {
                            if (!isInScreen(mShowClusters.get(i).getPosition())) {
                                mShowClusters.remove(i);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 释放不在屏幕可视区域的marker图标
     */
    private void removeNotInScreenIcon (int removeMarkerType) {
        try {
            if (iconGeneratorMap != null) {
                if (iconGeneratorMap.size() > 0) {
                    Iterator<Map.Entry<Marker, MarkIconGenerator>> iterator = iconGeneratorMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<Marker, MarkIconGenerator> entry = iterator.next();
                        Marker marker = entry.getKey();

                        Cluster cluster = (Cluster) marker.getObject();
                        if (cluster != null) {
                            if (cluster.getMarkerInfo() != null) {
                                if (cluster.getMarkerInfo().markerType == removeMarkerType) {
                                    MarkIconGenerator generator = entry.getValue();
                                    generator.destoryMarker();
                                    iterator.remove();
                                } else {
                                    if (!isInScreen(marker.getPosition())) {
                                        MarkIconGenerator generator = entry.getValue();
                                        generator.destoryMarker();
                                        iterator.remove();
                                    }
                                }
                            }
                        }
                    }
                }
                Loger.e(TAG,"removeNotInScreenIcon()-iconGeneratorMap.size() = " + iconGeneratorMap.size());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void removeNotInScreenCacheMap (int removeMarkerType) {
        Loger.e(TAG,"removeNotInScreenCacheMap()......");
        try {
            if (clusterHashMap != null) {
                if (clusterHashMap.size() > 0) {
                    Iterator<Map.Entry<String,Cluster>> iterator = clusterHashMap.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String,Cluster> entry = iterator.next();
                        Cluster cluster = entry.getValue();

                        if (cluster != null) {
                            if (cluster.getMarkerInfo() != null) {
                                if (cluster.getMarkerInfo().markerType == removeMarkerType) {
                                    iterator.remove();
                                } else {
                                    if (!isInScreen(cluster.getPosition())) {
                                        iterator.remove();
                                    }
                                }
                            }
                        }
                    }
                }
                Loger.e(TAG,"removeNotInScreenIcon()-iconGeneratorMap.size() = " + iconGeneratorMap.size());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isInScreen (LatLng latLng) {
        boolean contains = false;
        if (mAMap != null) {
            if (latLng != null) {
                VisibleRegion visibleRegion = mAMap.getProjection().getVisibleRegion();
                if (latLng.longitude >= visibleRegion.farLeft.longitude && latLng.longitude <= visibleRegion.farRight.longitude) {
                    if (latLng.latitude >= visibleRegion.nearLeft.latitude && latLng.latitude <= visibleRegion.farLeft.latitude) {
                        contains = true;
                    }
                }
            }
        }
        return contains;
    }

    /**
     * 某个点是否在区域内
     * @param latLng 需要判断的点
     * @return
     */
    public boolean polygonCon(LatLng latLng) {
        Loger.e(TAG,"polygonCon()......");
        boolean contains = true;
        if (mAMap == null) return contains;
        List<LatLng> latLngList = new ArrayList<>();
        VisibleRegion visibleRegion = mAMap.getProjection().getVisibleRegion();
        if (visibleRegion != null) {
            latLngList.add(visibleRegion.farLeft);
            latLngList.add(visibleRegion.farRight);
            latLngList.add(visibleRegion.nearLeft);
            latLngList.add(visibleRegion.nearRight);

            PolygonOptions options = new PolygonOptions();
            for (LatLng i : latLngList) {
                options.add(i);
            }
            options.visible(false); //设置区域是否显示
            Polygon polygon = mAMap.addPolygon(options);
            contains = polygon.contains(latLng);
            polygon.remove();
        }
        Loger.e(TAG,"polygonCon()......contains = " + contains);
        Loger.e(TAG,"polygonCon()......latLng = " + latLng.longitude + "/" + latLng.latitude);

        return contains;
    }

    private Cluster findParent(Cluster cluster) {
        for (Cluster showParent : mShowClusters) {
            if (showParent.containsClusterItem(cluster)) {
                return showParent;
            }
        }
        return null;
    }

    /**
     * 根据一个点获取是否可以依附的聚合点，没有则返回null
     *
     * @param latLng
     * @return
     */
    private synchronized Cluster getCluster(LatLng latLng) {
        try {
            if (latLng == null) return null;

            Point point = mProjection.toScreenLocation(latLng);
            if (mShowClusters != null && mShowClusters.size() > 0) {
                for (int i=0;i<mShowClusters.size();i++) {
                  /*  if (calculateDistance(mShowClusters.get(i), point)) {
                        return mShowClusters.get(i);
                    }*/
                    if (mShowClusters.get(i).getPosition() != null) {
                        if (latLng.latitude == mShowClusters.get(i).getPosition().latitude && latLng.longitude == mShowClusters.get(i).getPosition().longitude) {
                            return mShowClusters.get(i);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    private synchronized Cluster getShopCluster(LatLng latLng,int markerType) {
        try {
            if (latLng == null) return null;

            Point point = mProjection.toScreenLocation(latLng);
            if (mShowClusters != null && mShowClusters.size() > 0) {
                for (int i=0;i<mShowClusters.size();i++) {
                    if (mShowClusters.get(i).getMarkerInfo() != null) {
                        if (markerType == mShowClusters.get(i).getMarkerInfo().markerType) {
                            if (calculateDistance(mShowClusters.get(i), point)) {
                                return mShowClusters.get(i);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getShowClusterCount () {
        return mShowClusters != null ? mShowClusters.size() : 0;
    }

    /**
     * @param cluster
     * @param point
     * @return true 表示这个点在这个范围内
     */
    private synchronized boolean calculateDistance(Cluster cluster, Point point) {
        Point poi = mProjection.toScreenLocation(cluster.getPosition());
        double distance = getDistanceBetweenTwoPoints(point.x, point.y,
                poi.x, poi.y);
        if (distance < mClusterRadius) {
            return true;
        }
        return false;
    }

    /**
     * 两点的距离
     *
     * @param x1
     * @param y1
     * @param x2
     * @param y2
     * @return
     */
    private double getDistanceBetweenTwoPoints(double x1, double y1, double x2,
                                               double y2) {
        double distance = Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2)
                * (y1 - y2));
        return distance;
    }

    public void onDestroy () {
        if (clusterHashMap != null) {
            clusterHashMap.clear();
            clusterHashMap = null;
        }

        if (mAllClusters != null) {
            mAllClusters.clear();
            mAllClusters = null;
        }
        if (mShowClusters != null) {
            mShowClusters.clear();
            mShowClusters = null;
        }
        //销毁生成器
        if (iconGeneratorMap != null) {
            for (Map.Entry<Marker, MarkIconGenerator> entrie : iconGeneratorMap.entrySet()) {
                MarkIconGenerator generator = entrie.getValue();
                generator.destoryMarker();
            }
            iconGeneratorMap.clear();
            iconGeneratorMap = null;
        }

    }

    public List<Marker> getAllMarker () {
        if (mAMap == null) return null;
        List<Marker> markerList = mAMap.getMapScreenMarkers();
        return markerList;
    }

    public List<Marker> getRabbitMarker() {
        List<Marker> markerList = getAllMarker();
        List<Marker> rabbitList = new ArrayList<>();
        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                Object obj = marker.getObject();
                if (obj != null) {
                    Cluster cluster = (Cluster) obj;
                    if (cluster != null) {
                        MarkerInfo markerInfo = cluster.getMarkerInfo();
                        if (markerInfo != null) {
                            if (markerInfo.markerType == Constant.MarkerType.RABBIT) {
                                rabbitList.add(marker);
                            }
                        }
                    }
                }
            }
        }
        return rabbitList;
    }

    /**
     *
     * @param //0 用户；1 自己；2 礼包；3 分销网点；4 门店；5 镇
     * 获取用户marker数量（不包含自己）
     * @return
     */
    public int getMarkerCount (int markerType) {
        int markerCount = 0;
        List<Marker> markerList = getAllMarker();
        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                Object obj = marker.getObject();
                if (obj != null) {
                    Cluster cluster = (Cluster) obj;
                    if (cluster != null) {
                        MarkerInfo markerInfo = cluster.getMarkerInfo();
                        if (markerInfo != null) {
                            if (markerType == Constant.MarkerType.GIFT) {
                                //礼包
                                if (markerInfo.giftInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.USER) {
                                //用户（不包含自己）
                                if (markerInfo.videoSquareInfo != null && markerInfo.markerType != Constant.MarkerType.ME) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.TOWN) {
                                if (markerInfo.townInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.SHOP) {
                                if (markerInfo.shopInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.SHOP_NEW) {
                                if (markerInfo.shopNewInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.DISTRIBUTION_POINT) {
                                if (markerInfo.distributionPointInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
                                if (markerInfo.mineDistributionPointInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.RABBIT) {
                                if (markerInfo.rabbitInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.COUNTY) {
                                if (markerInfo.countyInfo != null) {
                                    markerCount++;
                                }
                            } else if (markerType == Constant.MarkerType.VILLAGE) {
                                if (markerInfo.villageInfo != null) {
                                    markerCount++;
                                }
                            }
                        }
                    }
                }
            }
        }
        return markerCount;
    }

    /**
     * 设置最大用户marker数量
     * @param maxUserMarkerCount
     */
    public void setMaxUserMarkerCount (int maxUserMarkerCount) {
        Loger.e(TAG,"setMaxUserMarkerCount()......maxUserMarkerCount = " + maxUserMarkerCount);
        this.maxUserMarkerCount = maxUserMarkerCount;
    }

    /**
     * 设置最大礼包makrer数量
     * @param maxGiftMarkerCount
     */
    public void setMaxGiftMarkerCount (int maxGiftMarkerCount) {
        Loger.e(TAG,"setMaxGiftMarkerCount()......maxGiftMarkerCount = " + maxGiftMarkerCount);
        this.maxGiftMarkerCount = maxGiftMarkerCount;
    }
    /**
     * 设置最大兔子marker数量
     * @param maxRabbitMarkerCount
     */
    public void setMaxRabbitMarkerCount (int maxRabbitMarkerCount) {
        Loger.e(TAG,"setMaxGiftServiceCount()......maxRabbitMarkerCount = " + maxRabbitMarkerCount);
        this.maxRabbitMarkerCount = maxRabbitMarkerCount;
    }
    public void setLessPersonCount (int lessPersonCount) {
        Loger.e(TAG,"setLessPersonCount()......lessPersonCount = " + lessPersonCount);
        this.lessPersonCount = lessPersonCount;
    }


    private void rabbitMarkerAnim (Marker screenMarker) {
        Loger.e(TAG,"rabbitMarkerAnim()......");
        if (mAMap == null) return;
        if (mContext == null) return;
        if (screenMarker == null) return;
        //根据屏幕距离计算需要移动的目标点
        final LatLng latLng = screenMarker.getPosition();
        Point point =  mAMap.getProjection().toScreenLocation(latLng);
        if (point == null) return;
        point.y -= DensityUtil.dip2px(mContext,10);
        LatLng target = mAMap.getProjection()
                .fromScreenLocation(point);
        //使用TranslateAnimation,填写一个需要移动的目标点
        TranslateAnimation animation = new TranslateAnimation(target);
        animation.setInterpolator(new Interpolator() {
            @Override
            public float getInterpolation(float input) {
                // 模拟重加速度的interpolator
                if(input <= 0.5) {
                    return (float) (0.5f - 2 * (0.5 - input) * (0.5 - input));
                } else {
                    return (float) (0.5f - Math.sqrt((input - 0.5f)*(1.5f - input)));
                }
            }
        });
        //整个移动所需要的时间
        animation.setDuration(2000);
        //设置动画无限循环
        animation.setRepeatCount(Animation.INFINITE);
        //设置动画
        screenMarker.setAnimation(animation);
        //开始动画
        screenMarker.startAnimation();
    }

    public void startRabbitAnim () {
        Loger.e(TAG,"startRabbitAnim()......");
        List<Marker> markerList = getRabbitMarker();
        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                marker.setVisible(true);
                rabbitMarkerAnim(marker);
            }
        }
    }
    public void stopRabbitAnim () {
        Loger.e(TAG,"stopRabbitAnim()......");
        List<Marker> markerList = getRabbitMarker();
        if (markerList != null && markerList.size() > 0) {
            for (Marker marker : markerList) {
                marker.setVisible(false);
            }
        }
    }

    public void onCameraChangeFinish (CameraPosition cameraPosition,float currentLevel) {
        Loger.e(TAG,"onCameraChangeFinish()......");
        float levelTemp = cameraPosition.zoom;
        // 1，分销网点；2，门店 ；3，镇信息；4 县；5，村
        if (levelTemp >= shopLevel_5KM && levelTemp <= shopLevel_2KM) {//5公里-2公里 门店
        } else if (levelTemp >= shopLevel_2KM && levelTemp <= shopLevel_500M) {//2公里-500米分销网点，门店,县
            removeMarkerByType(Constant.MarkerType.SHOP);
        } else if (levelTemp >= shopLevel_500M && levelTemp <= shopLevel_50M) {//500米-50米 分销网点，门店，镇
            removeMarkerByType(Constant.MarkerType.SHOP);
            removeMarkerByType(Constant.MarkerType.COUNTY);
        }else if (levelTemp >= shopLevel_50M) {//大于50米分销网点，门店,村
            removeMarkerByType(Constant.MarkerType.SHOP);
            removeMarkerByType(Constant.MarkerType.COUNTY);
            removeMarkerByType(Constant.MarkerType.TOWN);
        }

        if (rabbitLatLng == null) {
            getRabbitLatLng();
        }
        if (rabbitLatLng != null) {
            if (!isInScreen(rabbitLatLng)) {
                int userCount = getMarkerCount(Constant.MarkerType.USER);
                Loger.e(TAG,"onCameraChangeFinish()......userCount = " + userCount);
                Loger.e(TAG,"onCameraChangeFinish()......lessPersonCount = " + lessPersonCount);
                if (userCount < lessPersonCount) {
                    removeMarkerByType(Constant.MarkerType.INVITE_RABBIT);
                    addInviteRabbitMarker();
                }
            }
        }

        if (levelTemp != currentLevel) {

        } else {
            //移动地图
        }
    }


    /**
     * 获取兔子随机经纬度
     */
    private LatLng getRabbitLatLng () {
        LatLng latLng = null;
        if (mAMap == null) return latLng;
        VisibleRegion visibleRegion = mAMap.getProjection().getVisibleRegion();
        if (visibleRegion == null) return latLng;

        double latitude = RandomUtil.getDoubleRandom(visibleRegion.nearLeft.latitude, visibleRegion.farLeft.latitude,1);
        double longitude = RandomUtil.getDoubleRandom(visibleRegion.farLeft.longitude,visibleRegion.farRight.longitude,1);
        latLng = new LatLng(latitude,longitude);

        rabbitLatLng = latLng;
        return latLng;
    }

    public void refreshMarkerIcon (final Marker marker) {
        Loger.e(TAG,"refreshMarkerIcon()......");
        if (marker == null) {
            Loger.e(TAG,"refreshMarkerIcon()......marker == null");
            return;
        }

        MainHandler.get().post(new Runnable() {
            @Override
            public void run() {
                //重新生成icon
                MarkIconGenerator markIconGenerator = iconGeneratorMap.get(marker);
                if (markIconGenerator != null) {
                    markIconGenerator.refreshIcon(1);
                }

                if (lastMarkIconGenerator != null) {
                    lastMarkIconGenerator.refreshIcon(2);
                }
                lastMarkIconGenerator = markIconGenerator;
            }
        });

    }

}
