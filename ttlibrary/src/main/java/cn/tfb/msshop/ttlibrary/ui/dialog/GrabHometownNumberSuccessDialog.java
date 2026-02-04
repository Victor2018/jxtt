package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteSuccessTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 抢注家乡号成功dialog
 * -----------------------------------------------------------------
 */

public class GrabHometownNumberSuccessDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvConfirm;

    private View.OnClickListener listener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_grab_hometown_number_success;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 3 / 5;
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvConfirm = rootView.findViewById(R.id.tv_confirm);

        setCancelable(false);
        mIvClose.setOnClickListener(listener == null?this:listener);
        mTvConfirm.setOnClickListener(listener == null?this:listener);
    }

    public void setOnClickListener(View.OnClickListener listener){
        this.listener = listener;
        if (mIvClose!=null)
            mIvClose.setOnClickListener(this);
        if (mTvConfirm!=null)
            mTvConfirm.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_confirm) {
            dismiss();
        }
    }

}
