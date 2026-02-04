package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.ui.DailyTaskActivity;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoteWithoutTicketTipDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 投票没有票提示dialog
 * -----------------------------------------------------------------
 */

public class VoteWithoutTicketTipDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private LinearLayout mLlGetMoreVotingRights;
    private int topicId;

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 7 / 10;
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_vote_without_ticket_tip;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mIvClose = rootView.findViewById(R.id.iv_vote_failed_close);
        mLlGetMoreVotingRights = rootView.findViewById(R.id.ll_get_more_voting_rights);

        mIvClose.setOnClickListener(this);
        mLlGetMoreVotingRights.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_vote_failed_close) {
            dismiss();
        } else if (id == R.id.ll_get_more_voting_rights) {
            DailyTaskActivity.intentStart(mContext,topicId);
            dismiss();
        }
    }

    public void setTopicId (int topicId) {
        this.topicId = topicId;
    }
}
