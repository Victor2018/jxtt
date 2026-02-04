package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyPageImagesContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.OtherPageImagesContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class OtherPageImagesAdapter extends BaseRecycleAdapter<TTPhotoInfo, RecyclerView.ViewHolder> {
    public OtherPageImagesAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, TTPhotoInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new OtherPageImagesContentViewHolder(mLayoutInflater.inflate(R.layout.rv_other_page_images_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTPhotoInfo data, int position) {
        OtherPageImagesContentViewHolder contentViewHolder = (OtherPageImagesContentViewHolder) viewHolder;

        contentViewHolder.mTvPlayCount.setText(SPUtils.toNumber(data.playNum));
        Glide.with(mContext).load(data.getFirstImgUrl()).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);


    }

}
