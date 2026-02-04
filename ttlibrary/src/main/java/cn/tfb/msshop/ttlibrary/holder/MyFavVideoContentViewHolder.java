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

public class MyFavVideoContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    public static final int ONITEM_CLICK = 0;
    public static final int ONITEM_DELETE_CLICK = 1;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvPoster,mIvDeleteFav;
    public TextView mTvStatus,mTvPlayCount;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyFavVideoContentViewHolder(View view) {
        super(view);
        mIvPoster = view.findViewById(R.id.iv_poster);
        mIvDeleteFav = view.findViewById(R.id.iv_delete_fav);
        mTvStatus = view.findViewById(R.id.tv_status);
        mTvPlayCount = view.findViewById(R.id.tv_play_count);

        mIvDeleteFav.setOnClickListener(this);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.iv_delete_fav) {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_DELETE_CLICK);
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), ONITEM_CLICK);
            }
        }
    }


}
