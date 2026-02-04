package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 通用提示dialog
 * -----------------------------------------------------------------
 */

public class CommonTipDialog extends AbsDialogFragment implements View.OnClickListener {

    private TextView mTvTitle,mTvConfirm,mTvCancel;

    private View.OnClickListener mOnConfirmListener,mOnCancelListener;

    private String title,cancelTxt,confirmTxt;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_common_tip;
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
        mTvTitle = rootView.findViewById(R.id.tv_title);
        mTvCancel = rootView.findViewById(R.id.tv_cancel);
        mTvConfirm = rootView.findViewById(R.id.tv_confirm);

        mTvCancel.setOnClickListener(this);
        mTvConfirm.setOnClickListener(this);

        if (!TextUtils.isEmpty(title)) {
            mTvTitle.setText(title);
        }
        if (!TextUtils.isEmpty(cancelTxt)) {
            mTvCancel.setText(cancelTxt);
        }
        if (!TextUtils.isEmpty(confirmTxt)) {
            mTvConfirm.setText(confirmTxt);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_cancel) {
            if (mOnCancelListener != null) {
                mOnCancelListener.onClick(v);
            }
            dismiss();
        } else if (id == R.id.tv_confirm) {
            if (mOnConfirmListener != null) {
                mOnConfirmListener.onClick(v);
            }
            dismiss();
        }
    }

    public void setTitle (String title) {
        this.title = title;
    }
    public void setCancelTxt (String cancelTxt) {
        this.cancelTxt = cancelTxt;
    }
    public void setConfirmTxt (String confirmTxt) {
        this.confirmTxt = confirmTxt;
    }

    public void setOnConfirmListener(View.OnClickListener listener) {
        mOnConfirmListener = listener;
    }
    public void setOnCancelListener(View.OnClickListener listener) {
        mOnCancelListener = listener;
    }


}
