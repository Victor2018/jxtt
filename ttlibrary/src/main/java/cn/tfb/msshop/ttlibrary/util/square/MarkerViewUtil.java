package cn.tfb.msshop.ttlibrary.util.square;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.maps.model.Marker;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.lang.annotation.Target;
import java.text.DecimalFormat;
import java.util.HashMap;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.net.videoUpload.impl.TVCClient;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.widget.AnimatorImageView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MarkerViewUtil.java
 * Author: Victor
 * Date: 2019/8/28 9:44
 * Description:
 * -----------------------------------------------------------------
 */
public class MarkerViewUtil {

    public static IconRes getIconRes(MarkerInfo info) {
        IconRes iconRes = null;
        if (info != null) {
            String avatarUrl = "";
            switch (info.markerType) {
                case Constant.MarkerType.ME:
                    avatarUrl = info.videoSquareInfo.shopPic;
                    if (TextUtils.isEmpty(avatarUrl)) {
                        avatarUrl = info.videoSquareInfo.userPic;
                    }
                    if (TextUtils.isEmpty(avatarUrl)){
                        iconRes = new IconRes(R.mipmap.tt_ic_square_mine);
                    }else{
                        iconRes = new IconRes(avatarUrl);
                    }

                case Constant.MarkerType.USER:
                    if (info.videoSquareInfo != null) {
                        avatarUrl = info.videoSquareInfo.shopPic;
                        if (TextUtils.isEmpty(avatarUrl)) {
                            avatarUrl = info.videoSquareInfo.userPic;
                        }
                        iconRes = new IconRes(avatarUrl);
                    }
                    break;
                case Constant.MarkerType.SEACH_USER:
                    if (info.searchUserResultInfo != null) {
                        avatarUrl = info.searchUserResultInfo.shopPic;
                        if (TextUtils.isEmpty(avatarUrl)) {
                            avatarUrl = info.searchUserResultInfo.logo;
                        }
                        iconRes = new IconRes(avatarUrl);
                    }
                    break;
                case Constant.MarkerType.SHOP_NEW:
                    if (info.shopNewInfo != null) {
                        iconRes = new IconRes(info.shopNewInfo.imageUrl);
                    }
                    break;
                case Constant.MarkerType.GIFT:
                    iconRes = new IconRes(R.mipmap.ic_square_gift);
                    break;
                case Constant.MarkerType.TOWN:
                    iconRes = new IconRes(R.mipmap.ic_square_town_marker);
                    break;
                case Constant.MarkerType.SHOP:
                    iconRes = new IconRes(R.mipmap.ic_square_shop_marker);
                    break;
                case Constant.MarkerType.DISTRIBUTION_POINT:
                    if (info.distributionPointInfo != null) {
                        boolean isLight = info.distributionPointInfo.squareLightFlg == 1 && info.distributionPointInfo.infocompleted;
                        iconRes = new IconRes(isLight ? info.distributionPointInfo.businessTypePhotoOn : info.distributionPointInfo.businessTypePhotoOff);
                    }
                    break;
                case Constant.MarkerType.MINE_DISTRIBUTION_POINT:
//                    iconRes = new IconRes(R.mipmap.ic_square_distribution_point);
                    if (info.mineDistributionPointInfo != null) {
                        boolean isLight = info.mineDistributionPointInfo.squareLightFlg == 1 && info.mineDistributionPointInfo.infocompleted;
                        iconRes = new IconRes(isLight ? info.mineDistributionPointInfo.businessTypePhotoOn : info.mineDistributionPointInfo.businessTypePhotoOff);
                    }
                    break;
                case Constant.MarkerType.RABBIT:
                    if (info.rabbitInfo != null) {
                        iconRes = new IconRes(info.rabbitInfo.imgUrl);
                    }
                    break;
                case Constant.MarkerType.COUNTY:
                    iconRes = new IconRes(R.mipmap.ic_square_county_marker);
                    break;
                case Constant.MarkerType.VILLAGE:
                    iconRes = new IconRes(R.mipmap.ic_square_village_marker);
                    break;
                case Constant.MarkerType.INVITE_RABBIT:
                    iconRes = new IconRes(R.mipmap.img_invite_rabbit_marker);
                    break;
            }
        }
        return iconRes;
    }

