package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.holder.LeaderBoardVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class LeaderBoardVideoAdapter extends BaseRecycleAdapter<VideoInfo, RecyclerView.ViewHolder> {
    public LeaderBoardVideoAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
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
        return new LeaderBoardVideoContentViewHolder(mLayoutInflater.inflate(R.layout.rv_leader_board_video_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, VideoInfo data, int position) {
        LeaderBoardVideoContentViewHolder contentViewHolder = (LeaderBoardVideoContentViewHolder) viewHolder;

//        if (data.voteCount > 0) {
            contentViewHolder.mTvNumber.setTextColor(mContext.getResources().getColor(R.color.white));
            contentViewHolder.mTvNumber.setTextSize(mContext.getResources().getDimension(R.dimen.dp_10));
            contentViewHolder.mTvNumber.setText(data.index + "");
//        } else {
//            contentViewHolder.mTvNumber.setTextColor(mContext.getResources().getColor(R.color.color_DDDDDD));
//            contentViewHolder.mTvNumber.setTextSize(mContext.getResources().getDimension(R.dimen.dp_8));
//            contentViewHolder.mTvNumber.setText(mContext.getResources().getString(R.string.no_ranking_yet));
//        }
        if(data.pvo!=null){
            if (data.pvo.effective == 0) {
                contentViewHolder.mIvPullVote.setEnabled(false);
                contentViewHolder.mBtnVote.setEnabled(false);
            } else {
                contentViewHolder.mIvPullVote.setEnabled(true);
                contentViewHolder.mBtnVote.setEnabled(true);
            }
        }
        contentViewHolder.mTvTicket.setText(String.format(Constant.GET_VOTES_FORMAT, SPUtils.toNumber(data.voteCount)));
        String topicName = data.topicName;
        if (!TextUtils.isEmpty(topicName)) {
            if (topicName.length() > 7) {
                topicName = data.topicName.substring(0,7) + "...";
            }
        }
        contentViewHolder.mTvTitle.setText(topicName);

        Glide.with(mContext).load(data.videoLogo).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
