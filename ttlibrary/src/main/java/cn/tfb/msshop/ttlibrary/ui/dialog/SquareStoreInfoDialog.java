package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.maps.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.CouponAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.CountyInfo;
import cn.tfb.msshop.ttlibrary.entity.CouponInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailParm;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailReq;
import cn.tfb.msshop.ttlibrary.entity.ShopInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopLableInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopLableParm;
import cn.tfb.msshop.ttlibrary.entity.ShopLableReq;
import cn.tfb.msshop.ttlibrary.entity.ShopNewInfo;
import cn.tfb.msshop.ttlibrary.entity.TTReceiveCouponBean;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.ShopDetailPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.ShopLablePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.view.ShopDetailView;
import cn.tfb.msshop.ttlibrary.view.ShopLableView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.FlowLayout;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareStoreInfoDialog.java
 * Author: Victor
 * Date: 2019/10/18 15:05
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareStoreInfoDialog extends AbsBottomDialogFragment implements ShopLableView<ShopLableReq>,
        ShopDetailView<ShopDetailReq>, View.OnClickListener, BaseQuickAdapter.OnItemClickListener {
    private FlowLayout mFlLable;
    private RoundRectImageView mCivAvatar;
    private ImageView mIvPrivateLetter;
    private TextView mTvShopName;
    private ImageView mIvInStore;
    private TextView mTvStoreAddr;
    private RoundRectImageView mIvProductImg;
    private TextView mTvProductTitle;
    private TextView mTvWatchGoods;
    private RelativeLayout mRlProduct;
    private TextView mTvNoProduct;
    private ImageView mIvNavigaionStore, mIvSmartBusinessCard;
    private RecyclerView recyclerViewCoupon;
    private TextView tvShopkeeper;
    private TextView tvShopkeeperPhone;
    private ImageView ivDial,mIvCouponLabel;

    private ShopDetailData mShopDetailData;

    private String shopId;

    private ShopLablePresenterImpl shopLablePresenter;
    private ShopDetailPresenterImpl shopDetailPresenter;
    private CouponAdapter couponAdapter;

    private PUserPageInteractiveDataBean.InterestedManInfo pDataBeanInfo;


    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_store_info;
    }

    @Override
    protected void handleLayoutParams(WindowManager.LayoutParams wl) {
        super.handleLayoutParams(wl);
        wl.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);
        initialize(rootView);
        initData();
    }

    private void initialize(View rootView) {
        shopLablePresenter = new ShopLablePresenterImpl(this);
        shopDetailPresenter = new ShopDetailPresenterImpl(this);

        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mIvPrivateLetter = rootView.findViewById(R.id.iv_private_letter);
        mTvShopName = rootView.findViewById(R.id.tv_shop_name);
        mIvInStore = rootView.findViewById(R.id.iv_in_store);
        mTvStoreAddr = rootView.findViewById(R.id.tv_store_addr);
        mIvProductImg = rootView.findViewById(R.id.iv_product_img);
        mTvProductTitle = rootView.findViewById(R.id.tv_product_title);
        mTvWatchGoods = rootView.findViewById(R.id.tv_watch_goodls);
        mRlProduct = rootView.findViewById(R.id.rl_product);
        mTvNoProduct = rootView.findViewById(R.id.tv_no_product);
        mIvNavigaionStore = rootView.findViewById(R.id.iv_navigation_store);
        mIvSmartBusinessCard = rootView.findViewById(R.id.iv_smart_business_card);

        mFlLable = rootView.findViewById(R.id.fl_lable);
        recyclerViewCoupon = rootView.findViewById(R.id.recyclerView_coupon);
        tvShopkeeper = rootView.findViewById(R.id.tv_shopkeeper);
        tvShopkeeperPhone = rootView.findViewById(R.id.tv_shopkeeperPhone);
        ivDial = rootView.findViewById(R.id.iv_dial);
        mIvCouponLabel = rootView.findViewById(R.id.iv_coupon_label);

        ivDial.setOnClickListener(this);
        mIvInStore.setOnClickListener(this);
        mIvPrivateLetter.setOnClickListener(this);
        mRlProduct.setOnClickListener(this);
        mTvStoreAddr.setOnClickListener(this);
        mIvNavigaionStore.setOnClickListener(this);
        mTvWatchGoods.setOnClickListener(this);
        mIvSmartBusinessCard.setOnClickListener(this);

    }

    private void initData() {
        if (!TextUtils.isEmpty(shopId)) {
            sendShopDetailRequest(shopId);
        }

        if (mShopDetailData != null) {
            showShopDetailData();
            sendShopDetailRequest(mShopDetailData.shopId + "");
        }
    }

    private void sendShopLableRequest(int shopId) {
        if (mContext == null) return;
        if (shopLablePresenter == null) return;
        ShopLableParm parm = new ShopLableParm();
        parm.shopId = shopId;
        shopLablePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SHOP_LABLE_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    private void showShopLable(ShopLableReq data, String msg) {
        if (mContext == null) return;
        if (data == null) return;
        if (data.result == null) return;
        if (data.result.size() == 0) return;

        mFlLable.setVisibility(View.VISIBLE);
        for (ShopLableInfo lableInfo : data.result) {
            mFlLable.removeAllViews();
            TextView mTvLable = (TextView) LayoutInflater.from(mContext).inflate(R.layout.square_store_info_dlg_lable_cell, null);
            mTvLable.setText(lableInfo.lableName);
            mFlLable.addView(mTvLable);
        }
    }

    private void sendShopDetailRequest(String shopId) {
        if (mContext == null) return;
        if (shopDetailPresenter == null) return;
        final ShopDetailParm parm = new ShopDetailParm();
        parm.shopId = shopId;
        parm.dataType = 2;
        parm.userId = TTConfig.getUserIdInt();
        parm.loginToken = TTConfig.getUserLoginToken();

        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();
        if (aMapLocation != null) {
            parm.longitude = aMapLocation.getLongitude();
            parm.latitude = aMapLocation.getLatitude();
            shopDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SHOP_DETAIL_URL),
                    WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
        } else {
            LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                @Override
                public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                    if (aMapLocation != null) {
                        parm.longitude = aMapLocation.getLongitude();
                        parm.latitude = aMapLocation.getLatitude();
                        shopDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SHOP_DETAIL_URL),
                                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
                    }
                }

                @Override
                public void onLocationDisable(boolean hasHistory) {

                }
            });
        }
    }

    private void showShopDetail(ShopDetailReq data, String msg) {
        if (mContext == null) return;
        if (data == null){
            PromptHelper.showToast(TTConfig.getApplication(),msg);
            return;
        }
        if (data.result == null){
            PromptHelper.showToast(TTConfig.getApplication(),msg);
            return;
        }
        mShopDetailData = data.result;
        showShopDetailData();

    }

    private void showShopDetailData() {
        if (mShopDetailData == null) {
            Loger.e(TAG, "mShopDetailData == null");
            return;
        }
        couponAdapter = new CouponAdapter();
        RvUtils.with(getActivity()).gridLayout(3).adapter(couponAdapter).into(recyclerViewCoupon);
        if (mShopDetailData.coupons != null) {
            recyclerViewCoupon.setVisibility(View.VISIBLE);
            couponAdapter.setNewData(mShopDetailData.coupons);
        }
        tvShopkeeper.setText(mShopDetailData.userName);
        tvShopkeeperPhone.setText(mShopDetailData.businessPhoneNo);
        //加载标签数据
        mFlLable.removeAllViews();
        if (mShopDetailData.labels != null && mShopDetailData.labels.size() > 0) {
            mFlLable.setVisibility(View.VISIBLE);
            for (ShopLableInfo lableInfo : mShopDetailData.labels) {
                if (lableInfo.lableName.equals("优惠券"))  mIvCouponLabel.setVisibility(View.VISIBLE);
                TextView mTvLable = (TextView) LayoutInflater.from(mContext).inflate(R.layout.square_store_info_dlg_lable_cell, null);
                mTvLable.setText(lableInfo.lableName);
                mFlLable.addView(mTvLable);
            }
        }

        String avatarUrl = mShopDetailData.shopLogUrl;
        if (TextUtils.isEmpty(avatarUrl)) {
            avatarUrl = mShopDetailData.giftShopLogUrl;
        }
        Glide.with(mContext).load(avatarUrl).placeholder(R.mipmap.ic_avatar_place_holder).diskCacheStrategy(DiskCacheStrategy.ALL).override(400,400).centerCrop().into(mCivAvatar);

        mIvInStore.setVisibility(mShopDetailData.giftShopId == 0 ? View.GONE : View.VISIBLE);
        if (mShopDetailData.getUserIInfoRes != null) {

            if (mShopDetailData.getUserIInfoRes.imType == 1) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
            } else if (mShopDetailData.getUserIInfoRes.imType == 2) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
            } else if (mShopDetailData.getUserIInfoRes.imType == 3) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
            } else if (mShopDetailData.imType == 4) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
            }

            if (mShopDetailData.getUserIInfoRes.headlineHomeAddress != null) {
                mIvSmartBusinessCard.setVisibility(mShopDetailData.getUserIInfoRes.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
            }
        }
        mIvPrivateLetter.setVisibility(mShopDetailData.userId == TTConfig.getUserIdInt() ? View.GONE : View.VISIBLE);

        String shopName = mShopDetailData.shopName;
        if (!TextUtils.isEmpty(shopName)) {
            if (shopName.length() > 13) {
                shopName = shopName.substring(0, 12) + "...";
            }
        }
        mTvShopName.setText(shopName);
        if (!TextUtils.isEmpty(mShopDetailData.shopAddress)) {
            mShopDetailData.shopAddress = mShopDetailData.shopAddress.replace(TextUtils.isEmpty(mShopDetailData.province) ? "" : mShopDetailData.province, "");
            mShopDetailData.shopAddress = mShopDetailData.shopAddress.replace(TextUtils.isEmpty(mShopDetailData.city) ? "" : mShopDetailData.city, "");
        }

        SpanUtils sp = new SpanUtils().append((TextUtils.isEmpty(mShopDetailData.province) ? "" : mShopDetailData.province) + (TextUtils.isEmpty(mShopDetailData.city) ? "" : mShopDetailData.city))
                .setForegroundColor(ContextCompat.getColor(getContext(), R.color.color_585858))
                .append(mShopDetailData.shopAddress).append(mShopDetailData.distance > 1000 ? String.format(Locale.getDefault(), " (距离%d公里)", mShopDetailData.distance / 1000) : String.format(Locale.getDefault(), " (距离%d米)", mShopDetailData.distance));
        mTvStoreAddr.setText(sp.create());
        if (mShopDetailData.products != null && mShopDetailData.products.size() > 0) {
            mRlProduct.setVisibility(View.VISIBLE);
            mTvNoProduct.setVisibility(View.GONE);
//            mTvPrice.setText("¥" + data.result.products.get(0).sellPrice);
            mTvProductTitle.setText(mShopDetailData.products.get(0).productFullTitle);
            Glide.with(mContext).load(mShopDetailData.products.get(0).productMainImgUrl).placeholder(R.mipmap.ic_goods_place_holder).into(mIvProductImg);
        } else {
            mRlProduct.setVisibility(View.GONE);
            mTvNoProduct.setVisibility(View.VISIBLE);
        }
        couponAdapter.setOnItemClickListener(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (shopLablePresenter != null) {
            shopLablePresenter.detachView();
            shopLablePresenter = null;
        }
        if (shopDetailPresenter != null) {
            shopDetailPresenter.detachView();
            shopDetailPresenter = null;
        }
    }

    public void setShopId (String shopId) {
        this.shopId = shopId;
    }

    public void setShopDetailData(ShopDetailData shopDetailData) {
        mShopDetailData = shopDetailData;
    }

    @Override
    public void OnShopLable(ShopLableReq data, String msg) {
        showShopLable(data, msg);
    }

    @Override
    public void OnShopDetail(ShopDetailReq data, String msg) {
        showShopDetail(data, msg);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_in_store) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext, R.string.data_error);
                return;
            }
            TTConfig.goShop(mContext, mShopDetailData.giftShopId + "");
        } else if (id == R.id.iv_private_letter) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(mContext);
                dismiss();
                return;
            }
            if (mShopDetailData != null) {
                pDataBeanInfo = new PUserPageInteractiveDataBean.InterestedManInfo();
                pDataBeanInfo.Type = 5;
                if (mShopDetailData.getUserIInfoRes != null) {
                    pDataBeanInfo.Phone = mShopDetailData.getUserIInfoRes.mbphn;
                }
                pDataBeanInfo.setLocation(mShopDetailData.latitude + "", mShopDetailData.longitude + "");
                pDataBeanInfo.InterestedMan_Id = mShopDetailData.userId + "";

                if (mShopDetailData.getUserIInfoRes != null) {
                    if (mShopDetailData.getUserIInfoRes.imType != 1 && mShopDetailData.getUserIInfoRes.imType != 4) {
                        TTConfig.intentImAct(mContext, mShopDetailData.getUserIInfoRes.mbphn,
                                mShopDetailData.getUserIInfoRes.truename, mShopDetailData.getUserIInfoRes.userLog);
                        PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(3);
                        bean.setInterestedMan_Info(pDataBeanInfo);
                        SensorsUtils.track(bean);
                    } else if (mShopDetailData.getUserIInfoRes.imType == 1) {
                        showLoading();
                        TTConfig.addFriends(mShopDetailData.userId, mShopDetailData.getUserIInfoRes.mbphn, new TTIMListener() {
                            @Override
                            public void onImResult(boolean bool, int i, String msg) {
                                dismissLoading();
                                if (bool || i == 4) {
                                    mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                    ToastUtils.show(mContext, "好友申请发送成功");
                                    mShopDetailData.getUserIInfoRes.imType = 4;
                                    mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                    PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(2);
                                    bean.setInterestedMan_Info(pDataBeanInfo);
                                    SensorsUtils.track(bean);
                                } else if (i == 2) {
                                    if (getActivity() instanceof FragmentActivity) {
                                        TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                                        dialog.show(((FragmentActivity) getActivity()).getSupportFragmentManager(), "TTAddFriendFullDialog");
                                    }
                                } else {
                                    ToastUtils.show(mContext, msg);
                                }
                            }
                        });
                    }
                }
            }
        } else if (id == R.id.rl_product) {
            if (mShopDetailData != null) {
                if (mShopDetailData.products != null && mShopDetailData.products.size() > 0) {
                    TTConfig.openProductDetailPage(mContext, mShopDetailData.products.get(0).productId, mShopDetailData.products.get(0).skuId, null);
                }
            }
        } else if (id == R.id.tv_store_addr) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext, R.string.data_error);
                return;
            }
            SquareNavigationDialog squareNavigationDialog = new SquareNavigationDialog(mContext);
            squareNavigationDialog.setDestinationLatLng(new LatLng(mShopDetailData.latitude, mShopDetailData.longitude));
            squareNavigationDialog.setDestinationAddress(mShopDetailData.shopAddress);
            squareNavigationDialog.show();
        } else if (id == R.id.iv_navigation_store) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext, R.string.data_error);
                return;
            }
            SquareNavigationDialog squareNavigationDialog = new SquareNavigationDialog(mContext);
            squareNavigationDialog.setDestinationLatLng(new LatLng(mShopDetailData.latitude, mShopDetailData.longitude));
            squareNavigationDialog.setDestinationAddress(mShopDetailData.shopAddress);
            squareNavigationDialog.show();
        } else if (id == R.id.tv_watch_goodls) {
            if (mShopDetailData != null) {
                if (mShopDetailData.products != null && mShopDetailData.products.size() > 0) {
                    TTConfig.openProductDetailPage(mContext, mShopDetailData.products.get(0).productId, mShopDetailData.products.get(0).skuId, null);
                }
            }
        } else if (id == R.id.iv_smart_business_card) {
            if (mShopDetailData != null) {
                TTUserCardInfoDialog dialog = new TTUserCardInfoDialog();
                dialog.show(getChildFragmentManager(), mShopDetailData.userId);
            }
        } else if (id == R.id.iv_dial) {
            if (mShopDetailData != null) {
                TTConfig.openCallPhoneUi(getContext(),mShopDetailData.businessPhoneNo);
            }
        }
    }


    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }



    @Override
    public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
        CouponInfo couponInfo = couponAdapter.getData().get(position);
        if (couponInfo.isSuccess) {
            TTConfig.openCouponProductList(TTConfig.getApplication(), couponInfo.couponNo);
        } else {
            if (!TTConfig.hasLogin()){
                TTConfig.noUserLoginDo(TTConfig.getApplication());
                return;
            }
            Map map = new HashMap();
            map.put("channel", 1);//领取渠道：1-app；2-h5
            map.put("isShopIndex", 0);//是否是店铺首页的领取 1-是店铺首页；0-不是店铺首页(这次请传0)
            map.put("userId", TTConfig.getUserId());
            map.put("couponNo", couponInfo.couponNo);//优惠券编号
            NetWorkRequest.getShopReceiveCoupon(getContext(), map, position, new IdResponseListener<TTReceiveCouponBean>() {
                @Override
                public void onSuccess(TTReceiveCouponBean bean, int position) {
                    if (bean == null){
                        PromptHelper.showToast(TTConfig.getApplication(), "领取失败");
                        return;
                    }
                    if (bean.receiveResult){//成功
                        PromptHelper.showToast(TTConfig.getApplication(), "领取成功");
                        if (couponAdapter!=null) {
                            couponAdapter.getData().get(position).isSuccess = true;
                            couponAdapter.notifyItemChanged(position);
                        }
                    }else{
                        if (!TextUtils.isEmpty(bean.receiveFailMsg)) {
                            PromptHelper.showToast(TTConfig.getApplication(), bean.receiveFailMsg);
                        }else{
                            PromptHelper.showToast(TTConfig.getApplication(), "领取失败");
                        }
                    }
                }

                @Override
                public void onFail(String retMsg, String retCode, int position) {
                        PromptHelper.showToast(TTConfig.getApplication(), "领取失败");
                }
            });
        }
    }
}
