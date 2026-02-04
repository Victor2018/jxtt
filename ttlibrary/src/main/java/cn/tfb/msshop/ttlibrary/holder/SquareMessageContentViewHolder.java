package cn.tfb.msshop.ttlibrary.holder;

import android.support.v7.widget.CardView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class SquareMessageContentViewHolder extends ContentViewHolder {
    public CircleBorderImageView mCIvAvatar;
    public TextView mTvNickName;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public SquareMessageContentViewHolder(View view) {
        super(view);
        mCIvAvatar = view.findViewById(R.id.civ_avatar);
        mTvNickName = view.findViewById(R.id.tv_nickname);
        view.setOnClickListener(null);

    }

}