    public static View getMarkerView(Context context,int markerType) {
        View view = null;
        switch (markerType) {
            case Constant.MarkerType.GIFT://礼包
                view =  LayoutInflater.from(context).inflate(R.layout.map_gift_cell,null);
                break;
            case Constant.MarkerType.USER://用户
                view =  LayoutInflater.from(context).inflate(R.layout.map_user_cell,null);
                break;
            case Constant.MarkerType.ME://自己
                view =  LayoutInflater.from(context).inflate(R.layout.map_me_cell,null);
                break;
            case Constant.MarkerType.COUNTY://县
                view =  LayoutInflater.from(context).inflate(R.layout.map_county_cell,null);
                break;
            case Constant.MarkerType.TOWN://镇
                view =  LayoutInflater.from(context).inflate(R.layout.map_town_cell,null);
                break;
            case Constant.MarkerType.VILLAGE://村
                view =  LayoutInflater.from(context).inflate(R.layout.map_village_cell,null);
                break;
            case Constant.MarkerType.SHOP://门店
                view =  LayoutInflater.from(context).inflate(R.layout.map_shop_cell,null);
                break;
            case Constant.MarkerType.DISTRIBUTION_POINT://分销网点
            case Constant.MarkerType.MINE_DISTRIBUTION_POINT://自己的分销网点
                view =  LayoutInflater.from(context).inflate(R.layout.map_distribution_point_cell,null);
                break;
            case Constant.MarkerType.SHOP_NEW://新开门店
                view =  LayoutInflater.from(context).inflate(R.layout.map_shop_new_cell,null);
                break;
            case Constant.MarkerType.RABBIT://兔子
                view =  LayoutInflater.from(context).inflate(R.layout.map_rabbit_cell,null);
                break;
            case Constant.MarkerType.INVITE_RABBIT://兔子
                view =  LayoutInflater.from(context).inflate(R.layout.map_invite_rabbit_cell,null);
                break;
        }
        return view;
    }

    public static View inflateViewByDrawable(Context context, Drawable drawable, MarkerInfo markerInfo, int count,int infoWindowShowType) {
        if (markerInfo == null) return null;

        View view = getMarkerView(context,markerInfo.markerType);

        if (markerInfo.markerType == Constant.MarkerType.GIFT) {//礼品
            ImageView mIvGift = view.findViewById(R.id.iv_gift);
            if (markerInfo.giftInfo != null) {
                if (markerInfo.giftInfo.giftType == 3) {
                    mIvGift.setImageResource(R.mipmap.ic_gift_package);
                } else {
                    mIvGift.setImageResource(R.mipmap.ic_square_gift);
                }
            }
        } else if (markerInfo.markerType == Constant.MarkerType.USER) {
            CircleBorderImageView mCivAvatar = view.findViewById(R.id.civ_avatar);
            TextView mTvCount = view.findViewById(R.id.tv_count);
            ImageView mIvRole = view.findViewById(R.id.iv_role);
            AnimatorImageView mIvPrimaryAgent = view.findViewById(R.id.iv_primary_agent);

            if (drawable != null) {
                mCivAvatar.setImageDrawable(drawable);
            }
            mTvCount.setText(count + "人");
            mTvCount.setVisibility(count > 1 ? View.VISIBLE : View.GONE);

            if (markerInfo.videoSquareInfo != null) {
                if (markerInfo.videoSquareInfo.headPicType == 1) {//普通用户
                    mIvRole.setVisibility(View.GONE);
                    mIvPrimaryAgent.setVisibility(View.GONE);
                } else if (markerInfo.videoSquareInfo.headPicType == 2) {//村文建代表
                    mIvRole.setVisibility(View.VISIBLE);
                    mIvPrimaryAgent.setVisibility(View.GONE);
                    mIvRole.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
                } else if (markerInfo.videoSquareInfo.headPicType == 3) {//站长
                    mIvRole.setVisibility(View.VISIBLE);
                    mIvPrimaryAgent.setVisibility(View.GONE);
                    mIvRole.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
                } else if (markerInfo.videoSquareInfo.headPicType == 4) {//一级代理商
                    mIvRole.setVisibility(View.GONE);
                    mIvPrimaryAgent.setVisibility(View.VISIBLE);
                } else if (markerInfo.videoSquareInfo.headPicType == 5) {//店长
                    mIvRole.setVisibility(View.VISIBLE);
                    mIvPrimaryAgent.setVisibility(View.GONE);
                    mIvRole.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
                }
            }
        } else if (markerInfo.markerType == Constant.MarkerType.ME) {
            CircleBorderImageView mCivAvatar = view.findViewById(R.id.civ_avatar);
            if (markerInfo.videoSquareInfo.userId == 0){
                mCivAvatar.setImageResource(R.mipmap.tt_ic_square_mine);
            }else {
                if (drawable != null) {
                    mCivAvatar.setImageDrawable(drawable);
                }else{
                    mCivAvatar.setImageResource(R.mipmap.ic_avatar_place_holder);
                }
            }
        } else if (markerInfo.markerType == Constant.MarkerType.TOWN) {
            ImageView mIvTown = view.findViewById(R.id.iv_town);
            mIvTown.setImageResource(R.mipmap.ic_square_town_marker);
        } else if (markerInfo.markerType == Constant.MarkerType.SHOP) {
            ImageView mIvShop = view.findViewById(R.id.iv_shop);
            mIvShop.setImageResource(R.mipmap.ic_square_shop_marker);
        } else if (markerInfo.markerType == Constant.MarkerType.DISTRIBUTION_POINT) {
            inflateDistributionMarkerView(context,view,drawable,markerInfo.distributionPointInfo,infoWindowShowType);
        } else if (markerInfo.markerType == Constant.MarkerType.MINE_DISTRIBUTION_POINT) {
            inflateDistributionMarkerView(context,view,drawable,markerInfo.mineDistributionPointInfo,infoWindowShowType);
        } else if (markerInfo.markerType == Constant.MarkerType.SHOP_NEW) {
            CircleBorderImageView mCivAvatar = view.findViewById(R.id.civ_avatar);
            if (drawable != null) {
                mCivAvatar.setImageDrawable(drawable);
            }
        } else if (markerInfo.markerType == Constant.MarkerType.RABBIT) {
            ImageView mIvRabbit = view.findViewById(R.id.iv_rabbit);
            if (drawable != null) {
                mIvRabbit.setImageDrawable(drawable);
            }
        } else if (markerInfo.markerType == Constant.MarkerType.COUNTY) {
            ImageView mIvTown = view.findViewById(R.id.iv_county);
            mIvTown.setImageResource(R.mipmap.ic_square_county_marker);
        } else if (markerInfo.markerType == Constant.MarkerType.VILLAGE) {
            ImageView mIvTown = view.findViewById(R.id.iv_village);
            mIvTown.setImageResource(R.mipmap.ic_square_village_marker);
        } else if (markerInfo.markerType == Constant.MarkerType.INVITE_RABBIT) {
            ImageView mIvInviteRabbit = view.findViewById(R.id.iv_invite_rabbit);
            mIvInviteRabbit.setImageResource(R.mipmap.img_invite_rabbit_marker);
        }
        return view;
    }

