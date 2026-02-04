package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 榜单集合页分享dialog
 * -----------------------------------------------------------------
 */

public class UnFollowTipDialog extends AbsBottomDialog implements View.OnClickListener {

    private TextView mTvCancelFollow,mTvCancel;
    private OnUnFollowListener mOnUnFollowListener;

    public UnFollowTipDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_unfollow_tip;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mTvCancelFollow = findViewById(R.id.tv_cancel_follow);
        mTvCancel = findViewById(R.id.tv_cancel);

        mTvCancelFollow.setOnClickListener(this);
        mTvCancel.setOnClickListener(this);
    }

    public void setOnUnFollowListener(OnUnFollowListener listener) {
        mOnUnFollowListener = listener;
    }

    @Override
    public void onDestroy() {
        mOnUnFollowListener = null;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_cancel_follow) {
            if (mOnUnFollowListener != null) {
                mOnUnFollowListener.OnUnFollow();
            }
            dismiss();
        } else if (id == R.id.tv_cancel) {
            dismiss();
        }
    }

    public interface OnUnFollowListener {
        void OnUnFollow();
    }
}
