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
 * Description: 设置家乡音dialog
 * -----------------------------------------------------------------
 */

public class SetHomeToneDialog extends AbsBottomDialog implements View.OnClickListener {

    private TextView mTvRerecordHomeTone,mTvDelHomeTone,mTvCancel;
    private OnHomeToneSetListener mOnHomeToneSetListener;

    public SetHomeToneDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_set_home_tone;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mTvRerecordHomeTone = findViewById(R.id.tv_rerecord_home_tone);
        mTvDelHomeTone = findViewById(R.id.tv_del_home_tone);
        mTvCancel = findViewById(R.id.tv_cancel);

        mTvRerecordHomeTone.setOnClickListener(this);
        mTvDelHomeTone.setOnClickListener(this);
        mTvCancel.setOnClickListener(this);
    }

    public void setOnHomeToneSetListener(OnHomeToneSetListener listener) {
        mOnHomeToneSetListener = listener;
    }

    @Override
    public void onDestroy() {
        mOnHomeToneSetListener = null;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_rerecord_home_tone) {
            if (mOnHomeToneSetListener != null) {
                mOnHomeToneSetListener.OnHomeToneSet(false);
            }
            dismiss();
        } else if (id == R.id.tv_del_home_tone) {
            if (mOnHomeToneSetListener != null) {
                mOnHomeToneSetListener.OnHomeToneSet(true);
            }
            dismiss();
        } else if (id == R.id.tv_cancel) {
            dismiss();
        }
    }

    public interface OnHomeToneSetListener {
        void OnHomeToneSet(boolean delHomeTone);
    }
}
