package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.ui.WebActivity;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftReceiveDataBean;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteSuccessTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 礼包发送成功dialog
 * -----------------------------------------------------------------
 */

public class GiftGivingSuccessDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvShare;

    private TopicShareDialog mTopicShareDialog;
    private String giftType;//0-直接送礼 1-组团抢礼
    private String giftId;
    private String giftUrl;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_receive_gifts_success;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 7 / 10;
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mTopicShareDialog = new TopicShareDialog();
        if (!TextUtils.isEmpty(giftId))
            mTopicShareDialog.setGiftId(giftId);
        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvShare = rootView.findViewById(R.id.tv_share);

        mIvClose.setOnClickListener(this);
        mTvShare.setOnClickListener(this);
    }

    public void setGiftType(String giftType) {
        this.giftType = giftType;
    }

    public void setGiftId(String giftId){
        this.giftId = giftId;
    }

    public void setGiftUrl(String giftUrl) {
        this.giftUrl = giftUrl;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_share) {
            if ("1".equals(giftType)) {
                if (!TextUtils.isEmpty(giftUrl)) {
                    if (!TextUtils.isEmpty(giftUrl)){
                        TTConfig.openWebView(mContext,giftUrl);
                    }else{
                        Log.e("giftError","地址为空");
                        PromptHelper.showToast(mContext, "领取地址错误");
                    }
                    return;
                }
            }
            mTopicShareDialog.show(getChildFragmentManager(), TopicShareDialog.SHARE_GIFT_RECEIVE, "",R.mipmap.tt_img_share_logo);
        }
    }


}
