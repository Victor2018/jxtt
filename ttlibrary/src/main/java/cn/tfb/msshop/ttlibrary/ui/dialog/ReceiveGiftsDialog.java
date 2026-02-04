package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.app.FragmentManager;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import javax.crypto.spec.SecretKeySpec;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTBindPhoneStatusListener;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.ui.DailyTaskActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity;
import cn.tfb.msshop.ttlibrary.util.AESCryptUtil;
import cn.tfb.msshop.ttlibrary.util.AESUtils;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftReceiveDataBean;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteSuccessTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 领取礼品dialog
 * -----------------------------------------------------------------
 */

public class ReceiveGiftsDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvMessage;
    private CircleBorderImageView mCivAvatar;
    private RoundRectImageView mRrIvProductImg;
    private TextView mTvReceiveGifts;
    private GiftInfo mGiftInfo;
    private boolean isSquareVideo;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_receive_gifts;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initData();
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = (int) (DeviceUtils.getDisplayMetrics(mContext).widthPixels * 0.85);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvMessage = rootView.findViewById(R.id.tv_message);
        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mRrIvProductImg = rootView.findViewById(R.id.iv_product_img);
        mTvReceiveGifts = rootView.findViewById(R.id.tv_receive_gifts);

        mIvClose.setOnClickListener(this);
        mTvReceiveGifts.setOnClickListener(this);

    }

    private void initData () {
        if (mGiftInfo != null) {
            String nickName = mGiftInfo.nickName;
           /* if (!TextUtils.isEmpty(nickName)) {
                if (nickName.length() > 10) {
                    nickName = nickName.substring(0,10) + "...";
                }
            }*/
//           String message = mGiftInfo.isSquareVideo ? getString(R.string.find) : getString(R.string.get_gift);
//           String lable = mGiftInfo.isSquareVideo ? getString(R.string.put_gift) : getString(R.string.get_gift_lable);

//           mTvMessage.setText(message + nickName);
           mTvMessage.setText(mGiftInfo.adSlogan);
           Glide.with(mContext).load(mGiftInfo.adLogoUrl).error(R.mipmap.ic_avatar_place_holder).into(mCivAvatar);
           Glide.with(mContext).load(mGiftInfo.giftPicUrl).error(R.mipmap.ic_goods_place_holder).into(mRrIvProductImg);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_receive_gifts) {
            if (mGiftInfo == null) {
                ToastUtils.show(mContext,R.string.data_error);
                return;
            }
            if (TextUtils.isEmpty(mGiftInfo.giftUrl)) {
                ToastUtils.show(mContext,"领取地址为空！");
                return;
            }

            TTConfig.isBindPhone(getContext(), new TTBindPhoneStatusListener() {
                @Override
                public void onResult(boolean isBind) {
                    if (isBind){
                        receive();
                    }
                }
            });
        }
    }

    private void receive(){
        String baseUrl = AESCryptUtil.aesDecryptByBytes(mGiftInfo.giftUrl);
        String url = TTConfig.encryptUserInfoIntoURL(mContext,baseUrl);
        if (!TextUtils.isEmpty(url) && !"".equals(url)){
            TTConfig.openWebView(mContext,url);
            pushReceiveGift();
        }else{
            Log.e("giftError","地址为空");
            PromptHelper.showToast(mContext, "领取地址错误");
        }
        dismiss();
    }

    private void pushReceiveGift(){
        PGiftReceiveDataBean<PGiftReceiveDataBean.PGiftReceiBean> bean = new PGiftReceiveDataBean<>(2,mGiftInfo,new PGiftReceiveDataBean.PGiftReceiBean(0));
        SensorsUtils.track(bean);
    }

    public void setGiftInfo (GiftInfo info) {
        mGiftInfo = info;
    }

}
