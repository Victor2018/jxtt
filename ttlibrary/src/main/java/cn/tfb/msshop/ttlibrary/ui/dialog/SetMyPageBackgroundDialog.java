package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 设置个人主页背景dialog
 * -----------------------------------------------------------------
 */

public class SetMyPageBackgroundDialog extends AbsBottomDialog implements View.OnClickListener {

    private TextView mTvSetMyPageBackground,mTvCancel;
    private OnMyPageBackgroundSetListener mOnMyPageBackgroundSetListener;

    public SetMyPageBackgroundDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_set_my_page_background;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mTvSetMyPageBackground = findViewById(R.id.tv_set_my_page_background);
        mTvCancel = findViewById(R.id.tv_cancel);

        mTvSetMyPageBackground.setOnClickListener(this);
        mTvCancel.setOnClickListener(this);
    }

    public void setOnMyPageBackgroundSetListener(OnMyPageBackgroundSetListener listener) {
        mOnMyPageBackgroundSetListener = listener;
    }

    @Override
    public void onDestroy() {
        mOnMyPageBackgroundSetListener = null;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_set_my_page_background) {
            if (mOnMyPageBackgroundSetListener != null) {
                mOnMyPageBackgroundSetListener.OnMyPageBackgroundSet();
            }
            dismiss();
        } else if (id == R.id.tv_cancel) {
            dismiss();
        }
    }

    public interface OnMyPageBackgroundSetListener {
        void OnMyPageBackgroundSet();
    }
}
