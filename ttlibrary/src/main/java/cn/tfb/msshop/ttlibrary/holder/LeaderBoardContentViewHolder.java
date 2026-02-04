package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;
import cn.tfb.msshop.ttlibrary.widget.LinearGradientTextView;

/**
 * Created by Victor on 2017/11/24.
 */

public class LeaderBoardContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_VOTE_CLICK = 1;
    public static final int ONITEM_PULL_VOTE_CLICK = 2;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvRanking,mIvPoster;
    public TextView mTvLeaderboardNum,mTvNickName,mTvTitle,mTvTicket,mTvAddr;
    public Button mBtnVote;
    public ImageView mIvPullVote;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public LeaderBoardContentViewHolder(View view) {
        super(view);
        mIvRanking = view.findViewById(R.id.iv_leaderboard_ranking);
        mIvPoster = view.findViewById(R.id.iv_leaderboard_poster);
        mTvLeaderboardNum = view.findViewById(R.id.tv_leaderboard_num);
        mTvNickName = view.findViewById(R.id.tv_leaderboard_nickname);
        mTvTitle = view.findViewById(R.id.tv_leaderboard_title);
        mTvTicket = view.findViewById(R.id.tv_leaderboard_ticket);
        mTvAddr = view.findViewById(R.id.tv_leaderboard_addr);
        mBtnVote = view.findViewById(R.id.btn_leaderboard_vote);
        mIvPullVote = view.findViewById(R.id.iv_pull_vote);
        mBtnVote.setOnClickListener(this);
        mIvPullVote.setOnClickListener(this);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.rv_leader_board);
        }
    }


}
