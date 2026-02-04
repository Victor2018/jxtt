package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyFavVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyFavVideoAdapter extends BaseRecycleAdapter<TTVideoInfo, RecyclerView.ViewHolder> {
    public MyFavVideoAdapter(Context context, AdapterView.OnItemClickListener listener) {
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
        return new MyFavVideoContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_fav_video_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTVideoInfo data, int position) {
        MyFavVideoContentViewHolder contentViewHolder = (MyFavVideoContentViewHolder) viewHolder;

        contentViewHolder.mTvPlayCount.setText(SPUtils.toNumber(data.getPlayNum()));

        int isCheck = data.getIsCheck();
        int isShelf = data.getIsShelf();
        contentViewHolder.mTvPlayCount.setVisibility(isCheck == 2 || isShelf == 0 ? View.INVISIBLE : View.VISIBLE);
        if (isCheck == 2) {//已失效
            contentViewHolder.mTvStatus.setVisibility(View.VISIBLE);
            contentViewHolder.mTvStatus.setCompoundDrawables(null, null, null, null);
            contentViewHolder.mTvStatus.setText("已失效");
        } else if (data.getRelResTyp() == 2) {//已关联
            contentViewHolder.mTvStatus.setVisibility(View.VISIBLE);
            Drawable drawable = mContext.getResources().getDrawable(R.mipmap.ic_fav_link);
            drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
            contentViewHolder.mTvStatus.setCompoundDrawables(drawable, null, null, null);
            contentViewHolder.mTvStatus.setText("已关联");
        } else {
            contentViewHolder.mTvStatus.setVisibility(View.GONE);
        }

        Glide.with(mContext).load(data.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
