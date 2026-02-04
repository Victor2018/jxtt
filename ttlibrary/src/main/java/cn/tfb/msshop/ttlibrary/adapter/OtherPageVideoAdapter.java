package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.OtherPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class OtherPageVideoAdapter extends BaseRecycleAdapter<TTVideoInfo, RecyclerView.ViewHolder> {
    public OtherPageVideoAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, TTVideoInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new OtherPageVideoContentViewHolder(mLayoutInflater.inflate(R.layout.rv_other_page_video_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTVideoInfo data, int position) {
        OtherPageVideoContentViewHolder contentViewHolder = (OtherPageVideoContentViewHolder) viewHolder;

        contentViewHolder.mTvPlayCount.setText(SPUtils.toNumber(data.getPlayNum()));

        String ranking = data.getRanking();
        if ("1".equals(ranking)) {
            contentViewHolder.mIvRanking.setVisibility(View.VISIBLE);
        } else {
            contentViewHolder.mIvRanking.setVisibility(View.GONE);
        }

        Glide.with(mContext).load(data.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
