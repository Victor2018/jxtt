package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.SquareIconConfigBean;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInRecordingAct;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.util.AppUtil;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 广场更多菜单dialog
 * -----------------------------------------------------------------
 */

public class SquareMoreDialog extends AbsCommonDialog implements View.OnClickListener,
        CompoundButton.OnCheckedChangeListener {

    public static final int MAP_ALL_MODE = 0;
    public static final int MAP_USER_MODE = 1;
    public static final int MAP_SHOP_MODE = 2;
    private TextView mTvInviteFriends,mTvArrivalRecord,mTvCoupon;
    private RadioButton mRbAll,mRbUser,mRbShop;
    private OnMapModeListener mOnMapModeListener;
    private int mapMode = MAP_ALL_MODE;


    public SquareMoreDialog(Context context) {
        super(context);
        mapMode = SharePreferencesUtil.getInt(context, Constant.SQUARE_MAP_MODE_KEY,MAP_ALL_MODE);
    }

    @Override
    protected int bindContentView() {
        return R.layout.square_more_menu;
    }

    @Override
    protected void handleWindow(Window window) {
        //底部弹出
        window.setGravity(Gravity.TOP | Gravity.RIGHT);

        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL);
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 7 / 10;
        wlp.height = DeviceUtils.getDisplayMetrics(mContext).heightPixels;
        wlp.windowAnimations = R.style.RightDialogAnimShow;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
        initData();
    }

    private void initialize () {
        mTvInviteFriends = findViewById(R.id.tv_invite_friends);
        mTvArrivalRecord = findViewById(R.id.tv_arrival_record);
        mTvCoupon = findViewById(R.id.tv_coupon);
        mRbAll = findViewById(R.id.rb_all);
        mRbUser = findViewById(R.id.rb_user);
        mRbShop = findViewById(R.id.rb_shop);

        mTvInviteFriends.setOnClickListener(this);
        mTvArrivalRecord.setOnClickListener(this);
        mTvCoupon.setOnClickListener(this);
        mRbAll.setOnCheckedChangeListener(this);
        mRbUser.setOnCheckedChangeListener(this);
        mRbShop.setOnCheckedChangeListener(this);

    }

    private void initData () {
        mRbAll.setChecked(mapMode == 0);
        mRbUser.setChecked(mapMode == 1);
        mRbShop.setChecked(mapMode == 2);

        getSquareImageConfig();
    }

    public void getSquareImageConfig(){
        NetWorkRequest.getSquareImageConfig(mContext, null, new IResponseListener<SquareConfigEntity>() {
            @Override
            public void onSuccess(SquareConfigEntity entity) {
                if (entity != null){
                    if (entity.iconConfig != null) {
                        for (SquareIconConfigBean bean : entity.iconConfig) {
                            if (bean.name.contains("优惠券")) {
                                mTvCoupon.setVisibility("1".equals(bean.isShow) ? View.VISIBLE : View.GONE);
                                /*if ("1".equals(bean.isShow)) {
                                    Glide.with(getContext()).load(bean.imgUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(mIvCoupon);
                                }*/
                            }
                        }
                    }

                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {

            }
        });
    }


    @Override
    public void onDestroy() {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_invite_friends) {
            TTInviteFriendsActivity.gotoInviteFriendsAct(AppUtil.findActivity(mContext), 0);
            dismiss();
        } else if (id == R.id.tv_arrival_record) {
            ShopCheckInRecordingAct.start(mContext);
            dismiss();
        } else if (id == R.id.tv_coupon) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            TTConfig.openGetCoupon(getContext());
            dismiss();
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (isChecked) {
            int id = buttonView.getId();
            if (id == R.id.rb_all) {
                SharePreferencesUtil.putInt(mContext,Constant.SQUARE_MAP_MODE_KEY,MAP_ALL_MODE);
                if (mOnMapModeListener != null) {
                    mOnMapModeListener.OnOnMapMode(MAP_ALL_MODE);
                }
            } else if (id == R.id.rb_user) {
                SharePreferencesUtil.putInt(mContext,Constant.SQUARE_MAP_MODE_KEY,MAP_USER_MODE);
                if (mOnMapModeListener != null) {
                    mOnMapModeListener.OnOnMapMode(MAP_USER_MODE);
                }
            } else if (id == R.id.rb_shop) {
                SharePreferencesUtil.putInt(mContext,Constant.SQUARE_MAP_MODE_KEY,MAP_SHOP_MODE);
                if (mOnMapModeListener != null) {
                    mOnMapModeListener.OnOnMapMode(MAP_SHOP_MODE);
                }
            }
            dismiss();
        }
    }

    public void setOnMapModeListener (OnMapModeListener listener) {
        mOnMapModeListener = listener;
    }

    public interface OnMapModeListener {
        void OnOnMapMode(int mapMode);
    }

}
