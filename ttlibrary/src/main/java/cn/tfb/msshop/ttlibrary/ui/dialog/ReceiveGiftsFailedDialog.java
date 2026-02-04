package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.ResUtils;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.TTShareDialog;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteSuccessTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 领取礼品失败dialog
 * -----------------------------------------------------------------
 */

public class ReceiveGiftsFailedDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvTitle;
    private TextView mTvReceiveTip;
//    private TextView mTvNickName;
    private CircleBorderImageView mCivAvatar;
    private RoundRectImageView mIvProductImg;
    private TextView mTvAdSlogan;
    private TextView mTvShare;

    private String title;
    private String message;
    private GiftInfo giftInfo;

    private TopicShareDialog mTopicShareDialog;

    private boolean shareVideo;
    private int videoId;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_receive_gifts_failed;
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

        mTopicShareDialog = new TopicShareDialog();
        if (giftInfo!=null) {
            mTopicShareDialog.setGiftInfo(giftInfo);
        }
        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvTitle = rootView.findViewById(R.id.tv_title);
        mTvReceiveTip = rootView.findViewById(R.id.tv_receive_tip);
//        mTvNickName = rootView.findViewById(R.id.tv_nickname);
        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mIvProductImg = rootView.findViewById(R.id.iv_product_img);
        mTvAdSlogan = rootView.findViewById(R.id.tv_ad_slogan);
        mTvShare = rootView.findViewById(R.id.tv_share);

        mIvClose.setOnClickListener(this);
        mTvShare.setOnClickListener(this);
    }

    private void initData () {
        if (!TextUtils.isEmpty(title)) {
            mTvTitle.setText(title);
        }
        mTvReceiveTip.setVisibility(shareVideo ? View.GONE : View.VISIBLE);
        if (giftInfo != null) {
//            setSpannable(mTvNickName,giftInfo.nickName);
            mTvAdSlogan.setText(giftInfo.adSlogan);
            Glide.with(mContext).load(giftInfo.adLogoUrl).placeholder(R.mipmap.ic_avatar_place_holder).into(mCivAvatar);
            Glide.with(mContext).load(giftInfo.giftPicUrl).placeholder(R.mipmap.ic_goods_place_holder).into(mIvProductImg);
        }
    }

    private void setSpannable(TextView textView, String nickname) {
        if (TextUtils.isEmpty(nickname)) {
            return;
        }
        if (nickname.length() > 12) {
            nickname = nickname.substring(0,12) + "...";
        }

        String title = nickname + "的礼包";
        SpannableString spannableString = new SpannableString(title);
        int index = 0;
        while (index != -1) {
            index = title.indexOf(nickname, index);
            if (index == -1)
                break;
            spannableString.setSpan(new ForegroundColorSpan(ResUtils.getColorRes(mContext,R.color.color_FF603A)), index, index = (index + getWordCount(nickname)), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        }
        textView.setText(spannableString);
    }

    public int getWordCount(String s) {
        s = s.replaceAll("[\\u4e00-\\u9fa5]", "*");
        int length = s.length();
        return length;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_share) {
            if (shareVideo){
                mTopicShareDialog.show(getChildFragmentManager(),TopicShareDialog.SHARE_VIDEO,videoId);
            }else {
                mTopicShareDialog.show(getChildFragmentManager(), TopicShareDialog.SHARE_GIFT_RECEIVE, "", R.mipmap.tt_img_share_logo);
            }
        }
    }

    /**
     * 设置标题
     * @param title
     */
    public void setTitle (String title) {
        this.title = title;
    }

    /**
     * 设置礼物信息
     * @param giftInfo
     */
    public void setGiftInfo(GiftInfo  giftInfo){this.giftInfo = giftInfo;}

    /**
     * 是指是否分享的是视频
     * @param videoId 视频Id
     */
    public void setShareVideo(int videoId) {
        this.shareVideo = true;
        this.videoId = videoId;
    }
}
