package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.BottomSheetLayout;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyPageSelectVideoContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public TextView mTvPlayCount;
    public ImageView mIvPoster,mIvRanking;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyPageSelectVideoContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_poster);
        mIvRanking = view.findViewById(R.id.iv_ranking);
        mTvPlayCount = view.findViewById(R.id.tv_mypage_play_count);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
