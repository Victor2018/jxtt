package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvInfo;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberBean;
import cn.tfb.msshop.ttlibrary.holder.HometownNumberContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.SquareMessageContentViewHolder;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class SquareMessageAdapter extends BaseRecycleAdapter<GiftRecvInfo, RecyclerView.ViewHolder> {
    public SquareMessageAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, GiftRecvInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new SquareMessageContentViewHolder(mLayoutInflater.inflate(R.layout.rv_square_message_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, GiftRecvInfo data, int position) {
        SquareMessageContentViewHolder contentViewHolder = (SquareMessageContentViewHolder) viewHolder;
        //需要把item设置不透明，否则可能会因为复用导致item刚显示就是看不见的
        contentViewHolder.itemView.setAlpha(1);
        Glide.with(mContext).load(data.logo).placeholder(R.mipmap.ic_avatar_place_holder).into(contentViewHolder.mCIvAvatar);
        contentViewHolder.mTvNickName.setText(data.name);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
