package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.Manifest;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v7.widget.CardView;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mvp.base.util.UmengEventUtils;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.ImageUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.QrCodeUtil;
import cn.tfb.msshop.ttlibrary.util.ShotUtil;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareShareDataBean;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 广场分享图片dialog
 * -----------------------------------------------------------------
 */

public class SquareShareImageDialog extends AbsBottomDialog implements View.OnClickListener {
    private String TAG = "SquareShareImageDialog";
    private FragmentActivity mActivity;
    private TextView mTvPeopleCount;
    private ImageView mIvclose,mIvShareImg,mIvDownAppQr;
    private CardView mCvImg;
    private TextView mTvShareWxFriends,mTvShareWx,mTvShareQQ,mTvSaveLocal;

    private Bitmap bitmap;
    private TopicShareInfoEntity mTopicShareInfoEntity;
    private String peopleCountTxt;
    private int defaultPicRes;
    private boolean showLiftTab;

    public SquareShareImageDialog(FragmentActivity activity) {
        super(activity);
        mActivity = activity;
        defaultPicRes = R.mipmap.tt_img_share_logo;
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_share_image;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
        initData();
    }

    private void initialize () {
        mIvclose = findViewById(R.id.iv_close);
        mTvPeopleCount = findViewById(R.id.tv_people_count);
        mIvShareImg = findViewById(R.id.iv_share_img);
        mIvDownAppQr = findViewById(R.id.iv_down_app_qr);
        mCvImg = findViewById(R.id.cv_card);
        mTvShareWxFriends = findViewById(R.id.tv_share_wx_friends);
        mTvShareWx = findViewById(R.id.tv_share_wx);
        mTvShareQQ = findViewById(R.id.tv_share_qq);
        mTvSaveLocal = findViewById(R.id.tv_save_local);

        mIvclose.setOnClickListener(this);
        mTvShareWxFriends.setOnClickListener(this);
        mTvShareWx.setOnClickListener(this);
        mTvShareQQ.setOnClickListener(this);
        mTvSaveLocal.setOnClickListener(this);

        if (bitmap != null) {
            mIvShareImg.setImageBitmap(bitmap);
        }

        mTvPeopleCount.setText(peopleCountTxt);

        if (!TextUtils.isEmpty(peopleCountTxt)) {
            mTvPeopleCount.setBackgroundResource(R.drawable.bg_square_share_dlg_people_count);
        } else {
            mTvPeopleCount.setBackground(null);
        }

    }

    private void initData () {
        shareAction(1);
    }

    @Override
    public void dismiss() {
        super.dismiss();
        Loger.e(TAG,"dismiss()......");
    }

    @Override
    public void onDestroy() {
        Loger.e(TAG,"onDestroy()......");
        if (bitmap != null) {
            bitmap.recycle();
            bitmap = null;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_share_wx_friends) {
            if (mTopicShareInfoEntity == null) return;
            String filePath = ShotUtil.viewShot(mContext,mCvImg);
            mTopicShareInfoEntity.setShareUrl(filePath);
            shareImage2Wx(mTopicShareInfoEntity,false);
        } else if (id == R.id.tv_share_wx) {
            if (mTopicShareInfoEntity == null) return;
            String filePath = ShotUtil.viewShot(mContext,mCvImg);
            mTopicShareInfoEntity.setShareUrl(filePath);
            shareImage2Wx(mTopicShareInfoEntity,true);
        } else if (id == R.id.tv_share_qq) {
            if (mTopicShareInfoEntity == null) return;
            String filePath = ShotUtil.viewShot(mContext,mCvImg);
            mTopicShareInfoEntity.setShareUrl(filePath);
            shareQQImage(mTopicShareInfoEntity);
        } else if (id == R.id.tv_save_local) {
            shotView(true);
        }
    }

    public void setBitmap (Bitmap bm) {
        this.bitmap = bm;
    }

    private void shotView (boolean showShotState) {
        String filePath = ShotUtil.viewShot(mContext,mCvImg);
        if (showShotState) {
            ToastUtils.show(mContext, !TextUtils.isEmpty(filePath) ? "保存成功！" : "保存失败！");
        }
        PSquareShareDataBean dataBean = new PSquareShareDataBean(4);
        SensorsUtils.track(dataBean);
    }

    /**
     * 获取通用分享数据
     * @param shareAction 0 分享微信好友 1 qq分享 2朋友圈分享
     */
    private void shareAction (final int shareAction) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("type", 10);
        params.put("state", shareAction);//默认微信分享，1其他分享

        NetWorkRequest.getCommonShare(mContext, params, new IResponseListener<TopicShareInfoEntity>() {
            @Override
            public void onSuccess(TopicShareInfoEntity entity) {
                mTopicShareInfoEntity = entity;
                if (entity == null) {
                    Log.e(getClass().getSimpleName(),"entity == null");
                    return;
                }
                mIvDownAppQr.setImageBitmap(QrCodeUtil.createBitmap(mTopicShareInfoEntity.getShareUrl(),400,400,
                        ImageUtil.getBitmapFormResources(mContext,R.mipmap.tt_img_share_logo)));
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (mContext == null) return;
                ToastUtils.show(mContext, retMsg);
            }
        });
    }

    /**
     * 分享图片到微信
     * @param entity
     * @param isWx   是否是分享好友 否則就是朋友圈
     */
    private void shareImage2Wx(TopicShareInfoEntity entity, boolean isWx) {
        if (entity == null) return;
        if (isWx) {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareImage2WeChat(getContext(), entity.getShareName(),entity.getShareUrl(), isWx);
        } else {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            TTShareUtil.shareImage2WeChat(getContext(), entity.getShareName(),entity.getShareUrl(), isWx);
        }
        dismiss();
    }

    private void shareQQImage(final TopicShareInfoEntity info) {
        if (info == null) return;
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareImageToQQ(mActivity,info.getShareUrl());
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        dismiss();
    }

    public void setPepoleCount (String peopleCountTxt) {
        this.peopleCountTxt = peopleCountTxt;
    }

    /**
     * @param entity
     * @param isWx   是否是分享好友 否則就是朋友圈
     */
    private void shareWx(TopicShareInfoEntity entity, boolean isWx) {
        if (entity == null) {
            Loger.e(TAG,"shareWx()-entity == null");
            return;
        }

        if (isWx) {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(mActivity, true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
        } else {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            String title = entity.getShareName();
            TTShareUtil.shareToWeChat(mActivity, false, title, entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
        }
        dismiss();
    }

    private void shareQQ(final TopicShareInfoEntity entity) {
        if (entity == null) return;
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareToQQ(mActivity, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), defaultPicRes);
                    }

                    @Override
                    public void onDenied() {
                        ToastUtils.show(mActivity, "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        dismiss();
    }

    public void setShowLiftTab (boolean showLiftTab){
        this.showLiftTab = showLiftTab;
    }
}
