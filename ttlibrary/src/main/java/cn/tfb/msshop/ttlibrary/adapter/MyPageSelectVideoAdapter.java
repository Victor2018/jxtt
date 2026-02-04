package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyPageSelectVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyPageSelectVideoAdapter extends BaseRecycleAdapter<TTVideoInfo, RecyclerView.ViewHolder> {
    public MyPageSelectVideoAdapter(Context context, AdapterView.OnItemClickListener listener) {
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
        return new MyPageSelectVideoContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_page_select_video_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTVideoInfo data, int position) {
        MyPageSelectVideoContentViewHolder contentViewHolder = (MyPageSelectVideoContentViewHolder) viewHolder;

        contentViewHolder.mTvPlayCount.setText(SPUtils.toNumber(data.getPlayNum()));

        String ranking = data.getRanking();
        if ("1".equals(ranking)) {
            contentViewHolder.mIvRanking.setVisibility(View.VISIBLE);
        } else {
            contentViewHolder.mIvRanking.setVisibility(View.GONE);
        }
        int isCheck = data.getIsCheck();
        int isShelf = data.getIsShelf();
        contentViewHolder.mTvPlayCount.setVisibility(isCheck == 2 || isShelf == 0 ? View.INVISIBLE : View.VISIBLE);

        Glide.with(mContext).load(data.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
