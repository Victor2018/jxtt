package cn.tfb.msshop.ttlibrary.holder;

import android.support.v7.widget.CardView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.UMExpandLayout;

/**
 * Created by Victor on 2017/11/24.
 */

public class HometownNumberContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_VOTE_CLICK = 1;
    public static final int ONITEM_PULL_VOTE_CLICK = 2;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public CardView mCvRoot;
    public TextView mTvHometownNumber;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public HometownNumberContentViewHolder(View view) {
        super(view);
        mCvRoot = view.findViewById(R.id.cv_root);
        mTvHometownNumber = view.findViewById(R.id.tv_hometown_number);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
