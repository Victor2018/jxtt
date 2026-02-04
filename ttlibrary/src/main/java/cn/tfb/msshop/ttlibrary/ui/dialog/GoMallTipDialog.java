package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mvp.base.activity.ActivityManager;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.util.AESCryptUtil;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GoMallTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 进入商城放弃发布视频提示dialog
 * -----------------------------------------------------------------
 */

public class GoMallTipDialog extends AbsDialogFragment implements View.OnClickListener {

    private TextView mTvGiveUpPublic,mTvCancel,mTvTitle;
    private ImageView mIvClose;
    private String msg;
    private String confirmText = "放弃发布";
    private boolean showTopButton;

    private View.OnClickListener cancelListener,confirmListener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_go_mall_tip;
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
        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvTitle = rootView.findViewById(R.id.tv_title);
        mTvGiveUpPublic = rootView.findViewById(R.id.tv_give_up_public);
        mTvCancel = rootView.findViewById(R.id.tv_cancel);
        mIvClose.setVisibility(showTopButton?View.VISIBLE:View.GONE);
        mTvGiveUpPublic.setText(confirmText);
        mIvClose.setOnClickListener(this);
        mTvCancel.setOnClickListener(cancelListener == null?this:cancelListener);
        mTvGiveUpPublic.setOnClickListener(confirmListener == null?this:confirmListener);
        if (!TextUtils.isEmpty(msg)){
            mTvTitle.setText(msg);
        }
    }

    public void setMsg(String msg){
        this.msg = msg;
        if (mTvTitle != null){
            mTvTitle.setText(this.msg);
        }
    }

    public void showTopCloseButton(boolean isShow){
        this.showTopButton = isShow;
        if (mIvClose!=null){
            mIvClose.setVisibility(showTopButton?View.VISIBLE:View.GONE);
        }
    }

    public void setCancelClickListener(View.OnClickListener listener){
        this.cancelListener = listener;
        if (mTvCancel != null){
            mTvCancel.setOnClickListener(cancelListener);
        }
    }

    public void setConfirmClickListener(View.OnClickListener listener){
        this.confirmListener = listener;
        if (mTvGiveUpPublic != null){
            mTvGiveUpPublic.setOnClickListener(confirmListener);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_cancel) {
            dismiss();
        } else if (id == R.id.tv_give_up_public) {
           dismiss();
        }else if (id == R.id.iv_close){
            dismiss();
        }
    }

    public void setConfirmText(String confirmText){
        this.confirmText = confirmText;
        if (mTvGiveUpPublic != null){
            mTvGiveUpPublic.setText(this.confirmText);
        }
    }
}
