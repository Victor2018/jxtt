package cn.tfb.msshop.ttlibrary.holder;

import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyFollowContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_AVATAR_CLICK = 1;
    public static final int ONITEM_FOLLOW_CLICK = 2;
    public static final int ONITEM_UNFOLLOW_CLICK = 3;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public CircleBorderImageView mCivAvatar;
    public TextView mTvNickName,mTvAddr;
    public ImageView mIvFollowStatus;
    private int mFollowStatus;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }
    public void setFollowStatus(int followStatus) {
        mFollowStatus = followStatus;
    }

    public MyFollowContentViewHolder(View view) {
        super(view);
        mCivAvatar = view.findViewById(R.id.civ_avatar);
        mTvNickName = view.findViewById(R.id.tv_nickname);
        mTvAddr = view.findViewById(R.id.tv_addr);
        mIvFollowStatus = view.findViewById(R.id.iv_follow_status);
        mIvFollowStatus.setOnClickListener(this);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        Log.e(getClass().getSimpleName(),"onClick");
        int id = view.getId();
        if (id == R.id.iv_follow_status) {
            if (mOnItemClickListener != null) {
                if (mFollowStatus == 0) {
                    mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_FOLLOW_CLICK);
                } else if (mFollowStatus == 1) {
                    mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_UNFOLLOW_CLICK);
                } else if (mFollowStatus == 2) {
                    mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_UNFOLLOW_CLICK);
                }
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_CLICK);
            }
        }
    }


}
