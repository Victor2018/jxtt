package cn.tfb.msshop.ttlibrary.holder;

import android.view.TextureView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;
import cn.tfb.msshop.ttlibrary.widget.HometownVideoPlayer;

/**
 * Created by Victor on 2017/11/24.
 */

public class HometownVideoContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
//    public TextureView mTvHometownVideo;
//    public ImageView mIvVideoThumb;
    public HometownVideoPlayer mJzPlayer;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public HometownVideoContentViewHolder(View view) {
        super(view);
        mJzPlayer = view.findViewById(R.id.jz_player_hometown);
//        mTvHometownVideo = view.findViewById(R.id.tv_hometown_video);
//        mIvVideoThumb = view.findViewById(R.id.iv_video_thumb);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
