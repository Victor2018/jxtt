package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class HometownerContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITM_CLICK = 0x802;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mCIvAvatar;
    public TextView mTvNickName,mTvPhone,mTvAddr,mTvDate,mTvDistance;
    public ImageView mIvTurnupPrivateLetter,mIvPicRole,mIvPrimaryAgent;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public HometownerContentViewHolder(View view) {
        super(view);
        mCIvAvatar = view.findViewById(R.id.iv_hometowner_avatar);
        mTvNickName = view.findViewById(R.id.tv_hometowner_nickname);
        mTvPhone = view.findViewById(R.id.tv_hometowner_phone);
        mTvAddr = view.findViewById(R.id.tv_hometowner_addr);
        mTvDate = view.findViewById(R.id.tv_hometowner_date);
        mTvDistance = view.findViewById(R.id.tv_hometowner_distance);
        mIvTurnupPrivateLetter = view.findViewById(R.id.iv_turnup_private_letter);
        mIvPicRole = view.findViewById(R.id.iv_pic_role);
        mIvPrimaryAgent = view.findViewById(R.id.iv_primary_agent);
        mCIvAvatar.setOnClickListener(this);
        mTvPhone.setOnClickListener(this);
        mIvTurnupPrivateLetter.setOnClickListener(this);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.iv_hometowner_avatar) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.iv_hometowner_avatar);
            }
        } else if (id == R.id.tv_hometowner_phone) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.tv_hometowner_phone);
            }
        } else if (id == R.id.iv_turnup_private_letter) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.iv_turnup_private_letter);
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITM_CLICK);
            }
        }
    }
}
