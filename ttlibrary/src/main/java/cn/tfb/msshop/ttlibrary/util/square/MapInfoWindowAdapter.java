package cn.tfb.msshop.ttlibrary.util.square;
/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MapInfoWindowAdapter
 * Author: Victor
 * Date: 2020/1/2 14:14
 * Description:
 * -----------------------------------------------------------------
 */

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.Marker;
import com.bumptech.glide.Glide;

import java.text.DecimalFormat;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

public class MapInfoWindowAdapter implements AMap.InfoWindowAdapter, View.OnClickListener {
    private String TAG = "MapInfoWindowAdapter";
    private Context mContext;
    private CircleBorderImageView mCivAvatar;
//    private ImageView mIvShopMore;
    private TextView mTvPromotion;

    private Cluster cluster;
    private int markerType;
    private String avatarUrl;
    private Animation mAnimShow;

    public MapInfoWindowAdapter(Context context) {
        mContext = context;
    }

    @Override
    public View getInfoWindow(Marker marker) {
        initData(marker);
        View view = inflateView();
        if (view != null) {
            view.startAnimation(mAnimShow);
            render(marker,view);
        } else {
            Log.e(TAG,"getInfoWindow()......view == null");
        }
        return view;
    }

    private void initData(Marker marker) {
        mAnimShow = AnimationUtils.loadAnimation(mContext, R.anim.anim_square_info_window_show);
        mAnimShow.setFillAfter(true);

        if (marker != null) {
            if (marker.getObject() != null) {
                cluster = (Cluster) marker.getObject();
                markerType = cluster.getMarkerInfo().markerType;
                if (cluster.getMarkerInfo().shopInfo != null) {
                    avatarUrl = cluster.getMarkerInfo().shopInfo.shopLogUrl;
                }
                if (cluster.getMarkerInfo().shopNewInfo != null) {
                    avatarUrl = cluster.getMarkerInfo().shopNewInfo.imageUrl;
                }
                if (cluster.getMarkerInfo().distributionPointInfo != null) {
                    avatarUrl = cluster.getMarkerInfo().distributionPointInfo.shopLogUrl;
                }
                if (cluster.getMarkerInfo().mineDistributionPointInfo != null) {
                    avatarUrl = cluster.getMarkerInfo().mineDistributionPointInfo.shopLogUrl;
                }
            }
        }
    }

    private View inflateView() {
        if (markerType == Constant.MarkerType.DISTRIBUTION_POINT ||
                markerType == Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
            return LayoutInflater.from(mContext).inflate(R.layout.map_info_window, null);
        }
        return null;
    }

    @Override
    public View getInfoContents(Marker marker) {
        return null;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.civ_avatar) {
//            ToastUtils.show(mContext,"you touch infowindow avatar");
        }
    }

    public void render(Marker marker, View view) {
        if (marker == null) return;
        if (view == null) return;
        mCivAvatar = view.findViewById(R.id.civ_avatar);
//        mIvShopMore = view.findViewById(R.id.iv_info_window_shop_more);
        mTvPromotion = view.findViewById(R.id.tv_info_window_promotion);
        Glide.with(mContext).load(avatarUrl).placeholder(R.mipmap.ic_avatar_place_holder).into(mCivAvatar);
        mCivAvatar.setOnClickListener(this);
        if (cluster != null) {
            if (cluster.getMarkerInfo() != null) {

                DistributionPointInfo info = null;
                if (cluster.getMarkerInfo().markerType == Constant.MarkerType.DISTRIBUTION_POINT) {
                    info = cluster.getMarkerInfo().distributionPointInfo;
                } else if (cluster.getMarkerInfo().markerType == Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
                    info = cluster.getMarkerInfo().mineDistributionPointInfo;
                }

                if (info != null) {
//                    mIvShopMore.setVisibility(cluster.getMarkerInfo().distributionPointInfo.isDense == 1 ? View.VISIBLE : View.GONE);

                    boolean isLight = info.squareLightFlg == 1 && info.infocompleted;

                    if (isLight && info.hasDiscount == 1) {
                        String promotionText = "";
                        if (info.cutdownType == 1) {
                            promotionText = String.format("%s折",new DecimalFormat("0.#").format(info.discountValue));
                        } else if (info.cutdownType == 2) {
                            promotionText = String.format("减%s元",new DecimalFormat("0.##").format(info.cutdownAmt));
                        }
                        mTvPromotion.setText(promotionText);
                        mTvPromotion.setVisibility(TextUtils.isEmpty(promotionText) ? View.GONE : View.VISIBLE);
                    }
                }
            }
        }
    }
}
