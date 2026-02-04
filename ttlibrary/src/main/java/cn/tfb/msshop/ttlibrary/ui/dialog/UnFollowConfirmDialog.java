package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.ui.DailyTaskActivity;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteSuccessTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 取消关注确认dialog
 * -----------------------------------------------------------------
 */

public class UnFollowConfirmDialog extends AbsDialogFragment implements View.OnClickListener {

    private TextView mTvCancel,mTvConfirm;
    private OnUnFollowConfirmListener mOnUnFollowConfirmListener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_unfollow_confirm;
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

        mTvCancel = rootView.findViewById(R.id.tv_cancel);
        mTvConfirm = rootView.findViewById(R.id.tv_confirm);

        mTvCancel.setOnClickListener(this);
        mTvConfirm.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_cancel) {
            dismiss();
        } else if (id == R.id.tv_confirm) {
            if (mOnUnFollowConfirmListener != null) {
                mOnUnFollowConfirmListener.OnUnFollowConfirm();
            }
            dismiss();
        }
    }

    public void setOnUnFollowConfirmListener (OnUnFollowConfirmListener listener) {
        mOnUnFollowConfirmListener = listener;
    }
    public interface OnUnFollowConfirmListener {
        void OnUnFollowConfirm();
    }

}
