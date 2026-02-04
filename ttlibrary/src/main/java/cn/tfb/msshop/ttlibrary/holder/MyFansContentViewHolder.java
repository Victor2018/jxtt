package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyFansContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_VOTE_CLICK = 1;
    public static final int ONITEM_PULL_VOTE_CLICK = 2;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public CircleBorderImageView mCivAvatar;
    public TextView mTvNickName,mTvAddr,mTvFollowStatus;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyFansContentViewHolder(View view) {
        super(view);
        mCivAvatar = view.findViewById(R.id.civ_avatar);
        mTvNickName = view.findViewById(R.id.tv_nickname);
        mTvAddr = view.findViewById(R.id.tv_addr);
        mTvFollowStatus = view.findViewById(R.id.iv_follow_status);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
