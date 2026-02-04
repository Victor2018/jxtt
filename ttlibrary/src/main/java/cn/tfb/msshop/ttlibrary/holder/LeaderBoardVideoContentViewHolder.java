package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.LinearGradientTextView;

/**
 * Created by Victor on 2017/11/24.
 */

public class LeaderBoardVideoContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvPoster;
    public TextView mTvNumber,mTvTitle,mTvTicket;
    public Button mBtnVote;
    public ImageView mIvPullVote;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public LeaderBoardVideoContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_leaderboard_poster);
        mTvNumber = view.findViewById(R.id.tv_leaderboard_num);
        mTvTitle = view.findViewById(R.id.tv_leaderboard_title);
        mTvTicket = view.findViewById(R.id.tv_leaderboard_ticket);
        mBtnVote = view.findViewById(R.id.btn_leaderboard_vote);
        mIvPullVote = view.findViewById(R.id.iv_pull_vote);
        mBtnVote.setOnClickListener(this);
        mIvPullVote.setOnClickListener(this);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.rv_video);
        }
    }


}