    public static int loadDistributionIcon(Context context,int type,boolean isLight){
            String imgName = "tt_ic_square_distribution_" + (isLight ? type : ("1_" + type));
            int resId = context.getResources().getIdentifier(imgName, "mipmap", context.getPackageName());
            //如果没有在"mipmap"下找到imageName,将会返回0
            if (resId == 0){
                if (isLight)
                resId = R.mipmap.ic_square_distribution_point;
                else
                    resId = R.mipmap.ic_square_distribution_point_gray;
            }
            return resId;
    }

    /**
     * @param context
     * @param view
     * @param drawable
     * @param info
     * @param infoWindowShowType 1 infoWindow显示，2 infoWindow隐藏
     */
    private static void inflateDistributionMarkerView (Context context,View view, Drawable drawable,
                                                       DistributionPointInfo info,int infoWindowShowType) {
        if (context == null) return;
        if (info == null) return;

        ImageView mIvDistributionPoint = view.findViewById(R.id.iv_distribution_point);
        TextView mTvPromotion = view.findViewById(R.id.tv_promotion);

        boolean isLight = info.squareLightFlg == 1 && info.infocompleted;
        if (drawable != null) {
            mIvDistributionPoint.setImageDrawable(drawable);
        } else {
            mIvDistributionPoint.setImageResource(loadDistributionIcon(context,info.businessType,isLight));
        }

        if (isLight && info.hasDiscount == 1 && mTvPromotion != null){
            String promotionText = "";
            if (info.cutdownType == 1) {
                promotionText = String.format("%s折",new DecimalFormat("0.#").format(info.discountValue));
            } else if (info.cutdownType == 2) {
                promotionText = String.format("减%s元",new DecimalFormat("0.##").format(info.cutdownAmt));
            }
            mTvPromotion.setText(promotionText);
            if (infoWindowShowType == 1) {
                mTvPromotion.setVisibility(View.GONE);
            } else if (infoWindowShowType == 2) {
                mTvPromotion.setVisibility(View.VISIBLE);
            } else {
                mTvPromotion.setVisibility(TextUtils.isEmpty(promotionText) ? View.GONE : View.VISIBLE);
            }
        }
    }

    /**
     *
     * @param cluster
     */
    public static void loadIcon(final Context context,final HashMap<Marker, MarkIconGenerator> iconGeneratorMap, final Cluster cluster) {
        if (cluster == null) return;
        if (cluster.getIconRes() == null) return;

        MainHandler.get().runMainThread(new Runnable() {
            @Override
            public void run() {
                int iconType = cluster.getIconRes().iconType;
                MarkIconGenerator markIconGenerator = iconGeneratorMap.get(cluster.getMarker());
                if (markIconGenerator == null) return;
                //加载图片,远程 本地 资源库
                if (iconType == IconRes.TYPE_RES_ICON) {
                    Glide.with(context).load(cluster.getIconRes().iconRes).asBitmap().
                            placeholder(R.mipmap.ic_avatar_place_holder).
                            into(markIconGenerator);
                } else if (iconType == IconRes.TYPE_LOCAL_ICON) {
                    Glide.with(context).load(cluster.getIconRes().iconFile).asBitmap().
                            placeholder(R.mipmap.ic_avatar_place_holder).
                            into(markIconGenerator);
                } else if (iconType == IconRes.TYPE_REMOTE_ICON) {
                    Glide.with(context).load(cluster.getIconRes().iconRemote).asBitmap().
                            placeholder(R.mipmap.ic_avatar_place_holder).
                            override(400,400).centerCrop().
                            into(markIconGenerator);
                }
            }
        });
    }

}
