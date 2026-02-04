package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MyFollowData;
import cn.tfb.msshop.ttlibrary.holder.CardStyleContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyFollowContentViewHolder;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyCardStyleAdapter extends BaseRecycleAdapter<String, RecyclerView.ViewHolder> {
    private int currentPosition = 0;
    private int[] icRes = new int[]{R.mipmap.ic_my_qr_code_simplicity,R.mipmap.ic_my_qr_code_chinese,
            R.mipmap.ic_my_qr_code_spring,R.mipmap.ic_my_qr_code_honorable,R.mipmap.ic_my_qr_code_business,
            R.mipmap.ic_my_qr_code_fashion};
    public MyCardStyleAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);

    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, String data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new CardStyleContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_card_style_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, String data, int position) {
        CardStyleContentViewHolder contentViewHolder = (CardStyleContentViewHolder) viewHolder;

        if (currentPosition == position) {
            contentViewHolder.mTvCardStyle.setBackgroundResource(R.drawable.bg_card_style_selected);
        } else {
            contentViewHolder.mTvCardStyle.setBackground(null);
        }
        if (position < icRes.length) {
            Glide.with(mContext).load(icRes[position]).into(contentViewHolder.mIvCardStyle);
        }
        contentViewHolder.mTvCardStyle.setText(data);

        if (position < 3) {
            contentViewHolder.mTvCardStyle.setTextColor(mContext.getResources().getColor(R.color.color_666666));
        } else {
            contentViewHolder.mTvCardStyle.setTextColor(mContext.getResources().getColor(R.color.color_E0E0E0));
        }

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

    public void setCurrentPosition (int position) {
        currentPosition = position;
        notifyDataSetChanged();
    }

}
