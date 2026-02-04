package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 申请站长确认dialog
 * -----------------------------------------------------------------
 */

public class WebmasterApplyConfirmDialog extends AbsBottomDialog implements View.OnClickListener {

    private ImageView mIvClose;
    private TextView mTvConfirmApply;
    private OnWebmasterApplyConfirmListener mOnWebmasterApplyConfirmListener;

    public WebmasterApplyConfirmDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_webmaster_apply_confirm;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mIvClose = findViewById(R.id.iv_close);
        mTvConfirmApply = findViewById(R.id.tv_confirm_apply);

        mIvClose.setOnClickListener(this);
        mTvConfirmApply.setOnClickListener(this);
    }

    public void setOnWebmasterApplyConfirmListener(OnWebmasterApplyConfirmListener listener) {
        mOnWebmasterApplyConfirmListener = listener;
    }

    @Override
    public void onDestroy() {
        mOnWebmasterApplyConfirmListener = null;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_confirm_apply) {
            if (mOnWebmasterApplyConfirmListener != null) {
                mOnWebmasterApplyConfirmListener.OnWebmasterApplyConfirm();
            }
            dismiss();
        } else if (id == R.id.iv_close) {
            dismiss();
        }
    }

    public interface OnWebmasterApplyConfirmListener {
        void OnWebmasterApplyConfirm();
    }
}
