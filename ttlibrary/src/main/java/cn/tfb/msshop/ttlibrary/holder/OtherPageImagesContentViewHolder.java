package cn.tfb.msshop.ttlibrary.holder;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.BottomSheetLayout;

/**
 * Created by Victor on 2017/11/24.
 */

public class OtherPageImagesContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvPoster;
    public TextView mTvPlayCount;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public OtherPageImagesContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_poster);
        mTvPlayCount = view.findViewById(R.id.tv_play_count);

        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_CLICK);
        }
    }


}
