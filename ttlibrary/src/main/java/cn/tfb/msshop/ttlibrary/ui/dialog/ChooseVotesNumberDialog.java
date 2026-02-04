package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ChooseVotesNumberDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 投票数量选择dialog
 * -----------------------------------------------------------------
 */

public class ChooseVotesNumberDialog extends AbsDialogFragment implements View.OnClickListener {

    private ImageView mIvClose;
    private Button mBtnVoteNow;
    private TextView mTvVoteCount,mTvVoteCountSub,mTvVoteCountAdd,mTvMaxVoteCount;
    private OnVoteClickListener mOnVoteClickListener;
    private int maxVoteCount;

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 8 / 10;
    }

    public void setOnVoteClickListener (OnVoteClickListener listener) {
        mOnVoteClickListener = listener;
    }

    public void setMaxVoteCount (int remainingVotes) {
        maxVoteCount = remainingVotes;
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_choose_votes_number;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mIvClose = rootView.findViewById(R.id.iv_choose_votes_number_close);
        mBtnVoteNow = rootView.findViewById(R.id.btn_vote_now);
        mTvMaxVoteCount = rootView.findViewById(R.id.tv_max_vote_count);
        mTvVoteCount = rootView.findViewById(R.id.tv_vote_count);
        mTvVoteCountSub = rootView.findViewById(R.id.tv_vote_count_sub);
        mTvVoteCountAdd = rootView.findViewById(R.id.tv_vote_count_add);

        mIvClose.setOnClickListener(this);
        mBtnVoteNow.setOnClickListener(this);
        mTvVoteCountSub.setOnClickListener(this);
        mTvVoteCountAdd.setOnClickListener(this);

        mTvMaxVoteCount.setText(maxVoteCount + "");
        mTvVoteCount.setText(maxVoteCount > 0 ?  "1" : "0");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_choose_votes_number_close) {
            dismiss();
        } else if (id == R.id.btn_vote_now) {
            String number = mTvVoteCount.getText().toString();
            int voteCount = Integer.parseInt(number);
            if (voteCount == 0) {
                PromptHelper.showToast(mContext,mContext.getResources().getString(R.string.choose_vote_count_tip));
                return;
            }
            if (mOnVoteClickListener != null) {
                mOnVoteClickListener.OnVoteClick(voteCount);
            }
            dismiss();
        } else if (id == R.id.tv_vote_count_sub) {
            String number = mTvVoteCount.getText().toString();
            int voteCount = Integer.parseInt(number);
            if (voteCount > 0) {
                voteCount--;
                mTvVoteCount.setText(voteCount + "");
            }
        } else if (id == R.id.tv_vote_count_add) {
            String number = mTvVoteCount.getText().toString();
            int voteCount = Integer.parseInt(number);
            if (voteCount < maxVoteCount) {
                voteCount++;
                mTvVoteCount.setText(voteCount + "");
            }
        }
    }

    public interface OnVoteClickListener {
        void OnVoteClick(int voteCount);
    }
}
