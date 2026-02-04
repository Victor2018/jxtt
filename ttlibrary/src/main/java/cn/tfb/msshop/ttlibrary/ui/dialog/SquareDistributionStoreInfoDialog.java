package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.support.constraint.Group;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.maps.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailParm;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailReq;
import cn.tfb.msshop.ttlibrary.entity.ShopProductInfo;
import cn.tfb.msshop.ttlibrary.entity.UserInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.ShopDetailPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.view.ShopDetailView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.TTChannelShopSignSuccessDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareStoreInfoDialog.java
 * Author: Victor
 * Date: 2019/10/18 15:05
 * Description: 分销网店 dialog
 * -----------------------------------------------------------------
 */
public class SquareDistributionStoreInfoDialog extends AbsBottomDialogFragment implements ShopDetailView<ShopDetailReq>,
        View.OnClickListener {
    private String TAG = "SquareDistributionStoreInfoDialog";
    private ShopDetailPresenterImpl shopDetailPresenter;

    private RoundRectImageView mCivAvatar,mIvProductPic;
    private ImageView mIvPrivateLetter;
    private TextView mTvShopName;
    private ImageView mIvInStore;
    private TextView mTvStoreAddr;
    private TextView mTvMainScope,mTvUserName,mTvUserPhone,mTvDiscounts,mTvSign,mTvExplain,mTvProductName,mTvWatchGoods;
    private ImageView mIvNavigaionStore,mIvSmartBusinessCard,mIvEdit;

    private Group mGroupExplain,mGroupProduct;
    private LinearLayout mLlDiscounts;

    private UserInfo mUserInfo;
    private DistributionPointInfo mDistributionPointInfo;
    private PUserPageInteractiveDataBean.InterestedManInfo pDataBeanInfo;
    private ShopDetailData mShopDetailData;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_distribution_store_info;
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);
        shopDetailPresenter = new ShopDetailPresenterImpl(this);

        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mIvPrivateLetter = rootView.findViewById(R.id.iv_private_letter);
        mTvShopName = rootView.findViewById(R.id.tv_shop_name);
        mIvInStore = rootView.findViewById(R.id.iv_in_store);
        mTvStoreAddr = rootView.findViewById(R.id.tv_store_addr);
        mTvMainScope = rootView.findViewById(R.id.tv_main_scope);
        mIvNavigaionStore = rootView.findViewById(R.id.iv_navigation_store);
        mIvSmartBusinessCard = rootView.findViewById(R.id.iv_smart_business_card);
        mTvUserName = rootView.findViewById(R.id.tv_user_name);
        mTvUserPhone = rootView.findViewById(R.id.tv_user_phone);
        mGroupExplain = rootView.findViewById(R.id.group_explain);
        mTvExplain = rootView.findViewById(R.id.tv_explain);
        mLlDiscounts = rootView.findViewById(R.id.ll_discounts);
        mTvDiscounts = rootView.findViewById(R.id.tv_discounts);
        mTvSign = rootView.findViewById(R.id.tv_sign);
        mGroupProduct = rootView.findViewById(R.id.group_product);
        mIvProductPic = rootView.findViewById(R.id.iv_product_img);
        mTvProductName = rootView.findViewById(R.id.tv_product_title);
        mTvWatchGoods = rootView.findViewById(R.id.tv_watch_goods);
        mIvEdit = rootView.findViewById(R.id.iv_edit);

        mIvInStore.setOnClickListener(this);
        mIvPrivateLetter.setOnClickListener(this);
        mTvStoreAddr.setOnClickListener(this);
        mIvNavigaionStore.setOnClickListener(this);
        mIvSmartBusinessCard.setOnClickListener(this);
        rootView.findViewById(R.id.iv_dial).setOnClickListener(this);
        mTvWatchGoods.setOnClickListener(this);
        mLlDiscounts.setOnClickListener(this);
        mIvEdit.setOnClickListener(this);
        mCivAvatar.setOnClickListener(this);
        initData();
    }

    private void initData () {
        if (mDistributionPointInfo != null) {
            mIvInStore.setVisibility(TextUtils.isEmpty(mDistributionPointInfo.shopId) ? View.GONE : View.VISIBLE);
            mIvEdit.setVisibility(TTConfig.hasLogin() && mDistributionPointInfo.userId == TTConfig.getUserIdInt() ? View.VISIBLE : View.GONE);
            sendShopDetailRequest(mDistributionPointInfo.shopId);
        }
        if (mShopDetailData !=null){
            mIvInStore.setVisibility(TextUtils.isEmpty(mShopDetailData.shopId+"") ? View.GONE : View.VISIBLE);
            mIvEdit.setVisibility(TTConfig.hasLogin() && mShopDetailData.userId == TTConfig.getUserIdInt() ? View.VISIBLE : View.GONE);
            sendShopDetailRequest(mShopDetailData.shopId+"");
        }
    }

    @Override
    protected void handleLayoutParams(WindowManager.LayoutParams wl) {
        super.handleLayoutParams(wl);
        wl.width = ScreenUtil.getScreenWidth();
    }

    public void setShopDetail(ShopDetailData mShopDetailData) {
        this.mShopDetailData = mShopDetailData;
    }

    private void sendShopDetailRequest (String shopId) {
        if (mContext == null) return;
        if (shopDetailPresenter == null) return;
        final ShopDetailParm parm = new ShopDetailParm();
        parm.shopId = shopId;
//        parm.shopId = "100000023";
        parm.dataType = 1;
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

    private void showShopDetail(ShopDetailReq data,String msg) {
        if (mContext == null) return;
        if (data == null){
            PromptHelper.showToast(TTConfig.getApplication(),msg);
            return;
        }
        if (data.result == null) return;

        mShopDetailData = data.result;
        mUserInfo = data.result.getUserIInfoRes;

        pDataBeanInfo = new PUserPageInteractiveDataBean.InterestedManInfo();
        pDataBeanInfo.Type = 5;
        if (mUserInfo != null)
            pDataBeanInfo.Phone = mUserInfo.mbphn;
        else
            pDataBeanInfo.Phone = mShopDetailData.businessPhoneNo;
        pDataBeanInfo.InterestedMan_Id = data.result.userId + "";

        mIvInStore.setVisibility(data.result.giftShopId > 0 ? View.VISIBLE : View.GONE);
        mTvUserName.setText(data.result.userName);
        mTvUserPhone.setText(data.result.businessPhoneNo);

        boolean isLight = data.result.squareLightFlg == 1 && !TextUtils.isEmpty(data.result.shopPhoto)
                && !TextUtils.isEmpty(data.result.licensePhoto);

        mLlDiscounts.setVisibility(isLight && data.result.hasDiscount == 1 ? View.VISIBLE : View.GONE);
        mGroupExplain.setVisibility(isLight&& data.result.hasDiscount == 1 && !TextUtils.isEmpty(data.result.discountDesc) ? View.VISIBLE : View.GONE);
        if (data.result.hasDiscount == 1 && isLight){
            //资料完整
            String discount = "";
            if (data.result.cutdownType == 1){
                DecimalFormat df = new DecimalFormat("0.#");
                discount = String.format(Locale.getDefault(),"立享%s折",df.format(data.result.discountValue));
            }else if (data.result.cutdownType == 2){
                DecimalFormat df = new DecimalFormat("0.##");
                discount = String.format(Locale.getDefault(),"立减%s元",df.format(data.result.cutdownAmt));
            }
            mTvDiscounts.setText(discount);
            int i = data.result.clockTimesToday;
            String signMsg = "打卡";
            if (i>=99){
                signMsg = signMsg+"99+";
            }else if (i>0){
                signMsg = signMsg+"+"+i;
            }
            mTvSign.setText(signMsg);

            if (!TextUtils.isEmpty(data.result.discountDesc)){
                mTvExplain.setText(data.result.discountDesc);
            }
        }


        String avatarUrl = data.result.shopPhoto;
        if (TextUtils.isEmpty(avatarUrl)) {
            avatarUrl = data.result.giftShopLogUrl;
        }
        Glide.with(mContext).load(avatarUrl).placeholder(R.mipmap.tt_img_square_distribution).diskCacheStrategy(DiskCacheStrategy.ALL).override(400,400).centerCrop().into(mCivAvatar);

        String shopName = data.result.shopName;
        if (!TextUtils.isEmpty(shopName)) {
            if (shopName.length() > 13) {
                shopName = shopName.substring(0,12) + "...";
            }
        }
        mTvShopName.setText(shopName);

        SpanUtils sp = new SpanUtils().append((TextUtils.isEmpty(data.result.province)?"":data.result.province) +(TextUtils.isEmpty(data.result.city)?"":data.result.city))
                .setForegroundColor(ContextCompat.getColor(getContext(), R.color.color_585858))
                .append(data.result.shopAddress).append(data.result.distance > 1000 ? String.format(Locale.getDefault()," (距离%d公里)", data.result.distance / 1000) : String.format(Locale.getDefault()," (距离%d米)", data.result.distance));
        mTvStoreAddr.setText(sp.create());

        mTvMainScope.setText(data.result.businessTypeDesc);

        if (data.result.products != null && data.result.products.size() > 0) {
            mGroupProduct.setVisibility(View.VISIBLE);
            mTvProductName.setText(data.result.products.get(0).productFullTitle);
            Glide.with(mContext).load(data.result.products.get(0).productMainImgUrl).placeholder(R.mipmap.ic_goods_place_holder).into(mIvProductPic);
        }
        if (data.result.getUserIInfoRes != null) {
            mIvPrivateLetter.setVisibility(View.VISIBLE);
            if (data.result.getUserIInfoRes.imType == 1) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
            } else if (data.result.getUserIInfoRes.imType == 2) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
            } else if (data.result.getUserIInfoRes.imType == 3) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
            } else if (data.result.imType == 4) {
                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
            }
            if (mShopDetailData.getUserIInfoRes.headlineHomeAddress != null) {
                mIvSmartBusinessCard.setVisibility(mShopDetailData.getUserIInfoRes.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (shopDetailPresenter != null) {
            shopDetailPresenter.detachView();
            shopDetailPresenter = null;
        }
    }

    @Override
    public void OnShopDetail(ShopDetailReq data, String msg) {
        showShopDetail(data,msg);
    }

    public void setDistributionPointInfo (DistributionPointInfo distributionPointInfo) {
        mDistributionPointInfo = distributionPointInfo;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_in_store) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            TTConfig.goShop(mContext,mShopDetailData.giftShopId + "");
        } else if (id == R.id.iv_private_letter) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(mContext);
                dismiss();
                return;
            }
            if (mUserInfo != null) {
                if (mUserInfo.imType != 1 && mUserInfo.imType != 4) {
                    PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(3);
                    TTConfig.intentImAct(mContext, mUserInfo.mbphn, mUserInfo.truename, mUserInfo.userLog);
                    bean.setInterestedMan_Info(pDataBeanInfo);
                    SensorsUtils.track(bean);
                } else if (mUserInfo.imType == 1){
                    showLoading();
                    TTConfig.addFriends(Integer.parseInt(pDataBeanInfo.InterestedMan_Id), mUserInfo.mbphn, new TTIMListener() {
                        @Override
                        public void onImResult(boolean bool, int i, String msg) {
                            dismissLoading();
                            if (bool || i == 4) {
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                ToastUtils.show(mContext,"好友申请发送成功");
                                mUserInfo.imType = 4;
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(2);
                                bean.setInterestedMan_Info(pDataBeanInfo);
                                SensorsUtils.track(bean);
                            }else if (i == 2){
                                    TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                                    dialog.show(getChildFragmentManager(), "TTAddFriendFullDialog");
                            }else{
                                ToastUtils.show(mContext,msg);
                            }
                        }
                    });
                }
            }
        } else if (id == R.id.tv_store_addr) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            SquareNavigationDialog squareNavigationDialog = new SquareNavigationDialog(mContext);
            squareNavigationDialog.setDestinationLatLng(new LatLng(mShopDetailData.latitude,mShopDetailData.longitude));
            squareNavigationDialog.setDestinationAddress(mShopDetailData.shopAddress);
            squareNavigationDialog.show();
        } else if (id == R.id.iv_navigation_store) {
            if (mShopDetailData == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            SquareNavigationDialog squareNavigationDialog = new SquareNavigationDialog(mContext);
            squareNavigationDialog.setDestinationLatLng(new LatLng(mShopDetailData.latitude,mShopDetailData.longitude));
            squareNavigationDialog.setDestinationAddress(mShopDetailData.shopAddress);
            squareNavigationDialog.show();
        } else if (id == R.id.iv_smart_business_card) {
                TTUserCardInfoDialog dialog = new TTUserCardInfoDialog();
                dialog.show(getChildFragmentManager(),mShopDetailData.userId);
        }else if (id == R.id.iv_dial){
            if (mShopDetailData!=null && !TextUtils.isEmpty(mShopDetailData.businessPhoneNo))
            TTConfig.openCallPhoneUi(getContext(),mShopDetailData.businessPhoneNo);
        }else if (id == R.id.tv_watch_goods){
            if (mShopDetailData !=null && mShopDetailData.products!=null && mShopDetailData.products.size()>0){
                ShopProductInfo info = mShopDetailData.products.get(0);
                TTConfig.openProductDetailPage(getContext(),info.productId,info.skuId,null);
            }
        } else if (id == R.id.ll_discounts){
            if (!TTConfig.hasLogin()){
                TTConfig.noUserLoginDo(getContext());
                dismiss();
                return;
            }
            channelShopSign();
        } else if (id == R.id.iv_edit || id == R.id.civ_avatar) {
            if (TTConfig.hasLogin() && mShopDetailData.userId == TTConfig.getUserIdInt()) {
                String url1 = TTConfig.netType.getType() == TTConstant.NetType.RELEASE.getType() ? TTConstant.TT_CHANNEL_SHOP_UPDATE_RELEASE : TTConstant.TT_CHANNEL_SHOP_UPDATE_DEBUG;
                String encodeUrl = TTConfig.encryptUserInfoIntoURL(getContext(), url1);
                TTConfig.openWebView(getContext(), encodeUrl);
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



    private void channelShopSign(){
        Map map = new HashMap();
        map.put("type",1);
        map.put("contentType",301);
        map.put("username",mShopDetailData.userName);
        map.put("userId",TTConfig.getUserId());
        map.put("srcName",TTConfig.userAccount.getNickName());
        map.put("shopId",mShopDetailData.shopId);
        NetWorkRequest.channelShopSign(getContext(),map , new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                mShopDetailData.clockTimesToday++;
                int i = mShopDetailData.clockTimesToday;
                String msg = "打卡";
                if (i>=99){
                    msg = msg+"99+";
                }else{
                    msg = msg+"+"+i;
                }
                mTvSign.setText(msg);
                showChannelShopSignSuccessDialog();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void showChannelShopSignSuccessDialog(){
        if (mShopDetailData!=null ) {
            TTChannelShopSignSuccessDialog dialog = new TTChannelShopSignSuccessDialog();
            dialog.setShopDetailData(mShopDetailData);
            dialog.show(getChildFragmentManager(),"TTChannelShopSignSuccessDialog");
        }
    }
}
