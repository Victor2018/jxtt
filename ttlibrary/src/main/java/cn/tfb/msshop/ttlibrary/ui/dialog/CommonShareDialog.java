package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.CommonShareParm;
import cn.tfb.msshop.ttlibrary.entity.CommonShareReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.CommonSharePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.CommonShareView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 通用分享dialog
 * -----------------------------------------------------------------
 */

public class CommonShareDialog extends AbsBottomDialog implements View.OnClickListener, CommonShareView<CommonShareReq> {

    public static final int WX_FRIENDS_SHARE = 0;
    public static final int QQ_FRIENDS_SHARE = 1;
    public static final int WX_CIRCLE_SHARE = 2;
    private int shareAction;
    private RelativeLayout mRlWxFriendsShare,mRlWxCircleShare,mRlQqFriendsShare;
    private TextView mTvShareCancel;
    private OnCommonShareListener mOnCommonShareListener;
    private CommonSharePresenterImpl commonSharePresenter;

    public CommonShareDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_my_promotion_code_share;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        commonSharePresenter = new CommonSharePresenterImpl(this);

        mRlWxFriendsShare = findViewById(R.id.rl_wx_share);
        mRlWxCircleShare = findViewById(R.id.rl_wx_circle_share);
        mRlQqFriendsShare = findViewById(R.id.rl_qq_share);
        mTvShareCancel = findViewById(R.id.tv_share_cancel);

        mRlWxFriendsShare.setOnClickListener(this);
        mRlWxCircleShare.setOnClickListener(this);
        mRlQqFriendsShare.setOnClickListener(this);
        mTvShareCancel.setOnClickListener(this);
    }

    /**
     * @param state 默认微信分享，1其他分享
     * @param videoFrom 1-招募页,2-用户榜单,3-用户晋级,4-成功晋级页, 5 招募报名，6礼品领取失败
     */
    private void sendCommonShareRequest (int state,int videoFrom) {
        if (commonSharePresenter == null) return;

        CommonShareParm parm = new CommonShareParm();
        parm.userId = TTConfig.getUserId();
        parm.state = state;
        parm.videoFrom = videoFrom;
        if (state == 1 && videoFrom == 3) {
            parm.parameter = ",userId=" + TTConfig.getUserId();
        }
        commonSharePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.COMMON_SHARE_INFO_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    public void setOnCommonShareListener(OnCommonShareListener listener) {
        mOnCommonShareListener = listener;
    }

    @Override
    public void onDestroy() {
        mOnCommonShareListener = null;
        if (commonSharePresenter != null) {
            commonSharePresenter.detachView();
            commonSharePresenter = null;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.rl_wx_share) {
            shareAction = WX_FRIENDS_SHARE;
            if (mOnCommonShareListener != null) {
                mOnCommonShareListener.OnCommonShare(WX_FRIENDS_SHARE);
            }
            dismiss();
        } else if (id == R.id.rl_wx_circle_share) {
            shareAction = WX_CIRCLE_SHARE;
            if (mOnCommonShareListener != null) {
                mOnCommonShareListener.OnCommonShare(WX_CIRCLE_SHARE);
            }
            dismiss();
        } else if (id == R.id.rl_qq_share) {
            shareAction = QQ_FRIENDS_SHARE;
            if (mOnCommonShareListener != null) {
                mOnCommonShareListener.OnCommonShare(QQ_FRIENDS_SHARE);
            }
            sendCommonShareRequest(0,3);
//            dismiss();
        } else if (id == R.id.tv_share_cancel) {
            dismiss();
        }
    }

    @Override
    public void OnCommonShare(CommonShareReq data, String msg) {
        if (mContext == null) return;
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(mContext,msg);
            return;
        }

        switch (shareAction) {
            case WX_FRIENDS_SHARE:
                break;
            case QQ_FRIENDS_SHARE:
                break;
            case WX_CIRCLE_SHARE:
                break;
        }

    }


    public interface OnCommonShareListener {
        void OnCommonShare(int shareType);
    }
}
