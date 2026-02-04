package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyPageImagesContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyPageImagesAdapter extends BaseRecycleAdapter<TTPhotoInfo, RecyclerView.ViewHolder> {
    public int type;//列表类型  0本人主页  1他人主页

    public MyPageImagesAdapter(Context context,int type, AdapterView.OnItemClickListener listener) {
        super(context,listener);
        this.type = type;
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
        return new MyPageImagesContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_page_images_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTPhotoInfo data, int position) {
        MyPageImagesContentViewHolder contentViewHolder = (MyPageImagesContentViewHolder) viewHolder;

        contentViewHolder.mTvAuditErrorMsg.setText(data.remark);
        contentViewHolder.mTvPlayCount.setText(SPUtils.toNumber(data.playNum));
        int isCheck = data.isCheck;
        int isShelf = data.isShelf;
        contentViewHolder.mBottomSheetLayout.setVisibility(isCheck == 2 || isShelf == 0 ? View.VISIBLE : View.INVISIBLE);
        contentViewHolder.mLlHeader.setVisibility(isCheck == 2 || isShelf == 0 ? View.VISIBLE : View.INVISIBLE);
        contentViewHolder.mIvDeleteImg.setVisibility(type == 0?View.VISIBLE:View.GONE);
        Glide.with(mContext).load(data.getFirstImgUrl()).placeholder(R.mipmap.img_place_holder).into(contentViewHolder.mIvPoster);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);


    }

}
