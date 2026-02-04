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

public class NearbyHometownerContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITM_CLICK = 0x801;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public CircleBorderImageView mCIvAvatar;
    public TextView mTvNickName,mTvPhone,mTvAddr,mTvDate,mTvDistance;
    public ImageView mIvPrivateLetter;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public NearbyHometownerContentViewHolder(View view) {
        super(view);
        mCIvAvatar = view.findViewById(R.id.iv_nearby_hometowner_avatar);
        mTvNickName = view.findViewById(R.id.tv_nearby_nickname);
        mTvPhone = view.findViewById(R.id.tv_nearby_hometowner_phone);
        mTvAddr = view.findViewById(R.id.tv_hometowner_addr);
        mTvDate = view.findViewById(R.id.tv_hometowner_date);
        mTvDistance = view.findViewById(R.id.tv_hometowner_distance);
        mIvPrivateLetter = view.findViewById(R.id.iv_nearby_private_letter);

        mCIvAvatar.setOnClickListener(this);
        mTvPhone.setOnClickListener(this);
        mIvPrivateLetter.setOnClickListener(this);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.iv_nearby_hometowner_avatar) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.iv_nearby_hometowner_avatar);
            }
        } else if (id == R.id.tv_nearby_hometowner_phone) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.tv_nearby_hometowner_phone);
            }
        }else if (id == R.id.iv_nearby_private_letter){
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), R.id.iv_nearby_private_letter);
            }
        }else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITM_CLICK);
            }
        }
    }


}
