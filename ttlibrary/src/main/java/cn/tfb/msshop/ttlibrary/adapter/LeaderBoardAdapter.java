package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.holder.LeaderBoardContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class LeaderBoardAdapter extends BaseRecycleAdapter<VideoInfo, RecyclerView.ViewHolder> {
    public LeaderBoardAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context, listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, VideoInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new LeaderBoardContentViewHolder(mLayoutInflater.inflate(R.layout.rv_leader_board_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, VideoInfo data, int position) {
        LeaderBoardContentViewHolder contentViewHolder = (LeaderBoardContentViewHolder) viewHolder;


        contentViewHolder.mTvNickName.setText(data.petName);

        contentViewHolder.mTvTicket.setText(String.format(Constant.GET_VOTES_FORMAT, SPUtils.toNumber(data.voteCount)));

        String title = "#" + data.topicName + "  " + data.videoExplain;
        if (!TextUtils.isEmpty(title)) {
            if (title.length() > 9) {
                title = title.substring(0, 9) + "...";
            }
        }
        contentViewHolder.mTvTitle.setText(title);

        if (data.pvo != null) {
            String addr = data.pvo.getCity() + data.pvo.getTown();
            if (!TextUtils.isEmpty(addr)) {
                if (addr.length() > 9) {
                    addr = data.address.substring(0, 9) + "...";
                }
            }
            contentViewHolder.mTvAddr.setText(addr);
        }

//        if (data.voteCount > 0) {
        contentViewHolder.mTvLeaderboardNum.setTextColor(mContext.getResources().getColor(R.color.white));
        contentViewHolder.mTvLeaderboardNum.setTextSize(mContext.getResources().getDimension(R.dimen.dp_10));
        contentViewHolder.mTvLeaderboardNum.setText(String.valueOf(position + 1));
        if (position == 0) {
            contentViewHolder.mIvRanking.setVisibility(View.VISIBLE);
            Glide.with(mContext).load(R.mipmap.ic_leaderboard_first).into(contentViewHolder.mIvRanking);
            contentViewHolder.mTvLeaderboardNum.setVisibility(View.GONE);
        } else if (position == 1) {
            contentViewHolder.mIvRanking.setVisibility(View.VISIBLE);
            Glide.with(mContext).load(R.mipmap.ic_leaderboard_second).into(contentViewHolder.mIvRanking);
            contentViewHolder.mTvLeaderboardNum.setVisibility(View.GONE);
        } else if (position == 2) {
            contentViewHolder.mIvRanking.setVisibility(View.VISIBLE);
            Glide.with(mContext).load(R.mipmap.ic_leaderboard_third).into(contentViewHolder.mIvRanking);
            contentViewHolder.mTvLeaderboardNum.setVisibility(View.GONE);
        } else {
            contentViewHolder.mIvRanking.setVisibility(View.GONE);
            contentViewHolder.mTvLeaderboardNum.setVisibility(View.VISIBLE);
        }
        if(data.pvo!=null){
            if (data.pvo.effective == 0) {
                contentViewHolder.mIvPullVote.setEnabled(false);
                contentViewHolder.mBtnVote.setEnabled(false);
            } else {
                contentViewHolder.mIvPullVote.setEnabled(true);
                contentViewHolder.mBtnVote.setEnabled(true);
            }
        }
//        } else {
//            contentViewHolder.mIvRanking.setVisibility(View.GONE);
//            contentViewHolder.mTvLeaderboardNum.setVisibility(View.VISIBLE);
//
//            contentViewHolder.mTvLeaderboardNum.setTextColor(mContext.getResources().getColor(R.color.color_DDDDDD));
//            contentViewHolder.mTvLeaderboardNum.setTextSize(mContext.getResources().getDimension(R.dimen.dp_8));
//            contentViewHolder.mTvLeaderboardNum.setText(mContext.getResources().getString(R.string.no_ranking_yet));
//        }

        Glide.with(mContext).load(data.videoLogo).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
