package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 隐私设置dialog
 * -----------------------------------------------------------------
 */

public class PrivacySettingDialog extends AbsCommonDialog implements View.OnClickListener {

    private View mLineHeader;
    private TextView mTvAuth;
    private TextView mTvClose;

    private Switch mTogglePrivacySetting;
    private OnPrivacySetListener mOnPrivacySetListener;

    private int mRole;
    private boolean isSetPrivacy;

    public PrivacySettingDialog(Context context) {
        super(context);
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount != null) {
            mRole = userAccount.getRole();
            isSetPrivacy = userAccount.getSetPrivacy() == 1;
        }
    }

    @Override
    protected int bindContentView() {
        return R.layout.privacy_setting_pop_window;
    }

    @Override
    protected void handleWindow(Window window) {
        //底部弹出
        window.setGravity(Gravity.TOP | Gravity.RIGHT);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 3 / 5;
        wlp.windowAnimations = R.style.RightDialogAnimShow;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mTogglePrivacySetting = findViewById(R.id.toggle_privacy_setting);
        mLineHeader = findViewById(R.id.line_header);
        mTvAuth = findViewById(R.id.tv_auth);
        mTvClose = findViewById(R.id.tv_close);
        mTvAuth.setOnClickListener(this);
        mTvClose.setOnClickListener(this);

        mTogglePrivacySetting.setChecked(isSetPrivacy);

        mTogglePrivacySetting.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (mOnPrivacySetListener != null) {
                    mOnPrivacySetListener.OnPrivacySet(isChecked? 1 : 0);
                }
            }
        });

        if (mRole == 0) {//普通用户
            mLineHeader.setVisibility(View.VISIBLE);
            mTvAuth.setVisibility(View.VISIBLE);
            mTvAuth.setText(R.string.application_webmaster);
        } else if (mRole == 1) {//站长
            mLineHeader.setVisibility(View.VISIBLE);
            mTvAuth.setVisibility(View.VISIBLE);
            mTvAuth.setText(R.string.auth_recorder);
        } else if (mRole == 2|| mRole == 3 || mRole == 4){//记录员，店长，预备站长
            mLineHeader.setVisibility(View.GONE);
            mTvAuth.setVisibility(View.GONE);
        }
    }


    @Override
    public void onDestroy() {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_auth) {
            if (mOnPrivacySetListener != null) {
                mOnPrivacySetListener.OnApplyAuth(mRole);
            }
            dismiss();
        } else if (id == R.id.tv_close) {
            dismiss();
        }
    }

    public void setOnPrivacySetListener (OnPrivacySetListener listener) {
        mOnPrivacySetListener = listener;
    }

    public interface OnPrivacySetListener {
        void OnApplyAuth(int role);
        void OnPrivacySet(int isSet);
    }

}
