package cn.tfb.msshop.ttlibrary.holder;

import android.support.v7.widget.CardView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;

/**
 * Created by Victor on 2017/11/24.
 */

public class MyPagePicContentViewHolder extends ContentViewHolder implements View.OnClickListener {
    private AdapterView.OnItemClickListener mOnItemClickListener;
    public ImageView mIvPic;
    public ImageView mCbChecked;

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    public MyPagePicContentViewHolder(View view) {
        super(view);
        mIvPic = view.findViewById(R.id.iv_pic);
        mCbChecked = view.findViewById(R.id.cb_checked);

        mCbChecked.setOnClickListener(this);
        view.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        if (mOnItemClickListener != null) {
            mOnItemClickListener.onItemClick(null, view, getAdapterPosition(), 0);
        }
    }


}
