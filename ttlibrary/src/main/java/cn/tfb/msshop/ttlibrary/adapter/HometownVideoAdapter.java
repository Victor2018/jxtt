package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import java.io.File;

import cn.jzvd.Jzvd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleVideoInfo;
import cn.tfb.msshop.ttlibrary.holder.HometownVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.MediaUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class HometownVideoAdapter extends BaseRecycleAdapter<HometownCircleVideoInfo, RecyclerView.ViewHolder> {
    public HometownVideoAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, HometownCircleVideoInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new HometownVideoContentViewHolder(mLayoutInflater.inflate(R.layout.rv_hometown_video_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, HometownCircleVideoInfo data, int position) {
        final HometownVideoContentViewHolder contentViewHolder = (HometownVideoContentViewHolder) viewHolder;

        MediaUtils.getImageForVideo(data.videoUrl, new MediaUtils.OnVideoImageListener() {
            @Override
            public void OnVideoImage(Bitmap bitmap) {
                contentViewHolder.mJzPlayer.thumbImageView.setImageBitmap(bitmap);
            }
        });

//        Glide.with(mContext).load(data.avatar).placeholder(R.mipmap.ic_launcher).into(contentViewHolder.mIvVideoThumb);
//        contentViewHolder.mJzPlayer.loadVideoScreenshot(mContext,data.videoUrl,contentViewHolder.mJzPlayer.thumbImageView,1);

        contentViewHolder.mJzPlayer.setUp(data.videoUrl
                , "", Jzvd.SCREEN_WINDOW_FULLSCREEN);
        Glide.with(mContext).load(data.videoLogo).into(contentViewHolder.mJzPlayer.thumbImageView);
        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
