package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.mvp.base.activity.ActivityManager;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GoMallTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 添加好友次数用完提示dialog
 * -----------------------------------------------------------------
 */

public class EndOfAddingFriendsTipDialog extends AbsDialogFragment implements View.OnClickListener {

    private TextView mTvTommorrowCome,mTvUpgradeVip;

    private boolean isAgency;//是否是代理身份

    @Override
    protected int bindContentView() {
        return R.layout.dlg_end_of_adding_friends_tip;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initData();
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 8 / 10;
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mTvTommorrowCome = rootView.findViewById(R.id.tv_tommorrow_come);
        mTvUpgradeVip = rootView.findViewById(R.id.tv_upgrade_vip);

        mTvTommorrowCome.setOnClickListener(this);
        mTvUpgradeVip.setOnClickListener(this);

    }

    private void initData () {
        mTvUpgradeVip.setText(isAgency ? "升级会员等级" : "购买会员");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_tommorrow_come) {
            dismiss();
        } else if (id == R.id.tv_upgrade_vip) {
            if (isAgency) {
                //升级会员等级
            } else {
                //购买会员
            }
            dismiss();
        }
    }

}
