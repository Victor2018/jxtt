package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * Created by Victor on 2017/11/24.
 */

public class CardStyleContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvCardStyle;
    public TextView mTvCardStyle;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public CardStyleContentViewHolder(View view) {
        super(view);
        mIvCardStyle = view.findViewById(R.id.iv_card_style);
        mTvCardStyle = view.findViewById(R.id.tv_card_style);

        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
