package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: PerfectPersonalInfoDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 广场活动崩溃界面dialog
 * -----------------------------------------------------------------
 */

public class SquareLoadDataFailedDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvRetry;
    private OnRetryLoadListener mOnRetryLoadListener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_load_data_failed;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = (int) (DeviceUtils.getDisplayMetrics(mContext).widthPixels * 0.75);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mIvClose = rootView.findViewById(R.id.iv_close);
        mTvRetry = rootView.findViewById(R.id.tv_retry);

        mIvClose.setOnClickListener(this);
        mTvRetry.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.tv_retry) {
            if (mOnRetryLoadListener != null) {
                mOnRetryLoadListener.OnRetryLoad();
            }
            dismiss();
        }
    }

    public interface OnRetryLoadListener {
        void OnRetryLoad();
    }

    public void  setOnRetryLoadListener (OnRetryLoadListener listener) {
        mOnRetryLoadListener = listener;
    }


}
